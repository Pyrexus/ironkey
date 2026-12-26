# IronKey website

The landing page uses Compose Multiplatform, Material 3 Expressive and Kotlin/Wasm. It has a separate Gradle project so Android builds do not resolve the web toolchain.

The site reuses the Android app's Google Sans Flex font and vector drawables, along with the four README images. Additional rounded icons come from [Google Material Design Icons](https://github.com/google/material-design-icons) under the [Apache 2.0 license](public/MaterialIcons-LICENSE.txt). The production bundle also includes the [font license](../docs/licenses/GoogleSansFlex-OFL.txt).

## Verify and publish

Push site changes to a branch under `site/` for GitHub Actions to build the production bundle, exercise release selection and run the browser checks. Review captures are retained for two days. To publish from `main`, run **IronKey website** manually in Actions. A normal merge does not publish the website.

The workflow invokes `gradle -p site wasmJsBrowserDistribution` with JDK 21. The Pages root is `site/build/dist/wasmJs/productionExecutable/`. Serve it with the WebAssembly MIME type and keep the trailing slash in the project URL.

## Browser behavior

- A lightweight HTML page provides direct links while Compose loads or if WebAssembly GC or WebGL 2 is unavailable.
- The browser fetches public GitHub releases, including previews. The universal APK and extension are selected independently. The checksum must come from the APK release. When GitHub is unreachable, the page identifies its bundled links as archived downloads.
- The phone uses fictional entries. Its digits are for demonstration only. Only palette and color mode are stored in browser preferences.
- The 4K video and animated README overview load on demand. Native video controls support seeking and fullscreen playback.
