# Galaxy device-skin frame sources

Every frame below is taken verbatim from a public GitHub repository (no
hand-drawn artwork). SVG sources in this folder are rasterized to PNG with
`tools/rasterize_galaxy_skins.js`; the remaining frames are PNGs copied
as-is into `app/src/main/skinAssets/skins/`.

| Skin | Bundled file | Upstream source |
|---|---|---|
| Galaxy S5 | `skin-galaxy-s5.png` | `RTIInternational/SMART` — `docs/device-mockups/galaxy_s5/galaxy_s5_port_black.png` @ `f2af5fc` (classic device-mockups set) |
| Galaxy S8 | `skin-galaxy-s8.png` | `koenbok/Framer` — `extras/DeviceResources/samsung-galaxy-s8-midnight-black.png` |
| Galaxy S9 | `skin-galaxy-s9.png` | `budtmo/docker-android` — AVD skin `mixins/configs/devices/skins/samsung_galaxy_s9/device_Port.png` @ `f5ab95f`, cropped tightly to the phone, masked to its rounded-rect outline, with the 1440×2960 display punched transparent (phone pixels verbatim) |
| Galaxy S20 | `skin-galaxy-s20.png` | `aloisdeniel/flutter_device_preview` — `samsung_galaxy_s20/frame.g.dart` + `screen.g.dart` @ `ee630a9`, mechanically transcribed path-for-path to `galaxy-s20.svg` |
| Galaxy S21 | `skin-galaxy-s21.png` | `jonnyjackson26/device-frames-media` — `device-frames-output/Android Phone/Samsung Galaxy S21/Black/frame.png` (screen rect from its `mask.png`) |
| Galaxy S23 | `skin-galaxy-s23.png` | `musicits/phone-mockup-studio` — `frameSVG()` output for `galaxys23` (`galaxy-s23.svg`) |
| Galaxy S24 | `skin-galaxy-s24.png` | `UDaLink/mockup-deck` — generated `galaxy-s24` SVG in `packages/device-frames/src/generated/frames.ts`, graphite color tokens substituted (`galaxy-s24.svg`) |
| Galaxy S25 | `skin-galaxy-s25.png` | `musicits/phone-mockup-studio` — `frameSVG()` output for `galaxys25` (`galaxy-s25.svg`) |
| Galaxy S26 | `skin-galaxy-s26.png` | `AryanPatil5/openbezels` — `test/snapshots/galaxy-s26.svg` (MIT, `galaxy-s26.svg` here) |

Screen rectangles in `skins.json` were measured from these exact files
(transparent-hole bounds / spec geometry), not estimated from renders.

No verifiable raw front-frame asset exists on GitHub for Galaxy S5 Edge
(no such Samsung model was ever released), Galaxy S10 (only promo/wireframe
art found), Galaxy S22 base (only an S22 Ultra frame and front+back
marketing photos found), or Galaxy A17 (only a back-view icon found), so
those skins are not shipped rather than faked.
