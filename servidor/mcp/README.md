# MaravilhaBasket MCP 0.1 (experimental)

Independent, private, read-only Worker for one family and one manually registered OAuth client. Android, the existing Worker and shopping tables are unchanged. No npm dependencies or build step: copy all of **Worker-MCP.js** into the Cloudflare dashboard editor.

## Test before using real data

Create a separate test Worker and a test D1 database with synthetic data using the existing shopping schema. Keep the existing app and its Worker intact. Create another empty D1 database dedicated to MCP authorization; **never bind the shopping database as AUTH_DB**. No shopping SQL writes are exposed, but a Cloudflare D1 binding itself does not enforce read-only access. Review the code and verify the live environment before connecting your family data.

## Cloudflare dashboard

For a new shopping database, follow the [main family server setup](../../README.md#set-up-a-new-family-server-on-cloudflare) first and sign in on Android once to initialize the shopping tables. Use an isolated test family with synthetic products before production. An existing family can reuse its current shopping database. Follow the [full new-installation instructions in the main README](../../README.md#set-up-mcp-for-a-new-family-database-on-cloudflare).

1. Workers & Pages → Create application → Hello World → name the new Worker `maravilhabasket-mcp`.
2. D1 → create a new empty database, e.g. `maravilhabasket-mcp-auth`.
3. New Worker → Bindings → Add binding → D1 database. Add `DB` (test shopping database at first) and `AUTH_DB` (new empty authorization database).
4. Settings → Variables and Secrets: add the text variable `MCP_BASE_URL` equal to the exact HTTPS Worker **origin**, no final slash or path. Add secrets `MCP_LOGIN_SECRET` and `MCP_CLIENT_SECRET`. Generate two **different** random 64-character hexadecimal strings using a password manager or `openssl rand -hex 32` twice on a trusted local machine. Never send or commit them. The login secret is entered only on your own Worker authorization page; the OAuth client secret is entered in ChatGPT's configuration.
5. Paste the entire Worker-MCP.js in Edit code and deploy. Open the Worker origin to see the read-only status. Open `/.well-known/oauth-authorization-server` and `/.well-known/oauth-protected-resource/mcp` to check the discovery documents. An unauthenticated request to /mcp must return 401.
6. In ChatGPT on the web, add a custom MCP server with URL `https://<worker-origin-host>/mcp`, OAuth authentication, client ID `maravilhabasket-chatgpt` and client secret equal to MCP_CLIENT_SECRET. The exact allowed redirect is `https://chatgpt.com/connector_platform_oauth_redirect`. Verify ChatGPT displays this exact callback. If it differs, stop and review the integration; do not allow arbitrary callbacks. The Worker advertises RFC 9207 issuer identification and sends iss on redirects.
7. Authorize on the Worker page using MCP_LOGIN_SECRET. Test asking for the current list, pending products and recent history with synthetic data. Confirm write requests cannot be performed. Only after successful live validation, and with the owner's explicit approval, bind the production shopping DB instead of the test DB. Revoke test tokens by rotating the login secret before authorizing production use.

## Security and limitations

- All MCP calls require a scoped opaque credential. OAuth authorization code + S256 PKCE, a single static confidential client, exact callback, single-use codes, one-hour access tokens, rotating 30-day refresh tokens, and separate authorization tables. Rotating either secret invalidates prior credentials (rotate the login secret to revoke all existing sessions without changing the configured OAuth client).
- Login uses a high-entropy private secret, not the existing family or administrator code; no third-party identity provider. This is a small custom OAuth implementation, not independently security audited; OpenAI recommends established identity providers for production.
- Public authorization requests can consume free-plan request/storage quotas; monitor Cloudflare analytics and consider rate limiting before production. Free-plan 10 ms CPU and real D1 consistency/SQL behavior must be measured with the remote test Worker. Authorization records expire and are cleaned during authorization or token exchange.
- Protocol: stateless JSON responses for legacy Streamable HTTP versions 2025-03-26, 2025-06-18 and 2025-11-25. No SSE, sessions, batch requests, CIMD/DCR, or 2026-07-28 handshake-free protocol. Live ChatGPT static-client OAuth and all three read-only tools were verified on the owner's deployment on 2026-12-28 (the live history was empty). Other account configurations and protocol versions remain unverified.
- Tools: current list, pending items, recent shopping history. Page sizes are bounded. History includes up to 100 items per trip and indicates truncation. No Groq requests, admin actions, exports, or shopping writes. The user must verify names returned and treat them as data.
- To disable access, disable the new Worker or rotate MCP_LOGIN_SECRET. No changes are needed to the Android app, original Worker, or shopping tables.

## Tests

Run `node servidor/mcp/test.mjs` with Node.js 24, or run the standard repository test command `docker compose run --rm --build test` (which includes the MCP tests). Uses separate in-memory SQLite databases with synthetic records. Tests OAuth discovery, origin/callback checks, PKCE, client authentication, code replay, token rotation and expiration, three read-only tools, pagination, invalid arguments and no shopping DB writes. This local suite is distinct from the successful live connection check; populated live history and refresh-token renewal still require verification.

References:
- https://developers.openai.com/plugins/build/auth
- https://developers.openai.com/api/docs/guides/custom-mcp-server
- https://developers.cloudflare.com/d1/best-practices/remote-development/
