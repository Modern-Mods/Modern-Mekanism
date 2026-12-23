# ⚡ Mekanism — Changelog

## 🚀 [10.8.8-26.2] 22/12/2026 23:59

### Additions
- Port of Modern Mekanism to Minecraft 26.2 (NeoForge 26.2.0.95, Java 25), based on the 10.8.7 version for 26.1.2 with all its features.
- Fluid Tanks can now turn items into other items using the fluid they hold (concrete powder + water becomes concrete, 125 mB per item). New recipe type `mekanism:tank_converting`, usable from datapacks.
- Added horse armor for Bronze, Lapis Lazuli, Osmium, Refined Glowstone, Refined Obsidian and Steel (config `<material>BodyArmor`).
- Added 18 new Robit skins, Robit tint and eye color, skins of premium accounts by name, "Dinnerbone", "Grumm" and "Jeb_" easter eggs, and Robits that follow you across dimensions.
- Added the Baby Parched, Baby Blaze, Baby Breeze, Baby Witch, Baby Pillager, Baby Vindicator, Baby Evoker, Baby Ravager and Baby Illusioner, with spawn eggs, config options, drops, advancements and biome blacklist tags (`blacklist_baby_*`).

### Fixes
- Fixed the item bars (energy, fluids and chemicals) of buckets, energy cubes and chemical tanks not being drawn in the JEI ingredient list (new optional mixin, only applied when JEI is installed).
- Fixed the crash when a hopper inserted a fluid container into the input slot of a Fluid Tank.
- Fixed the sawmill recipes issue from 10.7.20.
- Fixed a black screen at startup caused by empty animation frames in some textures.

### Changes
- The Oredictionificator now converts as many items as fit in its output slot at once, instead of one item per tick.
- Updated the incompatibility with Applied Mekanistics: it requires version 1.0.0 or higher.
- Added velrondevs and joanfo360 to the authors of the mod.
- The MekaSuit and SPS render types now use their own shaders, as in the official Mekanism for 26.2.
- Item definitions, models, blockstates, equipment and particles are now produced by data generation; the translations other than English are no longer kept in the repository.
- The FramedBlocks integration is excluded from this version, because FramedBlocks has no 26.2 version yet.

## 🚀 [10.8.7-26.1.2] 20/12/2026 23:58

### Additions
- Fluid Tanks can now turn items into other items using the fluid they hold. Put concrete powder in the input slot of a Fluid Tank with water and it becomes concrete in the output slot, using 125 mB of water per item. It works with the 16 colors, with hoppers, and nothing is used if the output slot is full. The new recipe type `mekanism:tank_converting` can also be used from datapacks.
- Added horse armor for Bronze, Lapis Lazuli, Osmium, Refined Glowstone, Refined Obsidian and Steel, with the same stats as in the official Mekanism (6, 4, 11, 11, 25 and 7 protection). The protection can be changed in the config with the `<material>BodyArmor` options.
- Added the Baby Parched, with its spawn egg, config options, drops and advancements, like the other baby mobs.
- Added the Baby Blaze, Baby Breeze, Baby Witch, Baby Pillager, Baby Vindicator, Baby Evoker, Baby Ravager and Baby Illusioner, with their spawn eggs, config options, drops and advancements, like the other baby mobs.

### Fixes
- Fixed a crash when a hopper (or any other automation) inserted a bucket or any other fluid container into the input slot of a Fluid Tank ("A root transaction ... is already active on this thread"). The same problem with fluid containers from other mods is fixed too.

### Changes
- The Oredictionificator now converts as many items as fit in its output slot at once, instead of one item per tick.
- Updated the incompatibility with Applied Mekanistics: its message and its version range now say that it requires version 1.0.0 or higher.
- Added velrondevs and joanfo360 to the authors of the mod.

### Lineas de codigo cambiadas
+1440 −50

## 🚀 [10.8.6-26.1.2] 11/12/2026 19:02

### Additions
- Added 18 new Robit skins: Arrivedbog, Chill, Cult Lovato, Cult Owner, Goten, Herobrine (and its Builder, Mage, Spy, Stalker and Warrior variants), Joanfo, Matheu, Miguel, Mushashi, Pikachu Empresario and Troe.
- Added a tint to Robits. The skin window has a new "Tint Color" button that colors the whole Robit (including the white parts of the skin, but not its face) and an "Eye Color" button that colors only its eyes. Both open the color picker, which has an On / Off option.
- A Robit named after one of the new skins now takes that skin completely.
- A Robit named after a premium Minecraft account now takes the skin of that player, adapted to the Robit. The skin is downloaded by the client, so it takes a few seconds to appear. This also works on the Robit item.
- A Robit named "Dinnerbone" or "Grumm" is upside down, and one named "Jeb_" changes through all the colors, both on the Robit and on its item.
- Robits that are following you now teleport with you when you change dimension or teleport far away (Waystones, teleport requests, /tp).
- The Robit item keeps its tint and eye color when it is picked up with shift + right click, and shows them in the inventory.

### Fixes
- Fixed the item counts and the text of the search bar not being visible in the Portable QIO Dashboard (and in other text drawn with colors without transparency).

### Changes
- The mod name in the chat messages, the creative tab and the other texts is now "Modern Mekanism".

### Lineas de codigo cambiadas
+1579 −142

## 🚀 [10.8.5-26.1.2] 10/12/2026 15:34

### Additions
-

### Fixes
- Fixed Jade showing no tooltip at all on Mekanism and addon blocks when playing on a dedicated server. The server must be updated too.

### Changes
-

### Lineas de codigo cambiadas
+40 −37

## 🚀 [10.8.4-26.1.2] 10/12/2026 00:55

### Additions
-

### Fixes
- Fixed Energy Cubes and other Mekanism blocks rendering incorrectly when ModernFix has dynamic resources enabled.

### Changes
-

### Lineas de codigo cambiadas
+3 −1

## 🚀 [10.8.3-26.1.2] 07/12/2026 20:05

### Additions
-

### Fixes
- Fixed a crash on startup when Iris is installed.
- Fixed a server crash that could happen while saving a world containing Universal Cables, Mechanical Pipes or Pressurized Tubes.

### Changes
-

### Lineas de codigo cambiadas
+48 −25

## 🚀 [10.8.2-26.1.2] 07/12/2026 14:51

### Additions
-

### Fixes
- Fixed a crash when picking up an Energy Cube, or another item with a special 3D model, from the ground.

### Changes
-

### Lineas de codigo cambiadas
+3 −2

## 🚀 [10.8.1-26.1.2] 06/12/2026 17:52

### Additions

-

### Fixes
- Fixed a black screen on startup in modpacks that use FramedBlocks (such as All the Mods 11).

### Changes

-

### Lineas de codigo cambiadas
+108 −70

## 🚀 [10.8.0-26.1.2] 03/12/2026 20:58

Initial 26.1.2 Release

### Additions

### Fixes

### Changes

### Lineas de codigo cambiadas
