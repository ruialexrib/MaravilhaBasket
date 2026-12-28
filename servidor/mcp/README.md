# MaravilhaBasket MCP 0.2 (experimental)

Independent, private Worker (read-only by default) for one family and one manually registered OAuth client. Android, the existing Worker and shopping tables are unchanged. No npm dependencies or build step: copy all of **Worker-MCP.js** into the Cloudflare dashboard editor.

## Test before using real data

Create a separate test Worker and a test D1 database with synthetic data using the existing shopping schema. Keep the existing app and its Worker intact. Create another empty D1 database dedicated to MCP authorization; **never bind the shopping database as AUTH_DB**. MCP read queries never issue shopping SQL writes; opt-in writes are sent to the original Worker through an internal service binding. A Cloudflare D1 binding itself does not enforce read-only access. Review the code and verify the live environment before connecting your family data.

## Cloudflare dashboard

For a new shopping database, follow the [main family server setup](../../README.md#set-up-a-new-family-server-on-cloudflare) first and sign in on Android once to initialize the shopping tables. Use an isolated test family with synthetic products before production. An existing family can reuse its current shopping database. Follow the [full new-installation instructions in the main README](../../README.md#set-up-mcp-for-a-new-family-database-on-cloudflare).

1. Workers & Pages → Create application → Hello World → name the new Worker `maravilhabasket-mcp`.
2. D1 → create a new empty database, e.g. `maravilhabasket-mcp-auth`.
3. New Worker → Bindings → Add binding → D1 database. Add `DB` (test shopping database at first) and `AUTH_DB` (new empty authorization database).
4. Settings → Variables and Secrets: add the text variable `MCP_BASE_URL` equal to the exact HTTPS Worker **origin**, no final slash or path. Add secrets `MCP_LOGIN_SECRET` and `MCP_CLIENT_SECRET`. Generate two **different** random 64-character hexadecimal strings using a password manager or `openssl rand -hex 32` twice on a trusted local machine. Never send or commit them. The login secret is entered only on your own Worker authorization page; the OAuth client secret is entered in ChatGPT's configuration.
5. Paste the entire Worker-MCP.js in Edit code and deploy. Open the Worker origin to see `MaravilhaBasket MCP 0.2 | read-only`. Open `/.well-known/oauth-authorization-server` and `/.well-known/oauth-protected-resource/mcp` to check the discovery documents. An unauthenticated request to /mcp must return 401.
6. In ChatGPT on the web, add a custom MCP server with URL `https://<worker-origin-host>/mcp`, OAuth authentication, client ID `maravilhabasket-chatgpt` and client secret equal to MCP_CLIENT_SECRET. The exact allowed redirect is `https://chatgpt.com/connector_platform_oauth_redirect`. Verify ChatGPT displays this exact callback. If it differs, stop and review the integration; do not allow arbitrary callbacks. The Worker advertises RFC 9207 issuer identification and sends iss on redirects.
7. Authorize on the Worker page using MCP_LOGIN_SECRET. Test asking for the current list, pending products and recent history with synthetic data. Confirm write requests cannot be performed unless explicitly enabled as described below. Only after successful live validation, and with the owner's explicit approval, bind the production shopping DB instead of the test DB. Revoke test tokens by rotating the login secret before authorizing production use.

## Tools

| Tool | Purpose |
| --- | --- |
| `get_shopping_list` | Current list, item IDs, and a snapshot when all items are returned |
| `get_pending_items` | Items still to buy |
| `get_shopping_history` | Recent completed trips |
| `search_product_history` | Purchased products matching a literal substring in recent trips |
| `get_frequent_products` | Product names ranked by number of distinct trips |
| `get_shopping_stats` | Trip and item counts for the current and recent lists |
| `get_categories` | Default and custom family categories |
| `add_item` | Add one product |
| `remove_item` | Remove one exact current product |
| `check_item` | Mark or unmark a product as purchased |
| `finish_shopping` | Complete the confirmed current list, explicitly choosing pending items to carry |

Search, frequency and statistics cover the latest 50 trips by default (maximum 100). Pagination is bounded. Search is literal substring matching with SQLite lowercase comparison; accent variants are not normalized. Frequencies group names by lowercase exact spelling; counts are item occurrences, not units or prices.

## Optional write access (disabled by default)

Do not configure the following on the family server until the owner has explicitly approved writes and you have tested them on a separate test family. Read access requires no changes to the existing settings. All four write tools use the original Worker API, not direct shopping SQL mutations.

1. On the **MCP** Worker, open **Bindings → Add binding → Service binding**. Set the name to `MCP_API` and select the **original Worker for the same family** (not the MCP Worker). Keep the MCP `DB` binding pointed at this family's shopping DB.
2. Generate a new 64-character lowercase hexadecimal device secret (distinct from the login/client secrets) using the existing secret generation instructions. Enroll a dedicated device with the original Worker's `POST /lista` endpoint before configuring the secret. The following Windows PowerShell example prompts for the original API HTTPS origin, the **family code**, and the generated device secret without printing the codes. Use only a trusted local machine, never the ChatGPT conversation or repository. This creates a device record; it does not change shopping items.

   ```powershell
   $api = (Read-Host "Original Worker HTTPS origin").TrimEnd("/")
   $family = [System.Net.NetworkCredential]::new("", (Read-Host "Family code" -AsSecureString)).Password
   $device = [System.Net.NetworkCredential]::new("", (Read-Host "New lowercase hexadecimal MCP device secret" -AsSecureString)).Password
   $body = @{ op="enroll"; id=[guid]::NewGuid().ToString(); name="MaravilhaBasket MCP"; secret=$device } | ConvertTo-Json
   Invoke-RestMethod -Method Post -Uri "$api/lista" -Headers @{"X-Cesto"=$family} -ContentType "application/json" -Body $body | Out-Null
   Remove-Variable family,device,body
   ```

   **Dashboard-only alternative:** Open the original family's Worker (not MCP) in **Edit code → HTTP** and send a single `POST` to its `/lista` path. Set `Content-Type: application/json` and `X-Cesto` to the current family code. Use a new UUID and a privately generated 64-character lowercase hex secret in the JSON body:

   ```json
   {
     "op": "enroll",
     "id": "<new UUID>",
     "name": "MaravilhaBasket MCP",
     "secret": "<private 64-character hexadecimal device secret>"
   }
   ```

   HTTP 200 with an empty JSON array indicates enrollment succeeded. Do not edit/deploy the original Worker's code. Ensure the request targets the intended family environment, clear the private request fields afterward, and never publish or share credentials. If the family code is lost, check the private `Family.txt` or use **Administração → Renovar código da família** in Android (changes the family code for future sign-ins but preserves existing enrolled sessions). Do not select **Revogar todas as sessões**. Revoke any device credential exposed in a chat or example and enroll a new private one before production.

3. In **Settings → Runtime variables and secrets**, add secret `MCP_DEVICE_SECRET` with that exact enrolled device secret and text variable `MCP_ENABLE_WRITE` with value `true`. Save and deploy the MCP Worker. Its root now shows `MaravilhaBasket MCP 0.2 | read and optional write`.
4. In ChatGPT Plugins, select MaravilhaBasket → Settings → Manage application → Update tools (Refresh). Start a new conversation with the plugin and verify all eleven tools are discovered. Reconnection alone does not necessarily refresh metadata. Authorize the new `shopping:read shopping:write` scope only if you intend to allow changes. The consent page explicitly describes write access when the write scope is requested. If it only offers read access, complete the connection and request an explicitly confirmed write on the test family to trigger the additional scope challenge. Verify that both scopes were granted before actual use. Old read-only tokens cannot execute writes, including via refresh-token scope escalation.
5. On the test family, try adding, checking, removing and finishing a list. Confirm every intended action, and review the exact items affected. Verify the app sees the same state and that an outdated finish snapshot is rejected. Test with and without carrying pending items before connecting actual family data.

Each write requires `confirm: true`, explicit user confirmation in the conversation, and a write-authorized token. Destructive tool annotations request host confirmation; they are not proof of human consent. `add_item` additionally requires a unique request UUID, reused only for an identical retry while the item exists. `remove_item` checks the ID, exact current name and status. `check_item` sets an explicit purchased status. `finish_shopping` requires a snapshot from the complete current list (maximum 100 items), at least one purchased item, and an explicit array of all pending item IDs to carry forward. Any unlisted pending item is discarded on finish. Larger lists and zero-purchase finishes must be handled in Android. The original API handles snapshots, conflicts and backups. If a request fails ambiguously, refresh the list before retrying.

To disable writes immediately, set `MCP_ENABLE_WRITE` to `false` and deploy. Rotate the MCP login secret and revoke the dedicated device through the original app's device administration if write access is no longer needed. Re-enroll and reconnect explicitly before enabling again. Do not share the device credential or bind an administrative credential.

## Security and limitations

- All MCP calls require a scoped opaque credential. OAuth authorization code + S256 PKCE, a single static confidential client, exact callback, single-use codes, one-hour access tokens, rotating 30-day refresh tokens, separate authorization tables and distinct read/write scope checks. Rotating either secret invalidates prior credentials (rotate the login secret to revoke all existing sessions without changing the configured OAuth client).
- Login uses a high-entropy private secret, not the existing family or administrator code; no third-party identity provider. This is a small custom OAuth implementation, not independently security audited; OpenAI recommends established identity providers for production.
- Public authorization requests can consume free-plan request/storage quotas; monitor Cloudflare analytics and consider rate limiting before production. Free-plan 10 ms CPU and real D1 consistency/SQL behavior must be measured with the remote test Worker. Authorization records expire and are cleaned during authorization or token exchange.
- Protocol: stateless JSON responses for legacy Streamable HTTP versions 2025-03-26, 2025-06-18 and 2025-11-25. No SSE, sessions, batch requests, CIMD/DCR, or 2026-07-28 handshake-free protocol. Live ChatGPT static-client OAuth and all three read-only tools were verified on the owner's deployment on 2026-12-28 (the live history was empty). Other account configurations and protocol versions remain unverified.
- Page sizes are bounded. History includes up to 100 items per trip and indicates truncation. MCP does not expose admin actions, exports or arbitrary SQL. Read tools do not call Groq; writes follow the original Worker configuration and may trigger its existing optional classification. The user must verify names returned and treat them as data.
- To disable access, disable the new Worker or rotate MCP_LOGIN_SECRET. No changes are needed to the Android app, original Worker, or shopping tables.

## Tests

Run `node servidor/mcp/test.mjs` with Node.js 24, or run the standard repository test command `docker compose run --rm --build test` (which includes the MCP tests). Uses separate in-memory SQLite databases with synthetic records. Tests OAuth discovery, origin/callback checks, PKCE, client authentication, code replay, token rotation and expiration, seven read-only tools, pagination, invalid arguments, read-only isolation, scoped writes through the actual original Worker, confirmation, duplicate add retry, stale snapshots, carry-over, and disabling writes. The 0.1 live connection check succeeded. On 2026-12-28 the owner reported successful 0.2 device enrollment (HTTP 200) and write-enabled Worker status; ChatGPT then discovered all eleven tools after refreshing metadata. The connected OAuth grant still contained only shopping:read. Actual write consent and execution, remote service-binding calls, free-plan CPU usage, independent OAuth review and live refresh-token renewal remain to be verified. No shopping writes were performed during this validation.

References:
- https://developers.openai.com/plugins/build/auth
- https://developers.openai.com/api/docs/guides/custom-mcp-server
- https://developers.cloudflare.com/d1/best-practices/remote-development/
