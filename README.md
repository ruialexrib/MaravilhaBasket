<div align="center">

<img src="docs/assets/maravilhabasket.svg" width="96" alt="MaravilhaBasket shopping basket">

# MaravilhaBasket

### A shared family shopping list with optional AI suggestions.

[![Version 2.16](docs/assets/version.svg)](https://github.com/ruialexrib/MaravilhaBasket/releases/tag/v2.16)
![Android 8 or later](https://img.shields.io/badge/Android-8%2B-16835f?logo=android&logoColor=white)

[![Android](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/android.yml/badge.svg)](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/android.yml)
[![Security](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/security.yml/badge.svg)](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/security.yml)
[![Docker](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/docker-security.yml/badge.svg)](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/docker-security.yml)
[![Release](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/release-integrity.yml/badge.svg)](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/release-integrity.yml)

**[Download the latest APK](https://github.com/ruialexrib/MaravilhaBasket/releases/latest)**

Developed by [Rui Ribeiro](https://github.com/ruialexrib)

</div>

Type or dictate items in European Portuguese, share the list with your family and tick things off as you shop. GroqCloud can suggest groceries you often buy and group them by category. Both features are optional.

<img src="docs/assets/maravilhabasket-tour.gif" width="912" alt="Android 2.16 walkthrough from AI suggestions and category changes to checking off purchases, carrying coffee over and reviewing the trip in history.">

*Android 2.16 demo with sample groceries and simulated AI responses.*

## AI suggestions and categories

**Suggestions.** Tap **IA** next to **Voz** and confirm the request. The Worker checks the last ten trips for missing products bought at least twice. It groups common pack sizes and uses the time between purchases to avoid suggesting items too soon. Choose what you need and tap **Guardar**. Only selected items are added.

**Categories.** Automatic classification has a separate switch. Unclassified items appear under **Outros**. Tap the tag beside any item to correct its category for the whole family, including past trips. Manual choices take priority and work without AI.

<details>
<summary>Set up GroqCloud and review what gets shared</summary>

1. In **Administração → Configurar sugestões**, enter a Groq model ID that supports JSON object mode and your API key. Tap **Guardar**. The Worker stores the key encrypted in D1. For GPT-OSS models the Worker uses strict JSON output. If Groq is unavailable, the Worker returns suggestions based on shopping history alone.
2. To enable automatic classification, open **Administração → Gerir categorias → Ativar classificação por IA**. You can also create your own categories here.

| Feature | What the Worker sends to Groq |
| --- | --- |
| Suggestions | Names and purchase counts for up to 30 eligible items per confirmed request. Up to 12 suggestions are shown. Matching results are reused for up to 24 hours. Purchase dates stay on the Worker. |
| Automatic classification | Category labels and up to 20 unclassified item names per minute from the list or history while enabled. |

Groq usage may incur charges. Use **Desativar** in the suggestions settings to remove the key and turn off both features.

</details>

## Shopping and history

Use **Ordenar** to toggle category grouping or sort by date. Hold an item name and drag it within its group to save a custom order for that basket on your phone. Carried items keep their original addition date.

Tap **Concluir compra** to carry missed items over to the next list. Open **Histórico** to review past trips.

You can read the last saved list offline. Changes require a connection. Administrators can export to Excel or back up purchases as JSON.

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

5. **Deploy the API.** Open the private folder printed by the command. In the Worker's **Edit code** screen, replace the sample code with the contents of the generated `Worker.js` and select **Deploy**. Open the Worker's HTTPS URL in a browser and check for `MaravilhaBasket 2.10 | D1 OK`.
6. **Connect the family.** Share the Worker URL and the code in `Family.txt` privately with family members. Keep `Administrator.txt` for the administrator. Never commit any of the three generated files. Follow [Get started](#get-started) on each phone.

[Server setup and security](docs/SETUP.md) · [Backups and recovery](docs/SETUP.md#export-and-recovery) · [Build with Docker](docs/COMPILAR.md)
