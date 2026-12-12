# The Aether — unofficial NeoForge 26.1.2 port

[**Optimization report, benchmark data, and plots**](optimization.md) · [Reproduction and contribution guide](CONTRIBUTING.md)

This repository contains an unofficial downstream port and engine adaptation of
**The Aether** (1.5.8) for Minecraft 26.1.2 and NeoForge 26.1.2.126.

This project is not affiliated with, endorsed by, or supported by Mojang,
Microsoft, The Aether Team, or Gilded Games. Do not report issues specific to
this 26.1.2 port to the upstream maintainers.

## Requirements

- Minecraft 26.1.2
- NeoForge 26.1.2.126 or a compatible 26.1.2 build
- Java 25
- Nitrogen Internals `26.1.2-1.3.5-neoforge` (install alongside this mod)
- Cumulus Menus `26.1.2-2.0.15-neoforge` (install alongside this mod)

The same JAR must be installed on the server and on each client.

## External assets (All Rights Reserved)

This source repository and the compiled `-adapted` JAR contain **0 `.png`
textures and 0 `.ogg` audio files** from The Aether. All original visual,
audio, and structure assets remain **All Rights Reserved** by The Aether Team
(see `LICENSE-ASSETS.txt`).

At runtime, `AetherAssetBridge.java` mounts the original textures, sounds,
models, translations, and dungeon structure templates directly from the
unmodified official `aether-1.21.1-1.5.10-neoforge.jar` archive stored in
`config/aether-adapted/` (automatically fetched from the official Modrinth CDN
with SHA-512 verification on first launch).

## Build

Prepare the checksum-locked publisher dependencies first:

```sh
python3 tools/bootstrap.py
./gradlew build
```

The bootstrap extracts only the required native Nitrogen/Cumulus libraries from
a verified official publisher archive and downloads the pinned optional compile
dependencies. It never installs or executes the parent game mod.


```powershell
.\gradlew.bat clean build
```

The compiled JAR is written to `build/libs`. This checkout selects `native.gradle`
through `settings.gradle` and uses Java 25 / Gradle 9.2.1. For local compilation,
place the two required native dependency JARs in `.local/dependencies/`. Optional
Jade, JEI, REI, Cloth Config, Architectury, and Lootr native compile dependencies
belong in `.local/optional/`; they are not automatically installed at runtime.

All 838 original runtime Java sources in the community adaptation are retained.
The 31 legacy developer data-generator sources remain in `src/legacyDatagen/java`;
their old APIs have not been migrated. Generated gameplay resources are supplied
in `src/generated/resources` and are validated at runtime.

Isolated validation uses `-PportNativeChecks runNativeCheckServer` or
`-PportNativeChecks runNativeCheckClient`. These tasks use separate fixture worlds.
They do not connect to a production server. Original assets are mounted from the
unchanged official archive described above; place that archive in `.local/` to
preseed the fixture configuration without a first-launch download.

## License and source

The original mod source code and this downstream adaptation are distributed
under the GNU Lesser General Public License v3.0 (`LGPL-3.0`). Both required
license texts are included: `LICENSE.txt` (GNU LGPL v3.0) and
`COPYING.GPL3.txt` (GNU GPL v3.0).

Modification details and attribution are documented in `NOTICE.md`. Asset
licensing terms are documented in `LICENSE-ASSETS.txt`.

Anyone distributing a compiled version of this port must also provide the
corresponding LGPL-3.0 source and preserve the license and notices. This local checkout also retains two unchanged legacy Mojang spawn-egg textures
for private compatibility testing; they are not covered by the source license.
Do not treat those game assets as newly licensed source artwork.

## Upstream project

- The Aether (The Aether Team): https://github.com/The-Aether-Team/The-Aether

## Public servers and modpacks

The LGPL-3.0 license permits use of the adapted code on public servers and
inclusion in modpacks, provided that recipients receive access to the matching
source code and license notices and that no All Rights Reserved assets are
redistributed without permission from their copyright holders.

## Adaptation provenance

See [creator and dependency attribution](licenses/UPSTREAM.md) and `NOTICE.md`.
The current continuation isolates client code from dedicated-server class loading,
uses entity-owned accessory runtime attachments, restores real accessory reset
networking, enforces server inventory authority, migrates native component and
atlas descriptors, and fixes Moa variant/saddle rendering.
