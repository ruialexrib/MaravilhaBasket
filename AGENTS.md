# MaravilhaBasket | Working guide

Native Android family shopping app by Rui Ribeiro (@ruialexrib). Keep the Android interface in European Portuguese (pt-PT). Write project documentation, skills, technical messages and exports in English. Preserve the name and credits. Avoid em dashes.

## Resuming work

1. Read `docs/ESTADO.md` and relevant README sections. Check `git status --short --branch`, the latest commit and affected files. Respect local changes.
2. Confirm the manifest version. Git, the deployed Worker and the installed app can differ. Never assume the current branch has been deployed.
3. Follow the relevant instructions in `.agents/skills/`. Open the corresponding SKILL.md if automatic discovery is unavailable.
4. Make the smallest coherent change. For API changes, verify both sides and document the rollout order.
5. Run relevant tests. Record significant changes, validation, limitations and pending work in `docs/ESTADO.md`. Keep the version unchanged for documentation-only edits.

| Task | Skill | Entry point |
| --- | --- | --- |
| UI, sessions, voice and history | $basket-android | android/Main.java |
| Worker, D1 and access control | $basket-worker | servidor/worker/index.js |
| Excel, JSON and migration | $basket-dados | android/Workbook.java and servidor/test.mjs |
| Docker, APK, signing and versions | $basket-build | compose.yaml and build.sh |

## Commands from the root

- Isolated tests with `docker compose run --rm --build test`.
- Tests and debug APK with `docker compose run --rm --build debug`.
- Check `git diff --check` and `git status --short`. Preserve user files.
- If the Docker engine is unavailable, use `bash scripts/test.sh` only with Java 21 and Node 24 installed. Distinguish native tests, Docker builds and device testing.

## Boundaries

- Keep Java, direct Android SDK compilation, the ES module Worker and D1. R2 is unnecessary. Preserve the release package ID and signing certificate across updates.
- Use synthetic data for tests. Never print environments, codes, request bodies, exports or private responses. Exclude local configuration and secrets from Git and images. Never embed the family endpoint in an APK or commit it to Git.
- Use a test D1 database for integration checks. Deployment, migration, code rotation, session revocation and production writes require a request covering the action.
- Exclude APKs, keys, data and customised Workers from commits. Prepare signed releases only on request.
- Report changes, commands and results, data impact, any required Worker update and remaining checks.
