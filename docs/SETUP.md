# Family setup and administration

## Quick start

### 1. Build the app

Install Docker Desktop or Docker Engine with Compose v2. From the project root, run

```sh
docker compose run --rm --build debug
```

This runs the tests and generates a debug APK and its SHA-256 checksum. Install `build/MaravilhaBasket-2.12-debug.apk` on your phone. It can coexist with the release app.

The APK contains no family server address. If you already have your family's Worker URL and access code, skip to step 3.

### 2. Set up a new family server

> [!IMPORTANT]
> The generator creates new access codes. For an existing installation, follow the [upgrade instructions](#upgrading-an-existing-installation) and keep your current secrets.

1. Create a Cloudflare Worker and an empty D1 database. Bind the database to the Worker as `DB`. Use separate resources and codes for each family.
2. Follow the [Docker instructions](COMPILAR.md#generate-a-private-worker-with-docker) or run `node servidor/preparar.mjs` with Node.js 24 from the project root. Keep the three generated files in the private folder under your home directory, outside Git.
3. Paste only the contents of `Worker.js` into the Cloudflare Worker editor and deploy. The root URL should return the MaravilhaBasket name and `D1 OK`.

### 3. Connect your phone

1. Select **Configurar ligação** (Set up connection) on first launch. To change the server later, open **Menu → Administração → Ligação à base de dados** (Administration → Database connection). Enter the Worker's HTTPS URL, test it and save. Check the domain before entering any codes. The test only checks the service response.
2. Sign in with the code in `Family.txt`. Keep `Administrator.txt` for the administrator.
3. To revoke access on the previous server, sign out before switching. Switching clears saved codes and cached data on this phone. To move data between servers, export JSON from the source and import it at the destination.

<details>
<summary>Alternative setup using Worker environment secrets</summary>

1. Create a Worker and a D1 database. In `servidor/`, copy `wrangler.example.toml` to `wrangler.toml` and enter your resource names and IDs. The Worker creates its tables on first use.
2. Generate independent codes with `openssl rand -hex 12` for the family and `openssl rand -hex 24` for the administrator. Store them in a password manager.
3. Hash each lowercase hexadecimal code with SHA-256 without a trailing newline. In a private Bash terminal, use `read -rs CODE; printf %s "$CODE" | sha256sum; unset CODE`. Set `INITIAL_HASH` and `ADMIN_HASH` to the respective 64-character digests.
4. Deploy the generic Worker with the `DB` binding. Configure the server on each phone. New databases start empty.
5. Run `node test.mjs` from `servidor/` with Node.js 24. Tests use synthetic credentials and in-memory SQLite.

</details>

## App updates

On 2.11, launch the release app or use the manual update check to install 2.12. On older versions, install the latest APK manually. A connection saved explicitly on the phone remains available. If the previous version relied on a built-in address, configure the server and sign in again. Save the address and codes privately before upgrading. No old credentials go to a newly configured host.

Android 2.17 changes the GitHub repository address. Install it before the repository is renamed, following the [rename guide](GITHUB.md#rename-the-existing-repository). Older installations that miss the transition may require a manual signed APK update.

On launch the release app checks the latest public GitHub release without credentials. A private repository, a network failure or a rate limit leaves the app usable. Retry in **Sobre → Verificar atualizações**. Debug builds skip the updater.

Publish a stable tag such as `v2.22.1` with a single `MaravilhaBasket-2.22.1-release.apk` and the SHA-256 in the release notes. The app asks before downloading, verifies the GitHub asset digest, package name, newer version and matching signer, then hands off to Android. Allow installation from this source when prompted and confirm the system installer. Declining leaves the current app installed.

## Shopping history

**Histórico → Detalhes** opens a full page. Use the back arrow to return or carry missing items forward. **Eliminar compra do histórico** asks for confirmation before removing one trip for everyone. The current list and backups remain unchanged. Restoring an older backup can bring the record back.

Worker 2.6 adds `removeTrip` for enrolled devices with active sessions. A family code alone is insufficient. Supply `id`, the original `stamp` and `confirm: true`. The response contains the refreshed 50 most recent trips. A stale record returns HTTP 409. Test the Worker first and preserve the existing secrets and DB binding during deployment. Older Workers still support history viewing but reject deletion. Rolling back disables deletion and does not restore deleted rows.

## Voice input

Open **Menu → Voz** (Voice) to choose between local dictation and the Android speech service. If local dictation fails, **Só desta vez** (Just this once) applies to the current request. **Usar sempre** (Always use) saves your preference on this device. The external service may send audio to its provider.

## Export and recovery

Open **Menu → Administração → Exportar ou importar dados** (Administration → Export or import data). Choose a destination in the Android file picker. OneDrive appears only when its file provider is available and configured. **Exports are unencrypted. Store them in a private folder.**

- **Excel** includes *Current list* and *History*. Quantities stay in the item text. Times use `Europe/Lisbon`. Cells contain text, including values beginning with formula characters. Excel files are for review only.
- **JSON** supports recovery. Each backup contains `format` (MaravilhaBasket), `version` (1), `exportedAt` (Unix milliseconds), `items` and `trips`. Items contain `id`, `name` and `done` (0 or 1). Trips contain `id`, `stamp` and `items`. Exports exclude codes and sessions.

The server validates imports up to 15 MB and adds missing IDs only. Later trips remain intact. An old item can reappear if its ID is missing from the current list.

Exports include all trips subject to device and service memory limits. Automatic backups in the same D1 database cover the current list and up to 50 trips. The Worker rotates through 30 daily slots and 12 pre-completion slots. The first use of the day triggers the daily backup.

## Security

The family code grants access to the shared list. The administrator code grants access to full history, session management and imports. Keep keys, passwords, private configurations and exports out of Git. Share the server URL privately and verify its domain on each device.

With a secure screen lock, the app encrypts the administrator code using AES-GCM and an Android Keystore key. Android asks you to verify your identity before reusing it. Without a secure lock, enter the code each time. Close the panel before handing someone your phone. To remove the saved code, choose **Esquecer código de administração** (Forget administrator code).

Sessions last 90 days from enrolment. For existing sessions, the clock starts when the updated Worker first initialises the new D1 configuration. Sign in again with the current family code after expiry. When the server rejects a session, the app clears its cache and saved administrator code. Expiry cannot remotely wipe an offline device.

### Upgrading an existing installation

Save a private export and the previous Worker version. Validate the update against a test D1 database. Update the Worker first, retaining the secrets and `DB` binding, then update the app.

The Worker adds `mb_parts` and a `session_start` entry in `mb_config` without changing the API. It reads older backups and splits large new backups across rows. The previous Worker cannot restore split backups. If you roll back, preserve the database and use the export or reinstate a compatible reader before restoring split backups.

## Development

Run the address and Worker tests with synthetic data.

```sh
docker compose run --rm --build test
```

To test address handling outside Docker with JDK 21, run

```sh
javac -d build android/ServerAddress.java tests/ServerAddressTest.java
java -cp build pt.ruialexrib.maravilhabasket.ServerAddressTest
```

- [Builds, troubleshooting and release signing](COMPILAR.md)
- [GitHub repository setup](GITHUB.md)
- [Codex instructions](../AGENTS.md) and [project status](ESTADO.md)
