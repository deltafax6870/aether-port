# LGPL-3.0 Modification Notice (The Aether - NeoForge 26.1.2.126 continuation)

## 1. Original Work & Copyright Holders
- **Original Project:** The Aether (`com.aetherteam.aether`)
- **Upstream Repository:** https://github.com/The-Aether-Team/The-Aether
- **Original Authors & Copyright Holders:** The Aether Team & Gilded Games (AlphaMode, baguchi, bconlon, Blodhgarm, Burning Cactus, Drullkus, Hugo Payn, Jaryt, Katie 'Oz' Payn, quek, Raptor, reetam, RENREN, sunsette, and contributors).
- **Source Code License:** GNU Lesser General Public License v3.0 (`LGPL-3.0-only` / `LGPL-3.0-or-later`). Full license texts are provided in `LICENSE.txt` (LGPL-3.0) and `COPYING.GPL3.txt` (GPL-3.0).
- **Assets License:** All original visual assets, textures (`.png`), audio/music (`.ogg`), 3D models, translations, and structure templates (`.nbt`) of The Aether are **All Rights Reserved (ARR)** by The Aether Team and their respective authors.
  - **Original Aether PNG, OGG, and NBT media are mounted from the unchanged official archive rather than bundled in this adaptation.**
  - The JSON descriptors remaining in this build (`assets/aether/items/`, `assets/aether/equipment/`, `assets/aether/models/equipment/`, `assets/minecraft/atlases/`, and `data/aether/`) consist of new 26.1.2 compatibility definitions created for this port and outputs of the LGPL-3.0 Java data generators (`com.aetherteam.aether.data.generators.*`) adapted to the 26.1.2 registry schema.

---

## 2. Notice of Modifications (Pursuant to LGPL-3.0 Section 4 & GPL-3.0 Section 5)
This software contains modified versions of The Aether's LGPL-3.0 source code, adapted to run on **Minecraft 26.1.2 / NeoForge 26.1.2.126** (Java 25 toolchain).

- **Date of Modifications:** October – November 2026
- **Nature & Summary of Modifications:**
  1. **Engine & Registry Port to NeoForge 26.1.2.109 (Java 25):**
     - Migrated `ResourceLocation` references to `Identifier` and updated `CompoundTag` / `ValueInput` / `ValueOutput` serialization APIs.
     - Migrated item properties, armor attributes, and recipes (`ItemStackTemplate`, `Recipe.CommonInfo`, `CookingBookInfo`) to the modern Data Components architecture.
     - Adapted dimension definitions (`the_aether.json`) and time synchronization (`SunAltarUpdatePacket`) to the `WorldClock`, `Timeline`, and `EnvironmentAttributes` systems.
  2. **Client Rendering & UI Pipeline:**
     - Updated entity and block entity renderers, particle layers, boss health overlays, and screens (`Book of Lore`, `Sun Altar`, `Incubator`) to `EntityRenderState`, `RenderPipelines`, and `GuiGraphicsExtractor`.
     - Added 26.1.2 `EquipmentAsset` definitions (`assets/aether/equipment/*.json`) and item model definitions (`assets/aether/items/*.json`).
  3. **Autonomous Aether Accessories Subsystem:**
     - Replaced external `owo-lib` / `accessories-neoforge` dependency with an internal NeoForge `AttachmentType` implementation (`AetherAccessoryAttachment`, `AetherAccessoriesMenu`, `AetherAccessoryPlayerLayer`) supporting all 8 dedicated Aether accessory slots.
  4. **External Official Asset & Structure Bridge (`AetherAssetBridge.java`):**
     - Added runtime mounting of textures, sounds, models, blockstates, language files, and the 34 `.nbt` dungeon structure templates directly from the unmodified official `aether-1.21.1-1.5.10-neoforge.jar` archive stored in `config/aether-adapted/` (automatically fetched on first startup from the official Modrinth CDN / The Aether Team Maven with SHA-512 verification).
     - Original Aether binary artwork and structure files remain in the external archive.

## December 2026 continuation

Retained all 838 runtime Java sources from the community adaptation; preserved
31 legacy developer generators separately. Updated runtime descriptors for
NeoForge 26.1.2.126. Isolated client sound, dialogue, and payload handler bodies
from dedicated-server verification; migrated banner/chain/pack metadata and split
item/armor texture atlases; fixed missing native item descriptors and Moa rendering.
Accessory holders now follow native entity attachment lifetimes. Reset packets
perform real creative-authorized server updates; survival inventory changes use
authoritative server cursor state. Creator links and dependency attribution are
included in `licenses/UPSTREAM.md`.

This private local compatibility build includes two unchanged legacy Mojang
spawn-egg textures from the official Minecraft 1.21.1 client. They retain their
original ownership and are not licensed by the LGPL source-code license.
