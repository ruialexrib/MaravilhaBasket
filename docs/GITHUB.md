# GitHub setup and future sessions

Create an empty GitHub repository such as `ruialexrib/MaravilhaBasket`. Choose its visibility. Skip adding a README, licence or .gitignore on GitHub if already present locally.

Choose one of the following options. Keep keys, codes, customised Workers and data files outside the project. Pushing `.github/workflows/android.yml` requires permission to write workflows.

## From an existing Git bundle

If you have `MaravilhaBasket.bundle`, run these commands from its directory with Git installed. Adjust the remote URL if necessary.

```sh
git clone -b main MaravilhaBasket.bundle MaravilhaBasket
cd MaravilhaBasket
git remote set-url origin https://github.com/ruialexrib/MaravilhaBasket.git
git log --oneline -2
git push -u origin main
```

## From a source ZIP

Extract the full folder, including .agents and .github. Open a terminal alongside AGENTS.md and compose.yaml. You can create and publish a local repository with GitHub Desktop or use the commands below. Inspect staged files before committing.

```sh
git init -b main
git add .
git status --short
git commit -m "Import MaravilhaBasket with Docker and Codex instructions"
git remote add origin https://github.com/ruialexrib/MaravilhaBasket.git
git push -u origin main
```

## Resume development

Open the root folder in Codex or select the connected GitHub repository. A useful first prompt is “Read AGENTS.md and docs/ESTADO.md. Check tests and the debug build without publishing or using real credentials.”

Use `$basket-android`, `$basket-worker`, `$basket-dados` or `$basket-build` for focused tasks. Codex discovers [AGENTS.md](https://developers.openai.com/codex/guides/agents-md/) and [repository skills](https://developers.openai.com/codex/skills/). When Docker is unavailable, verify the Actions run for the matching commit before reporting Docker success.
