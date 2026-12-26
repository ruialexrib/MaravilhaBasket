# Building with Docker

Install [Docker Desktop](https://docs.docker.com/desktop/) with Linux containers or Docker Engine with the [Compose plugin](https://docs.docker.com/compose/install/). Use a current Compose v2 from PowerShell, macOS Terminal or Bash at the repository root. Docker supplies Java, Node.js and the Android SDK. No host Gradle installation is required.

## First build

Check that `docker version` reports a server and `docker compose version` works. The image downloads JDK 21, Node.js 24 and official Android SDK 35 tools. Review the [SDK terms](https://developer.android.com/studio/terms). Android binaries require Linux amd64. Enable amd64 emulation on ARM.

```sh
docker compose run --rm --build debug
```

The build runs tests, compiles Java, creates DEX files, packages resources, aligns the APK, signs it and verifies it. Find the APK and SHA-256 checksum under `build/`. The filename includes the manifest version. The first build takes longer while dependencies download. Use `--build` to include changes. The scripts run inside the container with networking disabled.

**MaravilhaBasket Teste** can coexist with the family installation. Docker stores the local test certificate in the `debug-key` volume. Running `docker compose down -v` deletes that certificate. Actions uses a different debug key, so installing its APK may require removing the earlier debug app.

The default `https://exemplo.invalid/lista` endpoint deliberately has no service. Choose **Configurar ligação** (Set up connection) or set `DEBUG_ENDPOINT` in `.env` to a test Worker. Use synthetic data only.

For tests alone, run `docker compose run --rm --build test`.

## Build a release update

1. Keep the original `MaravilhaBasket.p12` and password file private and outside the project. Store the password on a single UTF-8 line without a BOM. An update requires the original signing key.
2. Copy `.env.example` to `.env` using `Copy-Item .env.example .env` in PowerShell or `cp .env.example .env` in Bash. Preserve any configured file.
3. Set `ENDPOINT` to the real HTTPS URL ending in `/lista`. Set `KEYSTORE_FILE` and `PASSWORD_FILE` to absolute paths. Use single quotes for spaces and forward slashes on Windows, e.g. `'C:/Private Keys/MaravilhaBasket.p12'`. Keep the password out of `.env`.
4. Increment `versionCode` and update `versionName` in the manifest and the **Sobre** (About) text. Rebuilding 2.9 alone does not create a newer release.
5. Validate and build with the commands below.

```sh
docker compose -f compose.yaml -f compose.release.yaml config -q
docker compose -f compose.yaml -f compose.release.yaml run --rm --build release
```

Only the release service mounts private files under `/run/secrets`. The build context and image exclude them. Review the code before granting access to keys. The signing process reads the password in the container. The endpoint remains visible in the APK. Compare the certificate SHA-256 fingerprint from `apksigner` with a trusted previous release. The APK checksum identifies the file itself.

## Continuous integration

On pushes, pull requests and manual runs, **Android and Worker** uses Compose and retains the debug APK and checksum for seven days. It does not deploy to Cloudflare, use release keys or distribute production builds. Check the Actions tab for results and review any plan limits.

## Troubleshooting

| Symptom | Check |
| --- | --- |
| Docker daemon unavailable | Start Docker and verify the Linux engine connection. |
| Download or checksum failure | Check networking and SDK versions in Dockerfile. Keep integrity checks enabled. |
| Missing signing file | Check paths in .env and Docker Desktop folder sharing. |
| Incompatible installation | Compare package and certificate. Keep the family app installed while diagnosing signing errors. |
| Changes missing | Run Compose from the project root with --build. |

## Generate a private Worker with Docker

For a new family only, run from the project root. Keep the private directory beside the repository. On Linux, run as your own user so you can access the files.

### Bash on Linux or macOS

```bash
mkdir -p ../private
docker compose run --rm --build --user "$(id -u):$(id -g)" -e HOME=/private -v "$(cd ../private && pwd):/private" --entrypoint node test servidor/preparar.mjs
```

### PowerShell with Docker Desktop

```powershell
$destination = (New-Item -ItemType Directory -Force ../private).FullName
docker compose run --rm --build -e HOME=/private -v "${destination}:/private" --entrypoint node test servidor/preparar.mjs
```

Verify that the generated subfolder contains `Worker.js`, `Family.txt` and `Administrator.txt`. Keep all three private. For existing families, preserve the current secrets when updating the Worker.
