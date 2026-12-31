# Project status

## Android 2.23 (27) | Worker 2.14 | Family notifications

Optional FCM alerts exclude the originating device session. D1 stores tokens, counters and delivery times in mb_push. Messages contain counts and a recipient digest. Synthetic Node tests cover grouping, completion, retries and unsubscribe. Configure both secrets, deploy the Worker and enable its minute trigger before opting in on Android (see README). Production health reported Worker 2.14. Docker tests passed. Firebase accepted HTTP v1 sends using the Worker delivery function locally. An isolated Android 13 test build displayed both notification types after backgrounding. The signed APK matched the pinned certificate and upgraded 2.22.1 in place on Android 13. Launch confirmed. No production basket writes. Production scheduling and physical watch mirroring remain unverified. Rolling back to 2.13 disables dispatch and leaves subscription data in D1.

## Android 2.22.1 (26) | Recipe dictation

The dish field now has a microphone. Local and optional phone recognition share the existing voice preference. Distinct request codes keep a spoken dish out of the list-entry flow. No new permissions, server changes or production writes. Docker tests and signed builds passed. The signed update installed over 2.22 on Android 13 without granting microphone access.

An isolated Android 13 emulator test injected speech results and verified punctuation, cancellation, preserving servings, manual confirmation and ingredient selection. Real microphone input, permission prompts, rotation and vendor recognition services still need device checks.

## Android 2.22 (25) and Worker 2.13 | Recipe assistant

Deploy Worker 2.13 with the existing D1 binding and credentials before Android 2.22. No schema migration. The existing GroqCloud configuration enables the recipes option via the list response header. Older servers retain the habitual suggestions flow. Roll back to 2.12 to hide recipes without removing saved ingredients.

Only the dish and serving count go to GroqCloud for the preview. Ingredient names, amounts and units are validated. The Worker records a family rate-limit timestamp in mb_config and rechecks the basket before adding selected ingredients. Preview results are excluded from the Android basket cache. Matching uses normalized names and explicit package sizes, so synonyms and brand variants may need manual review.

Docker tests with simulated GroqCloud replies cover permissions, configuration, request contents, malformed responses, throttling, duplicate checks and idempotent writes. After a timing failure in the initial emulator test, confirmation now waits for an active refresh. The API 33 fixture verified changing servings, skipping an existing item and adding only 250 g of flour during a forced refresh. A live GroqCloud GPT-OSS 20B request through the local Worker returned eight validated ingredients for four servings. The isolated database stayed empty until confirmation and a repeated submission kept exactly two selected items. Docker builds passed and the signed APK installed over 2.21 on Android 13. No production changes. Deployed D1 and physical device checks remain pending.

## Android 2.21 (24) | Barcode entry

Scan EAN-8, EAN-13, UPC-A or UPC-E in the current basket. ZXing Core 3.5.4 reads frames locally. Only the validated number is sent to Open Food Facts. The user reviews the name, brand and package size in the existing form before adding an item. Failures offer manual entry, voice or cancellation. No stored barcode catalogue, Worker deployment or D1 changes. Keep Worker 2.12 for detailed items.

Docker debug and signed release builds, repository policy tests and generated barcode tests in both orientations passed. A public lookup returned the requested fields. A separate API 33 fixture without Internet permission opened the emulated camera, substituted a generated barcode and mock response, and checked confirmation, draft preservation and fallback display. The signed APK installed over the verified 2.20 release with camera access initially denied. Physical camera focus, real package coverage and voice fallback on a phone remain unverified.

## Android 2.20 (23) and Worker 2.12 | Item details and supermarket mode

The plus button and pencil open the item form. Keyboard submission still adds a plain name. Quantities support three decimal places, eight units and shared notes up to 240 characters. Names already containing quantities remain intact. JSON export, import, recovery, history, carry-over, copying missing items and both Excel sheets preserve details. AI ranking and categorisation continue to use names, excluding the new note field.

Desfazer cancels the group of pending removals within six seconds of the latest confirmation. Pausing the activity submits pending removals early. Remote changes to the name, details or purchase state invalidate a stale removal. Supermarket mode increases text and touch targets, suppresses dates and secondary actions and keeps the visible shopping screen awake. Exit with the button or Back.

Before rollout, make a private backup, then deploy Worker 2.12 with the existing D1 binding and credentials. It adds a nullable items.details TEXT column on initialization. A populated value is a JSON string containing quantity, unit and note in that order. Verify a list request before installing Android 2.20. Older apps can still read names and mark items but cannot display details. For rollback, revert Android first and retain Worker 2.12. If reverting the Worker too, leave the column intact and avoid finishing or exporting baskets with older code until details support is restored.

Local SQLite tests cover migration, permissions, invalid values, stale edits, removals, history and JSON round trips. Java tests cover decimal steps, deferred removals and queued edits. Docker debug build and tests passed. After an Android System UI timeout, an isolated API 33 fixture without Internet permission verified mode entry and exit, keep-screen-on, undo and saving quantity, unit and note with a synthetic backend. The locally signed APK installed over the verified 2.19.1 release on an API 33 emulator without uninstalling. No production Worker deployment or data changes. Live D1 sync, Excel rendering and visual layout on a physical phone remain unverified.

## Android 2.19.1 (22) | Category icon

Removed the tinted background and top margin from the category button in current and historical baskets. It matches the transparent 48 dp edit and removal controls. Docker tests and debug and signed builds passed, including upgrade detection from 2.19. No API or database changes. Visual review on a physical phone remains pending.

## Android 2.19 (21) | Remove item icon

The current basket uses a red bin icon with the same 48 dp touch target as the pencil. The item-specific accessibility label and removal confirmation remain. Docker debug and release builds and isolated tests passed. The signed APK includes the drawable and no family endpoint was detected. No Worker or database changes. Visual and interaction checks on a physical phone remain pending.

## Android 2.18 (20) | Basket editing, preferences and refresh

Deploy Worker 2.11 before distributing the Android changes. No D1 migration is required. Active devices can rename a current item by ID and previous name. Conflicting edits return 409. The original timestamp and checked state survive edits. Older Workers still support the existing operations, but cannot save edits.

Android 2.18 adds a pencil, per-basket date visibility under Preferências and a pull indicator for the current list and history. Docker debug build and isolated tests passed, including queued edits, duplicate names, stale requests and pull gestures. Repository checks passed. Docker release tests passed. The locally signed APK installed over the verified 2.17 release on an API 33 emulator without uninstalling. No family endpoint was found in the APK. Layout and live sync remain unverified. No production Worker or database changes.

## Architecture overview and local build

Added a README diagram covering Android sync, the family Worker, D1 and optional GroqCloud and MCP connections. Docker tests passed and the Android 2.17 (19) debug APK passed SHA-256 verification. The signed release APK matched the 2.16 certificate and installed over 2.16 on an API 33 emulator. No Worker or production data changes.

## Android 2.17 (19) | Repository rename

Prepared the move to `ruialexrib/maravilha-basket`. The updater checks release metadata and retrieves APK assets at the new GitHub API address. About opens the renamed repository. README links, badge and Git setup instructions use the new slug. The Android package, app name, APK filename convention, signature checks, Worker and D1 remain unchanged.

Publish and install this signed transition release before the owner renames the existing repository. The 2.16 updater rejects metadata redirects; any device that misses the transition may require a manually installed signed APK. The new update endpoint and About link will be available after the rename. See docs/GITHUB.md for rollout and validation.

Java 21 and Node 24 native tests passed (address, update policy, basket ordering, Worker and MCP). Repository policy checks on the text snapshot, Python policy tests, and diff whitespace checks passed. Docker is unavailable in this environment; the Android debug build, release signing, device upgrade and post-rename live endpoint checks remain pending. No production changes or repository rename performed.

## Experimental MCP 0.2

Added seven read tools in total (new product history search, frequencies, shopping statistics, categories) and four optional write tools (add, remove, check, finish). Writes are off by default, require distinct OAuth write scope, explicit confirmation, a dedicated enrolled device, and a service binding to the original Worker. Existing read tokens remain valid; no scope escalation on refresh. Finish validates the complete bounded list snapshot, requires purchased items and explicit pending carry IDs; original API retains conflict/backup behavior. No Android changes, original Worker modifications or shopping schema migrations.

Node 24 synthetic tests passed for all tools, actual original Worker service integration, authorization, read-only isolation, confirmations, retry, stale snapshots, carry-over and write disabling. The owner reported successful device enrollment (HTTP 200) and write-enabled Worker status on 2026-12-28. ChatGPT discovered all eleven tools after refreshing plugin metadata; permission inspection confirmed only shopping:read was granted. No live shopping writes were attempted. Actual write consent, remote service-binding calls, Cloudflare CPU limits, live populated history and independent security review remain pending. No production deployment by this repository change. Documented dashboard-only enrollment, forgotten family-code renewal, private credential handling and explicit metadata refresh. See servidor/mcp/README.md.

## Experimental MCP 0.1 (separate Worker)

The owner deployed the standalone read-only MCP Worker and connected ChatGPT through OAuth on 2026-12-28. Live calls successfully returned the current shopping list, pending products, and an empty history; populated history is covered by synthetic tests only. Browser compatibility fixes preserve the exact HTTPS Origin, allow omitted cookies while retaining single-use transactions and secret checks, and permit the fixed ChatGPT callback in the form CSP.

Node 24 synthetic tests cover OAuth discovery, PKCE, client authentication, replay, refresh rotation, expiry, browser response headers, read-only tools and bounded arguments. The repository test script now runs the MCP suite. Existing Android, original Worker and shopping tables are unchanged. No private endpoints, codes or shopping contents are recorded. No production deployment by this repository change. Independent OAuth security review, free-plan CPU usage, rate limiting, live populated history and refresh-token renewal remain pending. See servidor/mcp/README.md for staged setup and revocation.

## Worker 2.10

Android 2.16 keeps the same API. GPT-OSS 20B and 120B use low reasoning effort, temperature 0.1 and strict JSON schemas. Other models retain JSON object mode. Category labels are validated against the family list. Requests time out after eight seconds. Suggestions fall back to local ranking during errors or cooldown. The one-day cache in mb_config stores a fingerprint and indices. Eligibility is recalculated on each request, including when saving selections.

Within ten trips, count each product once per trip. Ignore purchase gaps under a day when estimating frequency. With one usable gap, wait half that interval. With more, wait 80% of the median. Rank by purchase count weighted by how overdue the item is, capped at twice its count. No usable gap means frequency only.

Back up D1 and keep the private 2.9 Worker. Replace the code preserving DB and both verifiers. No schema change or credential rotation. First initialization adds missing base categories for unambiguous pack variants without replacing existing mappings. Exact assignments take precedence. Rolling back to 2.9 leaves those mappings and ignores the new cache. No deployment performed.

In-memory SQLite and synthetic GroqCloud checks used openai/gpt-oss-20b. Final classification matched 39 of 40 expected labels in two development batches, including examples used to tune the prompt. Papo-seco missed the expected bakery category. Both suggestion runs excluded a recently purchased recurring item and reused cached results. Live D1 and device integration remain unverified.

## Single Android 2.16 walkthrough

Combined the two 2.16 emulator sequences into one eight-step README tour with simulated AI responses. Verified all 94 frames, continuous numbering and looping. The local version badge links to the release. Documentation only.

## README AI walkthroughs

Updated the English README and captured two looping Android 2.16 demos on an isolated emulator with synthetic groceries, simulated Groq responses and no network permission. Verified local links and decoded all GIF frames. Documentation only. No app, Worker or database changes.

## Android 2.16 (18) | Basket order and queued removals

The compact IA button sits between Voz and the add button. Its margin disappears when AI is unavailable. Narrow screens use a shorter item hint.

The current list and each historical basket have local grouping, date direction and custom order preferences. Dragging reorders rows locally and suppresses refresh redraws. Checks and confirmed removals share a serial in-memory queue. An outdated removal is rejected by the server. Network failures require checking the refreshed list and pending edits do not survive process termination.

Back up D1 and keep the existing Worker before upgrading to 2.9 with the same binding and verifiers. Deploy the Worker before Android. First list access adds nullable items.addedAt in milliseconds. There is no backfill. Checks and carry-over preserve dates. JSON and Excel include addition times. Roll back Android first. For a Worker rollback keep the column and use explicit item columns for recovery because the original 2.8 positional INSERT expects three columns.

Signed 2.16 installed over 2.15 on an API 33 emulator with the same signing certificate. Docker debug and SQLite tests passed, including upgrade from a populated older table, date retention, import validation, ordering and queue tests. A network-disabled API 33 emulator fixture with simulated delays exercised drag in both directions, refresh, checks and removal of a just-checked item. Live D1, real multi-device latency, historical drag and spreadsheet rendering remain unverified.

## Android 2.15 (17)

The launch screen reads the installed version, displays indeterminate progress during secure settings loading and starts the update check before opening the list. Slow network checks continue in the background. Update prompts wait for the main screen.

### Shopping categories

Back up D1 and retain the current Worker before deploying 2.8 with the existing DB binding and both verifiers. Deploy the app second. Existing clients ignore the category field. Roll back to 2.7 to hide grouping. New mb_categories and mb_products tables store custom labels and shared product mappings separately from purchases. Existing JSON and Excel exports do not include category settings or mappings. The administrator can enable background classification separately from suggestions. Without it, manual assignment still works.

Docker debug build, isolated SQLite tests with mocked Groq and disposable private Worker generation passed. Coverage includes access control, fallback, duplicate labels, historical edits and delayed AI responses after a manual choice. The signed 2.15 APK updated 2.14 on an API 33 emulator and reached connection setup. Category UI, live Groq classification and deployed D1 remain unverified. Check long labels, small screens and multi-device refresh before release.

## Android 2.14 (16)

Checkboxes, strike-through and the remaining count now update immediately. Serial writes coalesce pending changes per item and defer regrouping until the queue drains. Failed writes discard unconfirmed pending edits and trigger a refresh. The queue is in memory only. Docker debug tests passed and a temporary Java harness with simulated controls verified rapid taps, repeated toggles and a pending refresh. Real network and activity recreation checks remain pending.

Added microphone and sparkle icons and pull-to-refresh on the current list and history. Drag from the top of the items area until the release prompt appears. Docker debug build passed. Device testing of gesture cancellation, scrolling and text scaling remains pending. No API or storage changes.

## Optional GroqCloud suggestions

Android 2.13 (15). A live Groq test with synthetic products passed using openai/gpt-oss-20b. Back up D1 and retain the existing Worker before upgrading to 2.7. Preserve DB, INITIAL_HASH and ADMIN_HASH. Deploy the Worker first, then the Android build. Old clients ignore the list header. Rolling back the Worker hides suggestions after refresh. No schema migration. The existing mb_config table stores the model, encrypted credential and family request cooldown (15 seconds). Encryption depends on the private administrator verifier. Re-enter the Groq key if that verifier changes. Exports omit settings.

Docker tests passed with SQLite and a mocked provider, including access control, recurrence, duplicates, partial selection, stale picks, provider errors and disabling. Debug APK compiled. No deployed D1 or device UI tests. Check small screens, keyboard, rotation, cancellation, offline behaviour and two-device synchronisation before release. No production changes.


## README demo

Captured the 2.12 shopping flow on a Pixel 5 emulator using an isolated demo build with synthetic data and no network permission. The looping GIF shows item entry, purchases, carry-over and history in Portuguese with English captions. Verified GIF decoding, duration and looping. Documentation only. No release, Worker or database changes.

## README setup guide

Added a first-time Cloudflare D1 and Worker walkthrough with private code generation, connection checks and a separate upgrade path. Verified local links, filenames and health response against source. Worker SQLite tests and repository checks passed. No live setup, deployment, database changes or version bump.

## Android 2.12 (14)

Moved database connection settings under Administration. First launch keeps the setup shortcut. Connection recovery remains available from the administrator sign-in and error screens. Docker debug and release builds, the 2.11 to 2.12 update policy test and Python checks passed. The release certificate matches 2.11. Verify the update prompt, in-place installation and back navigation on a phone. No Worker or data changes required.

## Android 2.11 (13) and Worker 2.6 source

Both APK variants omit server configuration. Configure the family connection on the phone. The release app checks public GitHub Releases on launch and verifies the download and signer before asking Android to install it. The initial upgrade from 2.10 is manual. The 2.10 APK asset was backed up privately and removed from GitHub.

History details now use a dedicated screen. Confirmed deletion for active devices requires the new Worker. See docs/SETUP.md for rollout and rollback. Production Worker and D1 remain unchanged. Docker test and debug passed with synthetic update and history cases. The Python policy tests cover endpoint privacy and the private installer receiver. Device installation, permission prompts, rotation, offline use and deletion against a test D1 remain to be verified.

## Security automation

GitHub Actions uses read-only repository permissions and pinned actions. Dependabot checks Docker and Actions weekly. Security scans Git history with Gitleaks, checks tracked paths and synthetic test hosts, runs actionlint and applies local Semgrep rules to Java and JavaScript. Docker security publishes a seven-day CycloneDX inventory of the build image, reports HIGH and CRITICAL findings and fails on fixable CRITICAL findings. Review pinned scanner images manually.

Release integrity checks the published APK against its GitHub digest, SHA-256 in release notes, version tag, Android policy and the public v2.10 signer fingerprint. Manual and weekly runs check the latest release. Publish one APK per release and include its SHA-256 as a separate word in the notes. Signing remains local.

Local Docker debug build and synthetic policy tests passed. No Worker or D1 changes. These checks detect issues after push. They cannot prevent a secret from reaching GitHub or verify the deployed Worker.

## Android 2.10 (12)

Updated the manifest, About dialog and README for the private Android release. The local Docker release build passed the 17 address checks, SQLite Worker tests, APK signature verification and checksum verification. The signing certificate matches the supplied keystore. No earlier release APK was available for comparison. Verify an in-place update on a device. No Worker deployment, database changes or credential rotation. Server-side features depend on the deployed Worker version.

## Language and GitHub presentation

Project documentation, four Codex skills and their metadata, CI, scripts, diagnostics and new Excel exports use English. Keep Android UI text and speech recognition in European Portuguese. Preserve paths, skill IDs, API names and JSON fields for compatibility. The private setup script now writes Family.txt and Administrator.txt alongside Worker.js. Existing files are unchanged.

README.md now focuses on installation and everyday use. Server setup, export formats, security and development instructions moved to docs/SETUP.md. Local links checked. No application or production changes. The SVG in docs/assets/ is based on android/res/drawable/icon.xml. Check rendering on GitHub after publication.

Local validation passed for Compose configuration (debug and release with dummy paths), Docker test and debug builds, 17 address checks, SQLite Worker tests and private generator filenames in an isolated container. The debug APK signature and checksum passed. No device or Excel viewer test yet. No production changes. The initial Git import uses main for the original private repository. The build directory and signing materials are excluded.

## Security work on version 2.9

The Worker splits large backups across rows, grants existing devices a transition period for 90-day sessions and counts concurrent failed attempts atomically. Android requires identity confirmation before reusing a saved administrator code. An already open panel remains accessible. See docs/SETUP.md for Worker-first rollout and rollback limits.

SQLite tests cover concurrent requests, expiry and recovery above 2 MB. The debug build reports obsolete Java options and deprecated API use. Test confirmation, cancellation and devices without a secure lock on Android. Validate the upgrade against a test D1 database.

## Imported baseline

The original public release is 2.9, code 11, minimum API 26 and target 35. The initial infrastructure work added Docker, GitHub Actions and Codex guides. Verify the manifest, recent history and deployment independently.

- Native Java without Gradle. Main handles screens and synchronisation, ServerAddress normalises endpoints, Workbook writes XLSX and server addresses are configured only on the device.
- Preserve the Denarius-inspired navy header, green accents, light cards and two-second opening credits for Rui Ribeiro. Sobre shows version, author and GitHub only.
- Checking and removing an item are separate operations. Removal requires confirmation and removeItem support introduced in Worker 2.5. Open Detalhes to see historical items and return missing items to the list.
- Voice preferences persist. Users can save or forget the administrator code. Switching servers requires signing in again. Offline access is read-only with no queued edits.
- The Worker checks D1 at the root and accepts JSON via POST /lista. DB is the only storage binding. The generic version uses INITIAL_HASH and ADMIN_HASH. Keep private deployments outside this project.
- Show 50 trips, export all trips and import by ID. Keep real data, sessions and codes out of tests.

## Handover

Record the affected version, changed files, checks, server impact and next action. Keep credentials, private URLs and family data out of this document. Test installation, voice input and file handling on a physical device. Wait for the owner's next request when no task remains.
