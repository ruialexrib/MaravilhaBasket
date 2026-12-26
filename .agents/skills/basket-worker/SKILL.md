---
name: basket-worker
description: Work on the Cloudflare Worker, D1 SQL, sessions, access codes, synchronisation and API contracts.
---

Read servidor/worker/index.js, servidor/test.mjs, servidor/preparar.mjs and the matching calls in android/Main.java. Distinguish the root health check from POST /lista.

1. Identify authorised roles and validate input before writes. Never return or log secrets. Use parameterised SQL and atomic batches for related changes.
2. Preserve the DB binding, existing tables and session compatibility. Evaluate additive migrations on populated databases. Never clear real tables during tests.
3. Add positive and negative local tests using synthetic data. Cover conflicts, repeated operations and unauthorised access as appropriate. Run the test service.
4. When changing the fetch signature, INITIAL_HASH or ADMIN_HASH, also test the private Worker generator in a temporary home outside the repository. Never expose generated codes.
5. Distinguish the generic template from customised deployments. Preserve existing secrets during updates. Never run the new credential generator as an upgrade.
6. If deployment is needed, describe a compatible rollout, backup and rollback. SQLite tests alone cannot verify deployed D1 behaviour.
