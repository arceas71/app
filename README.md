# War Planner
Unofficial offline Clash of Clans screenshot planner. Import a full zoomed-out screenshot, manually annotate the Town Hall and major defenses, choose air or ground, then generate a suggested entry and funnel. No screen capture, accessibility service, network access, or automated gameplay. The heuristic does not automatically identify buildings or account for all walls, traps, equipment, troop levels or housing limits. Annotations are not persisted between process restarts.

## Install via GitHub
Place the `coc-attack-planner` folder and `.github/workflows/coc-attack-planner.yml` in the repository root. The workflow builds on push to main or manual dispatch, uploads an APK artifact and creates a prerelease. Repository Actions must be enabled and allow contents write access. Debug signatures can vary by runner; uninstall older versions if signatures conflict. No release is published until the workflow succeeds.

## Build locally
Java 17, Gradle 8.9 and Android SDK 35. From this folder run `gradle :app:assembleDebug`. This project is not build-tested here.
