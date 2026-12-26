<div align="center">

<img src="docs/assets/maravilhabasket.svg" width="96" alt="MaravilhaBasket shopping basket">

# MaravilhaBasket

### One shopping list for the whole family.

![Version 2.10](https://img.shields.io/badge/version-2.10-111b2e)
![Android 8 or later](https://img.shields.io/badge/Android-8%2B-16835f?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-37536e?logo=openjdk&logoColor=white)
![Cloudflare Workers](https://img.shields.io/badge/Cloudflare-Workers-F38020?logo=cloudflare&logoColor=white)
![D1](https://img.shields.io/badge/D1-SQLite-315677?logo=sqlite&logoColor=white)
![Docker Compose](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)

Developed by [Rui Ribeiro](https://github.com/ruialexrib)

[Highlights](#highlights) · [Quick start](#quick-start) · [Security](#security) · [Build guide](docs/COMPILAR.md)

</div>

---

## About

**MaravilhaBasket** is a native Android app for shared family shopping. Someone at home can add milk while you're at the supermarket. As you tick items off, everyone can see what's left to buy.

Each family runs its own Cloudflare Worker and D1 database. You can switch servers without rebuilding the app. **The Android interface and voice input use European Portuguese.** This guide includes the labels you'll see on screen.

## Highlights

- **Shared list.** Type or dictate items and mark them as purchased.
- **Shopping history.** Review the last 50 trips and carry missing items forward.
- **Offline viewing.** Read the last saved copy on your phone. Changes require a connection.
- **Device management.** Review active sessions, revoke access and rotate the family code.
- **Full exports.** Review all trips in Excel or save a JSON backup for recovery.

### From one trip to the next

Suppose you add bread, milk and coffee. If coffee is out of stock, tick off the bread and milk. When you finish shopping, keep coffee on the next list. You can also bring it back later from **Histórico → Detalhes** (History → Details).

Added something by mistake? Choose **Retirar** (Remove) and confirm. Earlier trips stay intact.

### Voice input

Open **Menu → Voz** (Voice) to choose between local dictation and the Android speech service. If local dictation fails, **Só desta vez** (Just this once) applies to the current request. **Usar sempre** (Always use) saves your preference on this device. The external service may send audio to its provider.

## Technology

| Component | Technology | Source |
| --- | --- | --- |
| Android app | Native Java, Android 8+, minimum API 26, target API 35 | [Android](android/) |
| API | Cloudflare Workers, JavaScript and HTTPS | [Worker](servidor/worker/index.js) |
| Storage | Cloudflare D1 in production, in-memory SQLite for tests | [Service tests](servidor/test.mjs) |
| Excel | Direct XLSX generation | [Workbook.java](android/Workbook.java) |
| Build | Docker Compose, JDK 21, Node.js 24 and Android SDK without Gradle | [Dockerfile](Dockerfile) |
| Continuous integration | GitHub Actions, tests and debug APK | [Workflow](.github/workflows/android.yml) |

## Quick start

### 1. Build the app

Install Docker Desktop or Docker Engine with Compose v2. From the project root, run

```sh
docker compose run --rm --build debug
```

This runs the tests and generates a debug APK and its SHA-256 checksum. Install `build/MaravilhaBasket-2.10-debug.apk` on your phone. It can coexist with the release app.

The default endpoint is deliberately invalid. If you already have your family's Worker URL and access code, skip to step 3.

### 2. Set up a new family server

> [!IMPORTANT]
> The generator creates new access codes. For an existing installation, follow the [upgrade instructions](#upgrading-an-existing-installation) and keep your current secrets.

1. Create a Cloudflare Worker and an empty D1 database. Bind the database to the Worker as `DB`. Use separate resources and codes for each family.
2. Follow the [Docker instructions](docs/COMPILAR.md#generate-a-private-worker-with-docker) or run `node servidor/preparar.mjs` with Node.js 24 from the project root. Keep the three generated files in the private folder under your home directory, outside Git.
3. Paste only the contents of `Worker.js` into the Cloudflare Worker editor and deploy. The root URL should return the MaravilhaBasket name and `D1 OK`.

### 3. Connect your phone

1. Select **Configurar ligação** (Set up connection) on the sign-in screen or **Menu → Ligação à base de dados** (Database connection). Enter the Worker's HTTPS URL, test it and save. Check the domain before entering any codes. The test only checks the service response.
2. Sign in with the code in `Family.txt`. Keep `Administrator.txt` for the administrator.
3. To revoke access on the previous server, sign out before switching. Switching clears saved codes and cached data on this phone. To move data between servers, export JSON from the source and import it at the destination.

<details>
<summary>Alternative setup using Worker environment secrets</summary>

1. Create a Worker and a D1 database. In `servidor/`, copy `wrangler.example.toml` to `wrangler.toml` and enter your resource names and IDs. The Worker creates its tables on first use.
2. Generate independent codes with `openssl rand -hex 12` for the family and `openssl rand -hex 24` for the administrator. Store them in a password manager.
3. Hash each lowercase hexadecimal code with SHA-256 without a trailing newline. In a private Bash terminal, use `read -rs CODE; printf %s "$CODE" | sha256sum; unset CODE`. Set `INITIAL_HASH` and `ADMIN_HASH` to the respective 64-character digests.
4. Deploy the generic Worker with the `DB` binding. You can set `ENDPOINT` at build time or configure the server in the app. New databases start empty.
5. Run `node test.mjs` from `servidor/` with Node.js 24. Tests use synthetic credentials and in-memory SQLite.

</details>

## Export and recovery

Open **Menu → Administração → Exportar ou importar dados** (Administration → Export or import data). Choose a destination in the Android file picker. OneDrive appears only when its file provider is available and configured. **Exports are unencrypted. Store them in a private folder.**

- **Excel** includes *Current list* and *History*. Quantities stay in the item text. Times use `Europe/Lisbon`. Cells contain text, including values beginning with formula characters. Excel files are for review only.
- **JSON** supports recovery. Each backup contains `format` (MaravilhaBasket), `version` (1), `exportedAt` (Unix milliseconds), `items` and `trips`. Items contain `id`, `name` and `done` (0 or 1). Trips contain `id`, `stamp` and `items`. Exports exclude codes and sessions.

The server validates imports up to 15 MB and adds missing IDs only. Later trips remain intact. An old item can reappear if its ID is missing from the current list.

Exports include all trips subject to device and service memory limits. Automatic backups in the same D1 database cover the current list and up to 50 trips. The Worker rotates through 30 daily slots and 12 pre-completion slots. The first use of the day triggers the daily backup.

## Security

The family code grants access to the shared list. The administrator code grants access to full history, session management and imports. Keep keys, passwords, private configurations and exports out of Git. The server URL embedded in the APK is visible.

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

- [Builds, troubleshooting and release signing](docs/COMPILAR.md)
- [GitHub repository setup](docs/GITHUB.md)
- [Codex instructions](AGENTS.md) and [project status](docs/ESTADO.md)

---

Developed by [Rui Ribeiro](https://github.com/ruialexrib) · MaravilhaBasket
