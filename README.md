<div align="center">

<img src="docs/assets/maravilhabasket.svg" width="96" alt="MaravilhaBasket shopping basket">

# MaravilhaBasket

### One shopping list for the whole family.

![Version 2.16](https://img.shields.io/badge/version-2.16-111b2e)
![Android 8 or later](https://img.shields.io/badge/Android-8%2B-16835f?logo=android&logoColor=white)

[![Android](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/android.yml/badge.svg)](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/android.yml)
[![Security](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/security.yml/badge.svg)](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/security.yml)
[![Docker](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/docker-security.yml/badge.svg)](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/docker-security.yml)
[![Release](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/release-integrity.yml/badge.svg)](https://github.com/ruialexrib/MaravilhaBasket/actions/workflows/release-integrity.yml)

**[Download the latest APK](https://github.com/ruialexrib/MaravilhaBasket/releases/latest)**

Developed by [Rui Ribeiro](https://github.com/ruialexrib)

<img src="docs/assets/maravilhabasket-tour.gif" width="912" alt="Android demo with sample data. Add eggs, tick off purchases, carry coffee over to the next list and review the trip in shopping history.">

</div>

MaravilhaBasket is a shared shopping list for Android. Add items from home while someone else shops, tick off purchases and carry anything you missed over to the next trip.

- Type or dictate items in European Portuguese.
- Read the last saved list offline. Changes require a connection.
- Open each trip on its own page, export to Excel or back up your data as JSON.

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

5. **Deploy the API.** Open the private folder printed by the command. In the Worker's **Edit code** screen, replace the sample code with the contents of the generated `Worker.js` and select **Deploy**. Open the Worker's HTTPS URL in a browser and check for `MaravilhaBasket 2.9 | D1 OK`.
6. **Connect the family.** Share the Worker URL and the code in `Family.txt` privately with family members. Keep `Administrator.txt` for the administrator. Never commit any of the three generated files. Follow [Get started](#get-started) on each phone.

[Server setup and security](docs/SETUP.md) · [Backups and recovery](docs/SETUP.md#export-and-recovery) · [Build with Docker](docs/COMPILAR.md)

## Optional GroqCloud suggestions

With Worker 2.7, open **Administração → Configurar sugestões** and enter a Groq chat model ID supporting JSON object mode and your API key. Saving checks the format. The first suggestion request with eligible items tests the credentials. Use **Desativar** to remove the settings.

On **Lista atual**, select **IA** next to **Voz** (labelled **Sugestões por IA** in 2.15). Once confirmed, up to 30 product names and purchase counts go to Groq for ranking. Only purchases from at least two of the last ten trips qualify. Items already listed are excluded. Select the items you want and tap **Guardar**. Groq usage may incur charges.

## Shopping categories

Worker 2.8 and the updated app group items by category within each purchase status. Tap the tag beside an item in the current list or a past trip to change its category for the whole family. Matching names share a category across trips, ignoring case, accents and extra whitespace.

Open **Administração → Gerir categorias** to add categories or opt into automatic classification after configuring GroqCloud. This sends category labels and up to 20 unclassified product names per minute from the list or history to Groq. Results appear on refresh. Unclassified items stay in **Outros**. Manual choices always take priority.

## Basket order

Use **Ordenar** on the current list or a past trip to toggle category grouping and sort by addition time. Long-press an item name and drag it onto another row to switch to **Ordem personalizada**. Items move within the same purchase status and, when grouping is enabled, the same category. Preferences are local to each basket on this device.

Worker 2.9 timestamps new items. Carried items retain their original date. Older items without timestamps sort last in both date modes.
