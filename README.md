<div align="center">

<img src="docs/assets/maravilhabasket.svg" width="96" alt="MaravilhaBasket shopping basket">

# MaravilhaBasket

### A shared family shopping list with optional AI suggestions.

[![Version 2.23](docs/assets/version.svg)](https://github.com/ruialexrib/maravilha-basket/releases/tag/v2.23)
![Android 8 or later](https://img.shields.io/badge/Android-8%2B-16835f?logo=android&logoColor=white)

[![Android](https://github.com/ruialexrib/maravilha-basket/actions/workflows/android.yml/badge.svg)](https://github.com/ruialexrib/maravilha-basket/actions/workflows/android.yml)
[![Security](https://github.com/ruialexrib/maravilha-basket/actions/workflows/security.yml/badge.svg)](https://github.com/ruialexrib/maravilha-basket/actions/workflows/security.yml)
[![Docker](https://github.com/ruialexrib/maravilha-basket/actions/workflows/docker-security.yml/badge.svg)](https://github.com/ruialexrib/maravilha-basket/actions/workflows/docker-security.yml)
[![Release](https://github.com/ruialexrib/maravilha-basket/actions/workflows/release-integrity.yml/badge.svg)](https://github.com/ruialexrib/maravilha-basket/actions/workflows/release-integrity.yml)

**[Download the latest APK](https://github.com/ruialexrib/maravilha-basket/releases/latest)**

Developed by [Rui Ribeiro](https://github.com/ruialexrib)

</div>

Type or dictate items in European Portuguese, share the list with your family and tick things off as you shop. GroqCloud can suggest groceries you often buy, list ingredients for a dish and group items by category. All AI features are optional. An [optional ChatGPT integration (read-only by default)](#connect-chatgpt-optional-mcp) can consult the list and recent shopping history.

**Upgrading to Android 2.23** requires Worker 2.14 and Firebase configuration for optional notifications. Existing baskets and history are preserved.

## Add by barcode

Tap the barcode icon beside **Voz** and **IA**. Allow camera access, centre an EAN or UPC barcode and check the suggested product. The package size stays in the name, so the quantity counts packages by default. Tap **Adicionar** to add it. If the camera or lookup is unavailable, choose manual entry or voice.

[ZXing Core](https://github.com/zxing/zxing) decodes frames on the phone. The app sends the number directly to [Open Food Facts](https://world.openfoodfacts.org/) for a live lookup. It sends no photographs, family list or credentials and stores no barcode catalogue. Product data is community supplied under [ODbL](https://opendatacommons.org/licenses/odbl/1-0/). Coverage varies by product.

## AI suggestions, recipes and categories

**Recipes (Android 2.22 and Worker 2.13).** In the current basket, tap **IA → Assistente de receitas**, enter a dish, choose 1 to 20 servings and tap **Gerar ingredientes**. Review the quantities and tick the ingredients to buy. Items matched by name in the current basket are marked **Já está no cesto**. Check variants and quantities before tapping **Adicionar**. The preview does not change the basket.

**Family notifications (Android 2.23 and Worker 2.14).** Turn on **Notificações** to receive a count of items added by other sessions after five minutes and an alert when someone finishes shopping. A paired watch can mirror the phone's notifications.

<details>
<summary>Configure optional Firebase notifications</summary>

1. In Firebase, register Android package `pt.ruialexrib.maravilhabasket` and download `google-services.json`. For debug builds, also register `pt.ruialexrib.maravilhabasket.debug` and download the updated file. Enable the Firebase Cloud Messaging HTTP v1 API.
2. In [Google Cloud](https://console.cloud.google.com/iam-admin/serviceaccounts), create a dedicated service account in the same project with only the Firebase Cloud Messaging API Admin role (`roles/firebasecloudmessaging.admin`). Under Keys, create a JSON key. Keep both files in the local ignored `secrets/` directory. Never include the private key in Android or source control.
3. In the Worker settings, create two encrypted secrets. Set `FCM_ANDROID` to the contents of google-services.json and `FCM_SERVICE_ACCOUNT` to the complete service account JSON. Deploy Worker 2.14 with the existing DB binding and access settings. It creates the subscription table automatically. Add a Cron Trigger with `* * * * *` to check for due summaries and retries every minute.
4. On Android with Google Play services, enable **Notificações**, grant permission and allow the paired watch to mirror the app. The test button checks local display only. Add items from another session and allow five to six minutes plus delivery time. Completing a purchase triggers an immediate delivery attempt. Verify that the originating session stays silent.

</details>

**Recipe dictation (Android 2.22.1).** Tap the microphone beside the dish name to dictate a single phrase in European Portuguese. Review or edit it before generating ingredients. This uses the same local recognition preference and optional phone service as list dictation.

**Suggestions.** Tap **IA**, choose **Artigos habituais** if prompted and confirm the request. The Worker checks the last ten trips for missing products bought at least twice. It groups common pack sizes and uses the time between purchases to avoid suggesting items too soon. Choose what you need and tap **Guardar**. Only selected items are added.

**Categories.** Automatic classification has a separate switch. Unclassified items appear under **Outros**. Tap the tag beside any item to correct its category for the whole family, including past trips. Manual choices take priority and work without AI.

<details>
<summary>Set up GroqCloud and review what gets shared</summary>

1. In **Administração → Configurar sugestões**, enter a Groq model ID that supports JSON object mode and your API key. Tap **Guardar**. The Worker stores the key encrypted in D1. For GPT-OSS models the Worker uses strict JSON output. If Groq is unavailable, the Worker returns suggestions based on shopping history alone.
2. To enable automatic classification, open **Administração → Gerir categorias → Ativar classificação por IA**. You can also create your own categories here.

| Feature | What the Worker sends to Groq |
| --- | --- |
| Suggestions | Names and purchase counts for up to 30 eligible items per confirmed request. Up to 12 suggestions are shown. Matching results are reused for up to 24 hours. Purchase dates stay on the Worker. |
| Recipes | Only the dish description and serving count. Up to 24 ingredients per preview and one request per family every 15 seconds. The Worker checks for duplicates locally. |
| Automatic classification | Category labels and up to 20 unclassified item names per minute from the list or history while enabled. |

Groq usage may incur charges. Use **Desativar** in the suggestions settings to remove the key and turn off all AI features.

</details>

## Shopping and history

Use **+** or the pencil to set a quantity, unit and optional shared note. Press the keyboard action for a quick name-only entry. Editing preserves the original addition date and purchase status. Item notes are separate from AI prompts.

Tap the red bin and confirm. **Desfazer** cancels pending removals for six seconds after the last confirmation. Leaving the app commits pending removals immediately.

Under **Preferências**, select **Modo supermercado** and tap **Aplicar** for larger text and an always-on screen while shopping. Tap **Sair do modo** to restore the normal view. Pull down to refresh the current list or history.

Use **Preferências** to show or hide addition dates, toggle category grouping or sort by date. Hold an item name and drag it within its group to save a custom order for that basket on your phone. Carried items keep their original addition date.

Tap **Concluir compra** to carry missed items over to the next list. Open **Histórico** to review past trips.

You can read the last saved list offline. Changes require a connection. Administrators can export to Excel or back up purchases as JSON.

## How it works

```mermaid
flowchart TD
    A[Android phone 1] <-->|HTTPS| W[Cloudflare Worker]
    B[Android phone 2] <-->|HTTPS| W
    C[Android phone 3] <-->|HTTPS| W
    W <--> D[(Cloudflare D1)]
    W <-.-> G[GroqCloud · Optional AI]
    T[ChatGPT] -.-> M[Optional MCP Worker]
    M -.->|Read| D
    M -.->|Authorized changes| W
```

When someone adds milk, the Worker checks their session and saves the item in D1 alongside the shared list and shopping history. Other phones pick up the change on their next refresh. The active list normally checks every five seconds.

GroqCloud provides optional suggestions, ingredient lists and categories. ChatGPT uses a separate Worker with read-only access by default. The Android app checks GitHub Releases directly for updates.

## Get started

The app is in European Portuguese. If your family already has a server, ask for its HTTPS address and family code. Otherwise, [set up a new server](#set-up-a-new-family-server-on-cloudflare) first.

1. Install the APK from GitHub Releases. Starting with 2.11, the app checks for public updates at launch and asks before downloading.
2. Open **Configurar ligação** (Set up connection), enter the Worker URL and select **Testar ligação** (Test connection). Check the domain and look for `D1 OK` before selecting **Guardar ligação** (Save connection).
3. Sign in with your family code.

## Set up a new family server on Cloudflare

One person sets this up once per family. The Worker runs the API and D1 stores the shared list and shopping history.

> [!IMPORTANT]
> The generator creates new access codes. For an existing family, follow the [upgrade guide](docs/SETUP.md#upgrading-an-existing-installation) to keep your current codes and data.

1. **Create the database.** In the [Cloudflare dashboard](https://dash.cloudflare.com/), open **D1 SQL Database**, select **Create database** and give it a name such as `family-shopping`. Leave it empty. The Worker creates the tables on first sign-in.
2. **Create the Worker.** Open **Workers & Pages → Create application**, choose the **Hello World** template, pick a name and select **Deploy**.
3. **[Connect D1 to the Worker](https://developers.cloudflare.com/d1/best-practices/remote-development/).** Open the Worker, go to **Bindings → Add binding → D1 database**, set the variable name to exactly `DB`, select the database from step 1 and save the binding.
4. **Generate the private files.** Download and extract this repository. With Node.js 24 installed, run the following command from the project root, or [use Docker instead](docs/COMPILAR.md#generate-a-private-worker-with-docker).

   ```sh
   node servidor/preparar.mjs
   ```

5. **Deploy the API.** Open the private folder printed by the command. In the Worker's **Edit code** screen, replace the sample code with the contents of the generated `Worker.js` and select **Deploy**. Open the Worker's HTTPS URL in a browser and check for `MaravilhaBasket 2.14 | D1 OK`.
6. **Connect the family.** Share the Worker URL and the code in `Family.txt` privately with family members. Keep `Administrator.txt` for the administrator. Never commit any of the three generated files. Follow [Get started](#get-started) on each phone.

[Server setup and security](docs/SETUP.md) · [Backups and recovery](docs/SETUP.md#export-and-recovery) · [Build with Docker](docs/COMPILAR.md)


## Connect ChatGPT (optional MCP)

MaravilhaBasket MCP is an independent, experimental Cloudflare Worker, read-only by default. ChatGPT can consult the current list, pending products, recent shopping history, product searches, frequencies, statistics and categories. Optional write access can add, remove, mark and finish purchases through the original API after explicit authorization. No APK update or change to the original API is required.

### Set up MCP for a new family database on Cloudflare

1. **Set up the family server first.** Follow [Set up a new family server on Cloudflare](#set-up-a-new-family-server-on-cloudflare). Create the shopping database, bind it to the original Worker as `DB`, deploy its private code and sign in once through Android so the shopping tables are initialized. For a test installation, add only synthetic products. If the family already has a working server, reuse its shopping database instead of creating or resetting it.
2. **Create the authorization database.** In the [Cloudflare dashboard](https://dash.cloudflare.com/), open **D1 SQL Database → Create database**. Name the new empty database, for example `family-shopping-mcp-auth`. The MCP Worker creates its authorization tables automatically. This database must be separate from the shopping database.
3. **Create a second Worker.** Open **Workers & Pages → Create application**, choose **Hello World**, name it (for example `maravilhabasket-mcp`) and select **Deploy**. Do not overwrite the original family Worker.
4. **Add both D1 bindings.** Select the new Worker, open **Bindings → Add binding → D1 database**, and configure:

   | Variable name | D1 database |
   | --- | --- |
   | `DB` | Shopping database from step 1 |
   | `AUTH_DB` | Separate authorization database from step 2 |

5. **Generate two independent private secrets.** Use a trusted local password manager or run this command twice on a machine with OpenSSL:

   ```sh
   openssl rand -hex 32
   openssl rand -hex 32
   ```

   On Windows, PowerShell can generate the two values without OpenSSL:

   ```powershell
   $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   1..2 | ForEach-Object {
       $bytes = New-Object byte[] 32
       $rng.GetBytes($bytes)
       [BitConverter]::ToString($bytes).Replace("-", "").ToLower()
   }
   $rng.Dispose()
   ```

   Keep both 64-character hexadecimal strings private and distinct.
6. **Configure runtime variables.** In the new Worker's **Settings → Runtime variables and secrets**, add these variables under **Production**:

   | Type | Name | Value |
   | --- | --- | --- |
   | Text | `MCP_BASE_URL` | Exact new Worker's HTTPS origin, without a trailing slash or `/mcp` |
   | Secret | `MCP_LOGIN_SECRET` | First generated value |
   | Secret | `MCP_CLIENT_SECRET` | Second generated value |

7. **Deploy MCP.** Open [Worker-MCP.js](servidor/mcp/Worker-MCP.js), select **Raw**, copy the entire file into the new Worker's **Edit code** editor and select **Deploy**. No Node.js or Wrangler build is needed for this Worker. Open its HTTPS origin; it should display `MaravilhaBasket MCP 0.2 | read-only`. Opening its `/mcp` path without authorization should return HTTP 401 with `{"error":"invalid_token"}`.
8. **Connect ChatGPT.** On the web, open **Plugins → + → Add custom MCP server** (availability depends on your account). Set the name to MaravilhaBasket and configure:

   | Field | Value |
   | --- | --- |
   | Server URL | New MCP Worker HTTPS address ending in `/mcp` |
   | Authentication | OAuth |
   | OAuth Client ID | `maravilhabasket-chatgpt` |
   | OAuth Client Secret | Value of `MCP_CLIENT_SECRET` |

   The allowed callback is exactly `https://chatgpt.com/connector_platform_oauth_redirect`. If ChatGPT shows another callback, stop rather than loosening the allowlist. Select **Connect**, enter `MCP_LOGIN_SECRET` on your own MaravilhaBasket authorization page and approve read access. Do not enter the family or administrator code.
9. **Validate.** Ask ChatGPT for the current shopping list, remaining items and last shopping trip. Use synthetic data before connecting a family's actual database. An empty history is normal until a shopping trip is completed in Android.

> [!IMPORTANT]
> Keep authorization secrets and family server URLs out of Git. The MCP integration has a custom OAuth implementation and has not received an independent security audit. D1 bindings do not themselves enforce read-only access; read tools issue only fixed queries and write tools call the original Worker through a dedicated service binding. Monitor Cloudflare usage against free-plan limits. To revoke access, rotate `MCP_LOGIN_SECRET` or disable only the MCP Worker.

**Updating an existing MCP installation:** deploy the new code, then open the MaravilhaBasket plugin's Settings → Manage application → Update tools (Refresh). Start a new conversation and confirm the tool list. Reconnecting alone may retain old tool metadata.

**Optional write access:** only after validating a synthetic test family, follow [the write setup guide](servidor/mcp/README.md#optional-write-access-disabled-by-default) to enroll a dedicated device, add the internal `MCP_API` service binding, enable the write flag and reauthorize the additional OAuth scope. Do not enable writes on the family installation until approved.

[Detailed MCP setup, tool reference, tests, security and revocation](servidor/mcp/README.md)
