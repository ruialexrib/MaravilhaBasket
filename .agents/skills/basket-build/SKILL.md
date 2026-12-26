---
name: basket-build
description: Build or test MaravilhaBasket with Docker Compose, validate artifacts, prepare Android releases and troubleshoot signing.
---

Review Dockerfile, scripts/run.sh, build.sh and docs/COMPILAR.md. Run commands from the project root.

1. Check the engine with `docker version` and the model with `docker compose config -q`. Run `docker compose run --rm --build debug` for tests and compilation. Find the APK and SHA-256 checksum in build/.
2. Verify the launcher activity, version and .debug suffix. Keep the release package pt.ruialexrib.maravilhabasket.
3. For a public release, increment versionCode, update versionName and Sobre in Main.java, and review README.md and docs/ESTADO.md. The APK filename comes from the manifest.
4. For requested releases, validate silently with `docker compose -f compose.yaml -f compose.release.yaml config -q`. Follow docs/COMPILAR.md. Keep secrets out of chat and signing files out of the build context.
5. Compare the certificate fingerprint against a trusted release and verify an in-place update. If the original key is missing, provide only a debug APK and explain the incompatibility.
6. For a public ZIP, inspect `git ls-files` and run `git archive --format=zip --output=../MaravilhaBasket.zip HEAD` from the reviewed commit. Include .agents and .github. Exclude secrets and binaries.
