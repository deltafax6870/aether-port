package com.aetherteam.aether;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Asset and structure bridge for The Aether (NeoForge 26.1.2 / Minecraft 1.21.4).
 * <p>
 * To ensure 100% compliance with The Aether's dual license (Code: LGPL-3.0; Assets: All Rights Reserved),
 * the compiled 26.1.2 mod JAR contains 0 copyrighted PNG textures, 0 OGG audio files, and 0 NBT structure files.
 * <p>
 * On first startup, if the official Aether 1.21.1 release JAR is not yet present in {@code config/aether-adapted/},
 * this bridge automatically downloads it directly from the official Modrinth CDN (or The Aether Team's official Maven),
 * verifies its cryptographic SHA-512 hash, and mounts:
 * <ul>
 *     <li>{@code PackType.CLIENT_RESOURCES}: textures, sounds, music, models, blockstates, and translations.</li>
 *     <li>{@code PackType.SERVER_DATA}: strictly the 34 {@code data/aether/structure/**.nbt} dungeon templates.</li>
 * </ul>
 */
public class AetherAssetBridge {
    public static final Path ADAPTED_CONFIG_DIR = FMLPaths.CONFIGDIR.get().resolve("aether-adapted");
    public static final Path ADAPTED_CONFIG_DIR_ALT = FMLPaths.CONFIGDIR.get().resolve("aether_adapted");
    public static final Path SERVER_ADDONS_DIR = ADAPTED_CONFIG_DIR.resolve("server-addons");

    public static final String OFFICIAL_JAR_FILENAME = "aether-1.21.1-1.5.10-neoforge.jar";
    public static final String OFFICIAL_MODRINTH_URL = "https://cdn.modrinth.com/data/YhmgMVyu/versions/K5X5qMwG/aether-1.21.1-1.5.10-neoforge.jar";
    public static final String OFFICIAL_MAVEN_URL = "https://packages.aether-mod.net/The-Aether/com/aetherteam/aether/aether/1.21.1-1.5.10-neoforge/aether-1.21.1-1.5.10-neoforge.jar";
    public static final String OFFICIAL_MODRINTH_SHA512 = "4b004daed6d09362646e204f068dee28e80523e705e862778036c492775672071ca9cc95f9574a842f34d2e058b46138c6154c6a2f251dcdad7a8803907dad46";
    public static final String OFFICIAL_CURSEFORGE_SHA512 = "6265af9d4bb6595db11909bbe0c8a17898f6630e1ef98b1930d3d7d61a90921fa76f26422535242f284155c6301559312933453d3866b2f480f0110a8a1d07b1";

    private static final Object DOWNLOAD_LOCK = new Object();
    private static final AtomicBoolean DOWNLOAD_CHECKED = new AtomicBoolean(false);

    public static void init() {
        try {
            if (!Files.exists(ADAPTED_CONFIG_DIR)) {
                Files.createDirectories(ADAPTED_CONFIG_DIR);
            }
            Path readme = ADAPTED_CONFIG_DIR.resolve("README.txt");
            if (!Files.exists(readme)) {
                String instructions = """
                        ===================================================================
                        The Aether (26.1.2 Port) - Official Assets Directory
                        ===================================================================
                        To comply with The Aether's ARR (All Rights Reserved) asset license,
                        the 26.1.2 code JAR does not bundle copyrighted textures, audio, or NBT structures.

                        Upon first launch, the official "aether-1.21.1-1.5.10-neoforge.jar"
                        is automatically downloaded here from the official Modrinth CDN
                        (https://modrinth.com/mod/aether) and verified via SHA-512.

                        You may also manually place the official Aether 1.21.1 JAR here from:
                        - Modrinth:   https://modrinth.com/mod/aether
                        - CurseForge: https://www.curseforge.com/minecraft/mc-mods/aether
                        ===================================================================
                        """;
                Files.writeString(readme, instructions);
            }
        } catch (IOException e) {
            Aether.LOGGER.warn("[The Aether] Failed to initialize config directory: {}", e.getMessage());
        }
        ensureOfficialAssetsAvailable();
    }

    public static void ensureOfficialAssetsAvailable() {
        if (DOWNLOAD_CHECKED.get()) {
            return;
        }
        synchronized (DOWNLOAD_LOCK) {
            if (DOWNLOAD_CHECKED.get()) {
                return;
            }
            try {
                if (hasExistingOfficialArchive(ADAPTED_CONFIG_DIR)
                        || hasExistingOfficialArchive(ADAPTED_CONFIG_DIR_ALT)
                        || hasExistingOfficialArchive(FMLPaths.GAMEDIR.get().resolve("resourcepacks"))) {
                    DOWNLOAD_CHECKED.set(true);
                    return;
                }

                Files.createDirectories(ADAPTED_CONFIG_DIR);
                Path targetFile = ADAPTED_CONFIG_DIR.resolve(OFFICIAL_JAR_FILENAME);
                Aether.LOGGER.info("[The Aether] Official 1.21.1 asset archive not found locally. Downloading automatically from official Modrinth CDN...");

                if (downloadAndVerify(OFFICIAL_MODRINTH_URL, targetFile) || downloadAndVerify(OFFICIAL_MAVEN_URL, targetFile)) {
                    Aether.LOGGER.info("[The Aether] Successfully downloaded and verified official asset archive: {}", targetFile.toAbsolutePath());
                } else {
                    Aether.LOGGER.warn("[The Aether] Automatic download of official asset archive could not be completed. Please place {} in {}", OFFICIAL_JAR_FILENAME, ADAPTED_CONFIG_DIR.toAbsolutePath());
                }
            } catch (Exception e) {
                Aether.LOGGER.warn("[The Aether] Error while checking/downloading official assets: {}", e.getMessage());
            } finally {
                DOWNLOAD_CHECKED.set(true);
            }
        }
    }

    private static boolean hasExistingOfficialArchive(Path dir) {
        if (dir == null || !Files.exists(dir)) {
            return false;
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path path : stream) {
                if (!Files.isRegularFile(path)) {
                    continue;
                }
                String name = path.getFileName().toString().toLowerCase();
                if ((name.endsWith(".jar") || name.endsWith(".zip")) && name.contains("aether") && Files.size(path) > 5_000_000L) {
                    return true;
                }
            }
        } catch (IOException ignored) {
        }
        return false;
    }

    private static boolean downloadAndVerify(String url, Path targetFile) {
        Path partFile = targetFile.resolveSibling(targetFile.getFileName().toString() + ".part");
        try {
            HttpClient client = HttpClient.newBuilder()
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .connectTimeout(Duration.ofSeconds(20))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofMinutes(3))
                    .header("User-Agent", "TheAether-26.1.2-AssetBridge/1.5.8 (Minecraft 1.21.4; NeoForge 26.1.2)")
                    .GET()
                    .build();

            HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() != 200) {
                Aether.LOGGER.warn("[The Aether] Download from {} returned HTTP {}", url, response.statusCode());
                return false;
            }

            MessageDigest sha512 = MessageDigest.getInstance("SHA-512");
            long totalBytes = 0L;
            try (InputStream in = response.body(); OutputStream out = Files.newOutputStream(partFile)) {
                byte[] buffer = new byte[65536];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    sha512.update(buffer, 0, read);
                    out.write(buffer, 0, read);
                    totalBytes += read;
                }
            }

            String actualHash = HexFormat.of().formatHex(sha512.digest()).toLowerCase();
            if (!OFFICIAL_MODRINTH_SHA512.equals(actualHash) && !OFFICIAL_CURSEFORGE_SHA512.equals(actualHash)) {
                Aether.LOGGER.warn("[The Aether] SHA-512 mismatch for downloaded file from {} (got {}, size {} bytes)", url, actualHash, totalBytes);
                Files.deleteIfExists(partFile);
                return false;
            }

            Files.move(partFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (Exception e) {
            Aether.LOGGER.warn("[The Aether] Failed downloading official assets from {}: {}", url, e.getMessage());
            try {
                Files.deleteIfExists(partFile);
            } catch (IOException ignored) {
            }
            return false;
        }
    }

    public static void registerPacks(AddPackFindersEvent event) {
        init();

        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            if (AetherAssetBridge.class.getResource("/assets/aether/textures/block/natural/aether_dirt.png") != null) {
                Aether.LOGGER.info("[The Aether] Bundled client assets detected.");
                return;
            }

            event.addRepositorySource(consumer -> {
                AtomicBoolean found = new AtomicBoolean(false);
                mountClientAssetsFromDirectory(ADAPTED_CONFIG_DIR, consumer, found);
                if (Files.exists(ADAPTED_CONFIG_DIR_ALT)) {
                    mountClientAssetsFromDirectory(ADAPTED_CONFIG_DIR_ALT, consumer, found);
                }
                if (!found.get()) {
                    Path resourcePacksDir = FMLPaths.GAMEDIR.get().resolve("resourcepacks");
                    if (Files.exists(resourcePacksDir)) {
                        mountClientAssetsFromDirectory(resourcePacksDir, consumer, found);
                    }
                }
                if (found.get()) {
                    Aether.LOGGER.info("[The Aether] Official client assets mounted.");
                } else {
                    Aether.LOGGER.warn("[The Aether] WARNING: Official Aether 1.21.1 JAR not found in {}", ADAPTED_CONFIG_DIR.toAbsolutePath());
                }
            });
        } else if (event.getPackType() == PackType.SERVER_DATA) {
            event.addRepositorySource(consumer -> {
                // 1. Mount the 34 dungeon NBT structures from the official Aether 1.21.1 JAR if not bundled
                if (AetherAssetBridge.class.getResource("/data/aether/structure/gold_dungeon/gold_dungeon_boss_room.nbt") == null) {
                    AtomicBoolean foundStructures = new AtomicBoolean(false);
                    mountServerStructuresFromDirectory(ADAPTED_CONFIG_DIR, consumer, foundStructures);
                    if (!foundStructures.get() && Files.exists(ADAPTED_CONFIG_DIR_ALT)) {
                        mountServerStructuresFromDirectory(ADAPTED_CONFIG_DIR_ALT, consumer, foundStructures);
                    }
                    if (!foundStructures.get()) {
                        Path resourcePacksDir = FMLPaths.GAMEDIR.get().resolve("resourcepacks");
                        if (Files.exists(resourcePacksDir)) {
                            mountServerStructuresFromDirectory(resourcePacksDir, consumer, foundStructures);
                        }
                    }
                }

                // 2. Mount any unmodified server-side structure addon JARs placed in config/aether-adapted/server-addons/
                if (Files.exists(SERVER_ADDONS_DIR)) {
                    mountServerAddonsFromDirectory(SERVER_ADDONS_DIR, consumer);
                }
            });
        }
    }

    private static void mountClientAssetsFromDirectory(Path dir, java.util.function.Consumer<Pack> consumer, AtomicBoolean found) {
        if (!Files.exists(dir)) {
            return;
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path path : stream) {
                String filename = path.getFileName().toString().toLowerCase();
                boolean isZipOrJar = Files.isRegularFile(path) && (filename.endsWith(".jar") || filename.endsWith(".zip"));
                boolean isDirectory = Files.isDirectory(path) && !path.equals(SERVER_ADDONS_DIR);

                if (!isZipOrJar && !isDirectory) {
                    continue;
                }
                boolean isConfigDir = dir.equals(ADAPTED_CONFIG_DIR) || dir.equals(ADAPTED_CONFIG_DIR_ALT);
                if (!isConfigDir && !filename.contains("aether")) {
                    continue;
                }
                if (filename.equals("readme.txt")) {
                    continue;
                }

                Pack.ResourcesSupplier baseSupplier = isZipOrJar
                        ? new FilePackResources.FileResourcesSupplier(path)
                        : new PathPackResources.PathResourcesSupplier(path);

                Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
                    @Override
                    public PackResources openPrimary(PackLocationInfo info) {
                        return new AetherAssetPackResources(baseSupplier.openPrimary(info));
                    }

                    @Override
                    public PackResources openFull(PackLocationInfo info, Pack.Metadata metadata) {
                        return new AetherAssetPackResources(baseSupplier.openFull(info, metadata));
                    }
                };

                String cleanId = "aether_assets_" + path.getFileName().toString().toLowerCase().replaceAll("[^a-z0-9_.-]", "_");
                PackLocationInfo info = new PackLocationInfo(
                        cleanId,
                        Component.literal("The Aether - Official Assets (" + path.getFileName() + ")"),
                        PackSource.BUILT_IN,
                        Optional.empty()
                );

                Pack.Metadata metadata = new Pack.Metadata(
                        Component.literal("Official assets from " + path.getFileName()),
                        PackCompatibility.COMPATIBLE,
                        FeatureFlagSet.of(),
                        List.of()
                );

                PackSelectionConfig selectionConfig = new PackSelectionConfig(true, Pack.Position.TOP, false);
                Pack pack = new Pack(info, supplier, metadata, selectionConfig);

                consumer.accept(pack);
                found.set(true);
                Aether.LOGGER.info("[The Aether] Mounted official client asset pack from: {}", path.toAbsolutePath());
            }
        } catch (IOException e) {
            Aether.LOGGER.warn("[The Aether] Error reading asset directory {}: {}", dir, e.getMessage());
        }
    }

    private static void mountServerStructuresFromDirectory(Path dir, java.util.function.Consumer<Pack> consumer, AtomicBoolean found) {
        if (!Files.exists(dir)) {
            return;
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path path : stream) {
                String filename = path.getFileName().toString().toLowerCase();
                if (!Files.isRegularFile(path) || (!filename.endsWith(".jar") && !filename.endsWith(".zip")) || !filename.contains("aether")) {
                    continue;
                }

                Pack.ResourcesSupplier baseSupplier = new FilePackResources.FileResourcesSupplier(path);
                Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
                    @Override
                    public PackResources openPrimary(PackLocationInfo info) {
                        return new AetherStructureDataPackResources(baseSupplier.openPrimary(info));
                    }

                    @Override
                    public PackResources openFull(PackLocationInfo info, Pack.Metadata metadata) {
                        return new AetherStructureDataPackResources(baseSupplier.openFull(info, metadata));
                    }
                };

                String cleanId = "aether_structures_" + path.getFileName().toString().toLowerCase().replaceAll("[^a-z0-9_.-]", "_");
                PackLocationInfo info = new PackLocationInfo(
                        cleanId,
                        Component.literal("The Aether - Official Structures (" + path.getFileName() + ")"),
                        PackSource.BUILT_IN,
                        Optional.empty()
                );

                Pack.Metadata metadata = new Pack.Metadata(
                        Component.literal("Official NBT structure templates from " + path.getFileName()),
                        PackCompatibility.COMPATIBLE,
                        FeatureFlagSet.of(),
                        List.of()
                );

                PackSelectionConfig selectionConfig = new PackSelectionConfig(true, Pack.Position.BOTTOM, false);
                consumer.accept(new Pack(info, supplier, metadata, selectionConfig));
                found.set(true);
                Aether.LOGGER.info("[The Aether] Mounted official server structure templates (.nbt) from: {}", path.toAbsolutePath());
                return;
            }
        } catch (IOException e) {
            Aether.LOGGER.warn("[The Aether] Error mounting server structures from {}: {}", dir, e.getMessage());
        }
    }

    private static void mountServerAddonsFromDirectory(Path dir, java.util.function.Consumer<Pack> consumer) {
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path path : stream) {
                String filename = path.getFileName().toString().toLowerCase();
                if (!Files.isRegularFile(path) || (!filename.endsWith(".jar") && !filename.endsWith(".zip"))) {
                    continue;
                }

                Pack.ResourcesSupplier supplier = new FilePackResources.FileResourcesSupplier(path);
                String cleanId = "aether_server_addon_" + filename.replaceAll("[^a-z0-9_.-]", "_");
                PackLocationInfo info = new PackLocationInfo(
                        cleanId,
                        Component.literal("Aether Server Addon (" + path.getFileName() + ")"),
                        PackSource.BUILT_IN,
                        Optional.empty()
                );

                Pack.Metadata metadata = new Pack.Metadata(
                        Component.literal("Unmodified server datapack from " + path.getFileName()),
                        PackCompatibility.COMPATIBLE,
                        FeatureFlagSet.of(),
                        List.of()
                );

                // Mounted at BOTTOM so KubeJS data overrides (e.g. spacing, optional biome tags) take precedence
                PackSelectionConfig selectionConfig = new PackSelectionConfig(true, Pack.Position.BOTTOM, false);
                consumer.accept(new Pack(info, supplier, metadata, selectionConfig));
                Aether.LOGGER.info("[The Aether] Mounted unmodified server addon datapack: {}", path.toAbsolutePath());
            }
        } catch (IOException e) {
            Aether.LOGGER.warn("[The Aether] Error reading server-addons directory {}: {}", dir, e.getMessage());
        }
    }

    /**
     * Exposes ONLY {@code data/aether/structure/**.nbt} from the official Aether 1.21.1 JAR
     * so that 0 NBT structure files need to be distributed in the 26.1.2 code JAR, while preventing
     * any 1.21.1 JSON recipes, tags, loot tables, or dimension definitions from overriding 26.1.2 data.
     */
    public static class AetherStructureDataPackResources implements PackResources {
        private final PackResources delegate;

        public AetherStructureDataPackResources(PackResources delegate) {
            this.delegate = delegate;
        }

        @Nullable
        @Override
        public IoSupplier<InputStream> getRootResource(String... paths) {
            return this.delegate.getRootResource(paths);
        }

        @Nullable
        @Override
        public IoSupplier<InputStream> getResource(PackType type, Identifier id) {
            if (type == PackType.SERVER_DATA
                    && Aether.MODID.equals(id.getNamespace())
                    && id.getPath().startsWith("structure/")
                    && id.getPath().endsWith(".nbt")) {
                return this.delegate.getResource(type, id);
            }
            return null;
        }

        @Override
        public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
            if (type == PackType.SERVER_DATA
                    && Aether.MODID.equals(namespace)
                    && (path.startsWith("structure") || "structure".startsWith(path))) {
                this.delegate.listResources(type, namespace, path, (id, supplier) -> {
                    if (id.getPath().startsWith("structure/") && id.getPath().endsWith(".nbt")) {
                        output.accept(id, supplier);
                    }
                });
            }
        }

        @Override
        public Set<String> getNamespaces(PackType type) {
            return type == PackType.SERVER_DATA ? Set.of(Aether.MODID) : Set.of();
        }

        @Nullable
        @Override
        public <T> T getMetadataSection(MetadataSectionType<T> type) throws IOException {
            return this.delegate.getMetadataSection(type);
        }

        @Override
        public PackLocationInfo location() {
            return this.delegate.location();
        }

        @Override
        public String packId() {
            return this.delegate.packId();
        }

        @Override
        public Optional<KnownPack> knownPackInfo() {
            return this.delegate.knownPackInfo();
        }

        @Override
        public void close() {
            this.delegate.close();
        }
    }

    /**
     * Bridges legacy 1.21.1 Aether asset structure to Minecraft 1.21.4+.
     * Maps requests for 1.21.4 equipment, chest, and bed textures to 1.21.1 paths.
     */
    public static class AetherAssetPackResources implements PackResources {
        private final PackResources delegate;

        public AetherAssetPackResources(PackResources delegate) {
            this.delegate = delegate;
        }

        @Nullable
        @Override
        public IoSupplier<InputStream> getRootResource(String... paths) {
            return this.delegate.getRootResource(paths);
        }

        @Nullable
        @Override
        public IoSupplier<InputStream> getResource(PackType type, Identifier id) {
            if (type == PackType.CLIENT_RESOURCES) {
                if ("minecraft".equals(id.getNamespace()) && id.getPath().startsWith("atlases/")) {
                    // Use the 26.1.2 atlas definitions from our code JAR instead of 1.21.1's legacy tile paths
                    return null;
                }
                if (Aether.MODID.equals(id.getNamespace())) {
                    String path = id.getPath();
                    if (path.startsWith("textures/entity/equipment/humanoid/") || path.startsWith("textures/entity/equipment/humanoid_baby/")) {
                        String prefix = path.startsWith("textures/entity/equipment/humanoid/")
                                ? "textures/entity/equipment/humanoid/"
                                : "textures/entity/equipment/humanoid_baby/";
                        String sub = path.substring(prefix.length());
                        Identifier legacyId = mapToLegacyArmor(sub, "_layer_1");
                        if (legacyId != null) {
                            IoSupplier<InputStream> res = this.delegate.getResource(type, legacyId);
                            if (res != null) {
                                return res;
                            }
                        }
                    } else if (path.startsWith("textures/entity/equipment/humanoid_leggings/")) {
                        String sub = path.substring("textures/entity/equipment/humanoid_leggings/".length());
                        Identifier legacyId = mapToLegacyArmor(sub, "_layer_2");
                        if (legacyId != null) {
                            IoSupplier<InputStream> res = this.delegate.getResource(type, legacyId);
                            if (res != null) {
                                return res;
                            }
                        }
                    } else if (path.startsWith("textures/entity/chest/")) {
                        String sub = path.substring("textures/entity/chest/".length());
                        Identifier legacyId = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/tiles/chest/" + sub);
                        IoSupplier<InputStream> res = this.delegate.getResource(type, legacyId);
                        if (res != null) {
                            return res;
                        }
                    } else if (path.startsWith("textures/entity/bed/")) {
                        String sub = path.substring("textures/entity/bed/".length());
                        Identifier legacyId = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/tiles/bed/" + sub);
                        IoSupplier<InputStream> res = this.delegate.getResource(type, legacyId);
                        if (res != null) {
                            return res;
                        }
                    }
                }
            }
            return this.delegate.getResource(type, id);
        }

        @Nullable
        private static Identifier mapToLegacyArmor(String sub, String layerSuffix) {
            if (sub.endsWith(".png")) {
                String base = sub.substring(0, sub.length() - 4);
                return Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/armor/" + base + layerSuffix + ".png");
            } else if (sub.endsWith(".png.mcmeta")) {
                String base = sub.substring(0, sub.length() - ".png.mcmeta".length());
                return Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/armor/" + base + layerSuffix + ".png.mcmeta");
            }
            return null;
        }

        @Override
        public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
            if (type == PackType.CLIENT_RESOURCES && "minecraft".equals(namespace) && path.startsWith("atlases")) {
                return;
            }
            this.delegate.listResources(type, namespace, path, (id, supplier) -> {
                if (type == PackType.CLIENT_RESOURCES && "minecraft".equals(id.getNamespace()) && id.getPath().startsWith("atlases/")) {
                    return;
                }
                output.accept(id, supplier);
            });
            if (type == PackType.CLIENT_RESOURCES && Aether.MODID.equals(namespace)) {
                String[] materials = new String[]{"gravitite", "zanite", "neptune", "valkyrie", "phoenix", "obsidian", "sentry"};
                for (String material : materials) {
                    Identifier hId = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/equipment/humanoid/" + material + ".png");
                    if (hId.getPath().startsWith(path)) {
                        Identifier legacy = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/armor/" + material + "_layer_1.png");
                        IoSupplier<InputStream> res = this.delegate.getResource(type, legacy);
                        if (res != null) {
                            output.accept(hId, res);
                        }
                    }
                    Identifier hbId = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/equipment/humanoid_baby/" + material + ".png");
                    if (hbId.getPath().startsWith(path)) {
                        Identifier legacy = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/armor/" + material + "_layer_1.png");
                        IoSupplier<InputStream> res = this.delegate.getResource(type, legacy);
                        if (res != null) {
                            output.accept(hbId, res);
                        }
                    }
                    Identifier lId = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/equipment/humanoid_leggings/" + material + ".png");
                    if (lId.getPath().startsWith(path)) {
                        Identifier legacy = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/armor/" + material + "_layer_2.png");
                        IoSupplier<InputStream> res = this.delegate.getResource(type, legacy);
                        if (res != null) {
                            output.accept(lId, res);
                        }
                    }
                }

                if ("textures/entity/chest".startsWith(path) || path.startsWith("textures/entity/chest")) {
                    Identifier legacyChest = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/tiles/chest/treasure_chest.png");
                    IoSupplier<InputStream> res = this.delegate.getResource(type, legacyChest);
                    if (res != null) {
                        output.accept(Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/chest/treasure_chest.png"), res);
                    }
                }
                if ("textures/entity/bed".startsWith(path) || path.startsWith("textures/entity/bed")) {
                    Identifier legacyBed = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/tiles/bed/skyroot_bed.png");
                    IoSupplier<InputStream> res = this.delegate.getResource(type, legacyBed);
                    if (res != null) {
                        output.accept(Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/bed/skyroot_bed.png"), res);
                    }
                }
            }
        }

        @Override
        public Set<String> getNamespaces(PackType type) {
            return this.delegate.getNamespaces(type);
        }

        @Nullable
        @Override
        public <T> T getMetadataSection(MetadataSectionType<T> type) throws IOException {
            return this.delegate.getMetadataSection(type);
        }

        @Override
        public PackLocationInfo location() {
            return this.delegate.location();
        }

        @Override
        public String packId() {
            return this.delegate.packId();
        }

        @Override
        public Optional<KnownPack> knownPackInfo() {
            return this.delegate.knownPackInfo();
        }

        @Override
        public void close() {
            this.delegate.close();
        }
    }
}
