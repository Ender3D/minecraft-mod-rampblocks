# Ramp Blocks (Smooth Slopes, Glass Panes, Mixed-Material Merging & Full Vanilla Coverage)

Building roofs, roads, skylights, terrain transitions, and diagonal structures in vanilla Minecraft normally forces you into blocky stair steps, jagged glass staircases, or awkward single-material ledges. Standard stairs break smooth sightlines, while traditional slope mods rely on hardcoded textures that clash with resource packs or leave out half the block palette.

**Ramp Blocks** introduces dynamically generated, smooth-sloped variants for virtually every solid full-cube block and glass block in Minecraft—featuring **9 distinct architectural shapes** (including translucent sloped and gable glass panes), **mixed-material block merging** (combine two different ramps, a ramp + gable glass pane, or two different slabs into a single block space), custom micro-step collision for effortless walking, clean diagonal selection wireframes, automatic hidden-face culling, weather-blocking roofs, and live texture inheritance that adapts seamlessly to any resource pack.

---

## Features

* **9 Architectural Shapes Across 350+ Base Materials & All Glass Types:**
  * **7 Solid Block Shapes:** Automatically generates `<block>_ramp`, `<block>_gentle_ramp`, `<block>_vertical_ramp`, `<block>_half_vertical_ramp`, `<block>_pyramid_ramp`, `<block>_ridge_ramp`, and `<block>_wall_spike` variants across the vanilla palette—including planks, logs, stone, bricks, concrete, terracotta, copper, quartz, wool, dirt, and biome-tinted grass blocks.
  * **2 Translucent Glass Pane Shapes:** Automatically generates `<glass>_ramp_pane` and `<glass>_gable_pane` variants for **Glass**, **Tinted Glass**, and all **16 Stained Glass** colors—rendered on the translucent layer with proper stained-glass tinting and iron bar/pane wall attachment.
* **Mixed-Material Block Merging (2-in-1 Composite Blocks):**
  * **Two-Tone Ramps:** Right-click any placed **Standard Ramp** with a **different** material's Standard Ramp to merge both opposing wedges into a single full-cube block displaying both materials cleanly.
  * **Ramp + Gable Glass Pane (Skylight & Clerestory Windows):** Right-click any placed **Standard Ramp** with any **Gable Pane** (clear, tinted, or stained glass) to embed the triangular glass pane directly into the open half of the ramp block.
  * **Two-Tone Vertical Ramps:** Right-click any placed **Vertical Ramp** with a **different** material's Vertical Ramp to fuse both diagonal halves into a single two-tone vertical block.
  * **Mixed Vertical Slabs (Double Slabs):** Right-click the inner flat face of any vanilla single **Bottom Slab** or **Top Slab** with a **different** slab type to combine both into a single two-material full block.
  * **Full Survival Drop Support:** Breaking any combined block drops both individual constituent items back cleanly, and middle-clicking (Pick Block) selects the primary material.
* **Smart Stair-Style Placement, Corner Merging & Same-Material Re-Merging:**
  * Standard ramps behave just like vanilla stairs—place them right-side up or upside down, rotate them in all four cardinal directions, and watch adjacent ramps automatically snap into clean inner and outer corners.
  * Clicking the sloped or diagonal face of a straight **Standard Ramp** or **Vertical Ramp** with the **exact same** ramp item merges both halves cleanly back into the full solid base block (hold Shift/Sneak to place adjacent instead).
* **2-Block Gentle Slopes with Auto-Corners & Smart Resizing:** Build shallow 26.5° inclines using Gentle Ramps (`LOWER` 0.0–0.5 and `UPPER` 0.5–1.0).
  * Automatically connects into seamless **inner and outer corners** across matching `LOWER` and `UPPER` tiers.
  * Placing a Gentle Ramp directly in front of a `LOWER` Gentle Ramp automatically places the `UPPER` half.
  * Right-clicking an existing Gentle Ramp with any **shovel** or **Gentle Ramp** toggles between halves on the fly with material-matched block placement sounds.
* **Sloped Glass Panes, Gable Glass Panes, Vertical Ramps, Caps & Wall Spikes:**
  * **Ramp Panes:** 2px-thick 45-degree sloped glass panes that meet corner-to-corner across adjacent rows for seamless glass roofs and skylights.
  * **Gable Panes:** Centered triangular glass panes designed to fill the vertical triangle under sloped roofs—automatically snapping to match adjacent or clicked Standard Ramps, or manually flippable on the fly.
  * **Vertical Ramps:** 45-degree triangular wall/pillar blocks that orient to whichever corner quadrant you click.
  * **Half Vertical Ramps:** Quarter-block 90°-corner wedges that meet vertical ramp diagonals cleanly to form crisp 90-degree finished wall corners (right-click with a Half Vertical Ramp to mirror left/right).
  * **Pyramid Caps:** 4-sided roof peaks (and inverted ceiling tips) to cleanly cap off sloped pyramid roofs.
  * **Ridge Caps:** Triangular gable-ended prism caps (and inverted V-troughs) to finish standard A-frame roofs cleanly.
  * **Wall Spikes:** Horizontal 4-sided pyramids that mount flush against walls for battlements, traps, and gothic builds.
* **Smooth Collision, Weather Blocking & Automatic Face Culling:** Standalone block implementations with micro-stepped `VoxelShape` hitboxes and uphill movement assist let players walk and sprint smoothly up inclines without jumping, paired with custom diagonal block highlight wireframes, automatic hidden-face culling against solid blocks, full rain/snow roof protection, and waterlogging support.
* **Live Resource Pack & High-Res Compatibility:** Dynamically extracts textures, planar UVs, directional shading normals, smooth ambient occlusion, and biome tinting from each base block's live model at runtime—supporting 16x vanilla up through 128x+ resource packs out of the box.
* **Custom 3D Inventory & Hand Models:** Every shape (including translucent glass panes) renders as a distinct, properly angled 3D model in your hotbar, inventory, item frames, and both first- and third-person hands.
* **Streamlined Creative Tab with Shape Sub-Tabs & Material Filter:** Houses all variants inside a single **Ramp Blocks** Creative tab equipped with **9 left-side shape filter tabs** (*All Shapes, Standard Ramps, Gentle Ramps, Vertical Ramps, Half Vertical Ramps, Pyramid Caps, Ridge Caps, Wall Spikes, Glass Panes*) and a **top-right material cycle button** (*All Materials, Wood & Planks, Stone & Bricks, Copper & Metals, Terracotta/Concrete/Wool*).
---

## How It Works

Instead of relying on thousands of rigid JSON blockstate models, Ramp Blocks builds its geometry procedurally at startup using the Fabric Renderer API.

1. **Dynamic Registry Scanning:** During initialization, `RampRegistry` inspects `BuiltInRegistries.BLOCK` for eligible full-cube blocks (filtering out non-cube shapes, liquids, gravity blocks, unbreakable technical blocks, and block entities) to register all 7 solid shapes, and scans glass blocks (`Glass`, `Tinted Glass`, and `Stained Glass`) to register the 2 glass pane shapes.
2. **Procedural Mesh Baking & Composite Block Entities:** When chunks, items, or block highlights render, `RampBlockStateModel`, `RampSpecialItemRenderer`, and `RampOutlineRenderer` query the base block's live `BlockStateModel` for its top, bottom, and side sprites and project them onto smooth sloped meshes with directional normals, planar side UVs, and automatic full-face culling. Mixed-material blocks (`CombinedRampBlock`, `CombinedVerticalRampBlock`, `CombinedSlabBlock`) store both base block IDs inside a `CombinedBlockEntity` and render both meshes dynamically in one block space.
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
* **Ramp Pane (12x):** 3 matching glass blocks in a diagonal line (`#  ` / ` # ` / `  #`).
* **Gable Pane (12x):** 3 matching glass blocks in a gable arch (` # ` / `# #`).

### Stonecutter
* Place **1 base block** (or **1 glass block** for glass panes) into a Stonecutter to craft **1** of any Ramp or Pane variant directly.

### Placement & Merging Controls
* **Standard & Gentle Ramps:** Aim at the **bottom half** of a block face for right-side-up placement, or the **top half** for upside-down placement. Place adjacent ramps at 90° angles to form automatic inner and outer corners.
* **Merging Same-Material Ramps:** Click the sloped/diagonal face of a straight **Standard Ramp** or **Vertical Ramp** while holding the **exact same** ramp item to re-merge both halves into a full solid block (hold Shift/Sneak to place adjacent instead).
* **Merging Different Materials (Ramps, Glass & Slabs):**
  * Right-click a placed **Standard Ramp** with a **different** Standard Ramp or any **Gable Pane** to combine both into a single block.
  * Right-click a placed **Vertical Ramp** with a **different** Vertical Ramp to combine both into a two-tone vertical block.
  * Right-click the inner flat face of a single vanilla **Slab** with a **different** Slab to create a mixed double slab.
* **Gentle Ramp Resizing:** Place a Gentle Ramp behind a `LOWER` Gentle Ramp to auto-place the `UPPER` half, or **right-click** an existing Gentle Ramp while holding any **shovel** or **Gentle Ramp** to toggle between `LOWER` and `UPPER`.
* **Ramp Panes & Gable Panes:** Aim at the bottom or top half of a face for upright or inverted glass slopes. Place a **Gable Pane** against or beside a **Standard Ramp** to auto-orient it to the roof slope, or **right-click** a placed Gable Pane with another Gable Pane to mirror left/right (**Shift + right-click** to flip top/bottom).
* **Pyramid Caps & Ridge Caps:** Aim at the **bottom half** of a block face for upright roof peaks, or the **top half** for inverted ceiling caps. Ridge Caps align automatically with the horizontal direction you face.
* **Vertical & Half Vertical Ramps:** Vertical Ramps snap to whichever of the 4 corner quadrants you click; Half Vertical Ramps align flush to walls and can be mirrored by **right-clicking** with another Half Vertical Ramp.
* **Wall Spikes:** Click directly on any vertical wall face to mount the spike pointing outward.
* **Creative Tab Filtering:** Open the **Ramp Blocks** tab in Creative Mode, click the **left-side shape icons** to filter by shape, and **left- or right-click the top-right material icon** to cycle between material categories.

---

## Installation & Requirements
1. Install **Fabric Loader** (`>=0.20.1`) for **Minecraft 26.3** (requires **Java 25+**).
2. Install **Fabric API** (required).
3. Drop the mod JAR into your `.minecraft/mods` (and server `mods`) folder.
