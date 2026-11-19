# Nudgey — Ocean Theme Asset Pack

This pack contains **56 individually cropped PNG assets** from the previously generated ocean-themed contact sheets and activity mockups, plus **21 full-screen ocean UI reference images**.

## Folders
- `app_icons/set_01/` — 5 main app-icon variations (transparent outer rounded corners), with extra 512 × 512 resized versions.
- `app_icons/set_02/` — 4 alternate logo icons, with extra 512 × 512 resized versions.
- `feature_icons/set_01/` — 12 illustrated app feature/navigation icons.
- `feature_icons/set_02/` — 10 alternate feature icons.
- `illustrations/marine_life/` — turtle, dolphin, jellyfish, manta ray, coral, and oyster/pearl crops.
- `backgrounds/preview_options/` — four low-resolution background *previews*.
- `backgrounds/cropped_scenes/` — 2 background fragments.
- `hero_compositions/` — 2 hero graphics containing logos and text.
- `activities/gallery_thumbnails/` — 6 activity card artwork crops.
- `activities/featured_and_quickpicks/` — 5 featured/quick-pick activity crops.
- `reference_screen_mockups/` — 21 full-screen ocean-themed UI concepts, *not* discrete component source files.
- `source_contact_sheets/` — the two generated source art sheets.
- `PREVIEW_CONTACT_SHEET.jpg` — index and visual overview of cropped assets.
- `asset_manifest.json` — every generated file, crop coordinates, and its source.
- `ASSET_GUIDE.md` — file-by-file purpose, dimensions, status, and recommended use for every item.

## Important limitations
- These are precise **raster crops from flattened AI-generated composite images**, not source-layer art, SVGs, 3D models, nor individually AI-generated high-resolution originals.
- App icons use transparent *outer corners*; most feature icons and illustrations retain original navy/blue artwork backgrounds.
- Some activity thumbnail crops include overlaid clock badges or UI elements from the source. They should be used as prototypes/reference assets, not automatically shipped as final production art.
- 512-pixel variants are **upscaled** for convenient import; they contain no more genuine image detail than the native crop.
- The four `backgrounds/preview_options` are only small thumbnails, not full-resolution wallpapers.
- AI-generated screen mockups may include **invented analytics values or copy**. Connect real app state and accessibility-safe UI components rather than hardcoding data from screenshots.

## Import guidance (Android)
Place relevant PNGs under `app/src/main/res/drawable-nodpi/` (or appropriate drawables). Use `Image`/`AsyncImage` in Jetpack Compose or `ImageView` in XML. Avoid using flattened screen mockups as interactive UI; rebuild text, buttons, icons, and progress indicators natively.
