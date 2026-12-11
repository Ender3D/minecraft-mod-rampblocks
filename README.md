# Ramp Blocks (Smooth Slopes, Corners, Caps & Full Vanilla Coverage)

Building roofs, roads, terrain transitions, and diagonal structures in vanilla Minecraft normally forces you into blocky stair steps or awkward slab ledges. Standard stairs break smooth sightlines, while traditional slope mods rely on hardcoded textures that clash with resource packs or leave out half the block palette.

**Ramp Blocks** introduces dynamically generated, smooth-sloped variants for virtually every solid full-cube block in Minecraft—featuring **7 distinct architectural shapes**, custom micro-step collision for effortless walking, same-material block merging, clean diagonal selection wireframes, automatic hidden-face culling, weather-blocking roofs, and live texture inheritance that adapts seamlessly to any resource pack.

---

## Features

* **7 Architectural Shapes Across 350+ Base Materials:** Automatically generates `<block>_ramp`, `<block>_gentle_ramp`, `<block>_vertical_ramp`, `<block>_half_vertical_ramp`, `<block>_pyramid_ramp`, `<block>_ridge_ramp`, and `<block>_wall_spike` variants across the vanilla palette—including planks, logs, stone, bricks, concrete, terracotta, copper, quartz, wool, dirt, and biome-tinted grass blocks.
* **Smart Stair-Style Placement, Corner Merging & Slab-Like Re-Merging:**
  * Standard ramps behave just like vanilla stairs—place them right-side up or upside down, rotate them in all four cardinal directions, and watch adjacent ramps automatically snap into clean inner and outer corners.
  * Clicking the sloped or diagonal face of a straight **Standard Ramp** or **Vertical Ramp** with the exact same ramp item merges both halves cleanly back into the full solid base block.
* **2-Block Gentle Slopes with Auto-Corners & Smart Resizing:** Build shallow 26.5° inclines using Gentle Ramps (`LOWER` 0.0–0.5 and `UPPER` 0.5–1.0).
  * Automatically connects into seamless **inner and outer corners** across matching `LOWER` and `UPPER` tiers.
  * Placing a Gentle Ramp directly in front of a `LOWER` Gentle Ramp automatically places the `UPPER` half.
  * Right-clicking an existing Gentle Ramp with any **shovel** or **Gentle Ramp** toggles between halves on the fly with material-matched block placement sounds.
* **Vertical Ramps, Half Vertical Ramps, Pyramid Caps, Ridge Caps & Wall Spikes:**
  * **Vertical Ramps:** 45-degree triangular wall/pillar blocks that orient to whichever corner quadrant you click.
  * **Half Vertical Ramps:** Quarter-block 90°-corner wedges that meet vertical ramp diagonals cleanly to form crisp 90-degree finished wall corners (right-click with a Half Vertical Ramp to mirror left/right).
  * **Pyramid Caps:** 4-sided roof peaks (and inverted ceiling tips) to cleanly cap off sloped pyramid roofs.
  * **Ridge Caps:** Triangular gable-ended prism caps (and inverted V-troughs) to finish standard A-frame roofs cleanly.
  * **Wall Spikes:** Horizontal 4-sided pyramids that mount flush against walls for battlements, traps, and gothic builds.
* **Smooth Collision, Weather Blocking & Automatic Face Culling:** Standalone block implementations with micro-stepped `VoxelShape` hitboxes and uphill movement assist let players walk and sprint smoothly up inclines without jumping, paired with custom diagonal block highlight wireframes, automatic hidden-face culling against solid blocks, full rain/snow roof protection, and waterlogging support.
* **Live Resource Pack & High-Res Compatibility:** Dynamically extracts textures, planar UVs, directional shading normals, smooth ambient occlusion, and biome tinting from each base block's live model at runtime—supporting 16x vanilla up through 128x+ resource packs out of the box.
* **Custom 3D Inventory & Hand Models:** Every shape renders as a distinct, properly angled 3D model in your hotbar, inventory, item frames, and both first- and third-person hands.
* **3 Organized Creative Tabs & Full Survival Integration:** Separates blocks cleanly into **Ramp Blocks**, **Ramp Slopes & Walls**, and **Ramp Caps & Spikes** tabs, complete with self-dropping loot tables, inherited mining tool tags, and full Crafting Table + Stonecutter recipes.

---

## How It Works

Instead of relying on thousands of rigid JSON blockstate models, Ramp Blocks builds its geometry procedurally at startup using the Fabric Renderer API.

1. **Dynamic Registry Scanning:** During initialization, `RampRegistry` inspects `BuiltInRegistries.BLOCK` for eligible full-cube blocks (filtering out non-cube shapes, liquids, gravity blocks, unbreakable technical blocks, and block entities) and registers all 7 shape variants for each material.
2. **Procedural Mesh Baking & Culling:** When chunks, items, or block highlights render, `RampBlockStateModel`, `RampSpecialItemRenderer`, and `RampOutlineRenderer` query the base block's live `BlockStateModel` for its top, bottom, and side sprites and project them onto smooth sloped meshes with directional normals, planar side UVs, and automatic full-face culling.
3. **Full Survival Parity:** Every registered variant inherits the base block's hardness, blast resistance, sound group, map color, light level, heightmap weather-blocking tags, and mining speed tags, and can be crafted in either a **Crafting Table** or a **Stonecutter**.

---

## Crafting & Usage

### Crafting Table Recipes
* **Standard Ramp (6x):** 3 matching base blocks in a bottom-left stair pattern (`#  ` / `## ` / `###`).
* **Gentle Ramp (6x):** 4 matching base blocks in a shallow step pattern (`  #` / `###`).
* **Vertical Ramp (6x):** 6 matching base blocks in a top-left diagonal pattern (`###` / `## ` / `#  `).
* **Half Vertical Ramp (8x):** 3 matching base blocks in a compact corner (`## ` / `#  `).
* **Pyramid Cap (4x):** 4 matching base blocks in a peak pattern (` # ` / `###`).
* **Ridge Cap (6x):** 3 matching base blocks in a gable arch (` # ` / `# #`).
* **Wall Spike (4x):** 4 matching base blocks in a side-pointing wedge (`#  ` / `## ` / `#  `).

### Stonecutter
* Place **1 base block** into a Stonecutter to craft **1** of any Ramp variant directly.

### Placement Controls
* **Standard & Gentle Ramps:** Aim at the **bottom half** of a block face for right-side-up placement, or the **top half** for upside-down placement. Place adjacent ramps at 90° angles to form automatic inner and outer corners.
* **Merging Matching Ramps:** Click the sloped/diagonal face of a straight **Standard Ramp** or **Vertical Ramp** while holding the exact same ramp item to re-merge both halves into a full solid block (hold Shift/Sneak to place adjacent instead).
* **Gentle Ramp Resizing:** Place a Gentle Ramp behind a `LOWER` Gentle Ramp to auto-place the `UPPER` half, or **right-click** an existing Gentle Ramp while holding any **shovel** or **Gentle Ramp** to toggle between `LOWER` and `UPPER`.
* **Pyramid Caps & Ridge Caps:** Aim at the **bottom half** of a block face for upright roof peaks, or the **top half** for inverted ceiling caps. Ridge Caps align automatically with the horizontal direction you face.
* **Vertical & Half Vertical Ramps:** Vertical Ramps snap to whichever of the 4 corner quadrants you click; Half Vertical Ramps align flush to walls and can be mirrored by **right-clicking** with another Half Vertical Ramp.
* **Wall Spikes:** Click directly on any vertical wall face to mount the spike pointing outward.

---

## Installation & Requirements

1. Install **Fabric Loader** for **Minecraft 26.3**.
2. Install **Fabric API** (required).
3. Drop `rampblocks-1.0.0.jar` into your `.minecraft/mods` (and server `mods`) folder.
