# Ramp Blocks (Smooth Slopes, Corners & Full Vanilla Coverage)

Building roofs, roads, terrain transitions, and diagonal structures in vanilla Minecraft normally forces you into blocky stair steps or awkward slab ledges. Standard stairs break smooth sightlines, while traditional slope mods rely on hardcoded textures that clash with resource packs or leave out half the block palette.

**Ramp Blocks** introduces dynamically generated, 45-degree sloped variants for virtually every solid full-cube block in Minecraft—complete with automatic inner and outer corner connections, upside-down placement, and live texture inheritance that adapts seamlessly to any resource pack.

---

## Features

* **350+ Vanilla Block Variants:** Automatically scans and registers `<block>_ramp` variants across the entire vanilla palette—including planks, logs, stone, bricks, concrete, terracotta, copper, quartz, wool, dirt, and biome-tinted grass blocks.
* **Smart Stair-Style Placement & Corner Merging:** Behaves just like vanilla stairs. Place ramps right-side up or upside down, rotate them in all four cardinal directions, and watch adjacent ramps automatically snap into watertight inner and outer corners.
* **True 45° Geometry & Voxel Hitboxes:** Features smooth diagonal collision and outline shapes that let players walk and sprint effortlessly up slopes without jumping, plus full waterlogging support.
* **Live Resource Pack & High-Res Compatibility:** Rather than bundling static textures, Ramp Blocks dynamically extracts textures, UVs, and biome tinting directly from the base block's live model at runtime—supporting 16x vanilla up through 128x+ resource packs out of the box.
* **Custom 3D Inventory & Hand Models:** Every ramp renders as a clean, properly scaled 3D diagonal wedge in your hotbar, inventory, item frames, and both first- and third-person hands.
* **Dedicated Creative Tab & Survival Integration:** Includes an organized **Ramp Blocks** Creative Mode tab, self-dropping loot tables, inherited mining tool tags (axe, pickaxe, shovel, hoe, and tool tiers), and full Crafting Table + Stonecutter recipes.

---

## How It Works

Instead of relying on hundreds of rigid JSON blockstate models, Ramp Blocks builds its geometry procedurally at startup using the Fabric Renderer API. 

1. **Dynamic Registry Scanning:** During initialization, `RampRegistry` inspects `BuiltInRegistries.BLOCK` for eligible full-cube blocks while filtering out non-cube shapes, liquids, gravity blocks, unbreakable technical blocks, and block entities.
2. **Procedural Mesh Baking:** When chunks or items render, `RampBlockStateModel` and `RampSpecialItemRenderer` query the base block's live `BlockStateModel` for its top, bottom, and side sprites and project them cleanly onto straight, inner-corner, or outer-corner wedge meshes.
3. **Full Survival Parity:** Every registered ramp inherits the base block's hardness, blast resistance, sound group, map color, light level, and mining speed tags, and can be crafted either in a **Crafting Table** (3 base blocks in a stair pattern → 6 ramps) or a **Stonecutter** (1 base block → 1 ramp).

---

## Crafting & Usage

* **Crafting Table:** Arrange **3 matching base blocks** in a standard stair pattern to craft **6 Ramps**.
* **Stonecutter:** Place **1 base block** into a Stonecutter for **1 Ramp**.
* **Placement:**
  * Aim at the **bottom half** of a block face to place a right-side-up ramp.
  * Aim at the **top half** of a block face to place an upside-down ramp.
  * Place ramps at 90-degree angles to automatically form **inner** and **outer** corners.

---

## Installation & Requirements

1. Install **Fabric Loader** for **Minecraft 26.3**.
2. Install **Fabric API** (required).
3. Drop `rampblocks-1.0.0.jar` into your `.minecraft/mods` (and server `mods`) folder.
