# MMO RPG Vortex — Google Play build (android-play/)

Play variant of Vortex: no in-game patcher, no
`REQUEST_INSTALL_PACKAGES` permission (Play policy: updates come
through Play), release bundle signed with Matthew's upload key from
`keystore.properties` (never committed; see
`keystore.properties.example`).

## Slim tree — resources are NOT in this folder

This folder is text files only. The game's `res/` binaries (PNG/OGG)
live once, in the sibling `android/` tree, as `.png.b64`/`.ogg.b64`.
The "Build Play Bundle" GitHub Actions workflow copies
`android/app/src/main/res` into `android-play/app/src/main/res` and
decodes the `.b64` files on the runner before building, so Play
resources always match the GitHub build. Consequences:

- A resource change for Play must land in `android/` res (or the
  workflow copy step must change) — a file added only under
  `android-play/app/src/main/res` would be overwritten/ignored.
- To build locally from a repo checkout, copy + decode first:

  ```bash
  cp -a ../android/app/src/main/res/. app/src/main/res/
  find app/src/main/res -name '*.b64' -print0 | while IFS= read -r -d '' f; do
    base64 -d "$f" > "${f%.b64}"; rm "$f"
  done
  ```

  Copied PNG/OGG under `res/` are gitignored — never commit them.

## Building / uploading

- CI: GitHub → Actions → "Build Play Bundle" → Run workflow →
  download the `vortex-play-aab` artifact → upload `app-release.aab`
  to Play Console by hand. Manual trigger only; never auto-publishes.
- Local: put `keystore.properties` + the upload `.jks` in this folder
  (both gitignored), then `gradle bundleRelease` →
  `app/build/outputs/bundle/release/app-release.aab`. Without the
  keystore the bundle is unsigned and Play Console rejects it — by
  design.
- Bump `versionCode` in `app/build.gradle.kts` before EVERY Play
  upload, closed test included, or Play rejects the bundle.
