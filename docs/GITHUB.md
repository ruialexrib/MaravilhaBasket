# GitHub setup and future sessions

Create an empty GitHub repository such as `ruialexrib/maravilha-basket`. Choose its visibility. Skip adding a README, licence or .gitignore on GitHub if already present locally.

Choose one of the following options. Keep keys, codes, customised Workers and data files outside the project. Pushing `.github/workflows/android.yml` requires permission to write workflows.

## From an existing Git bundle

If you have `MaravilhaBasket.bundle`, run these commands from its directory with Git installed. Adjust the remote URL if necessary.

```sh
git clone -b main MaravilhaBasket.bundle maravilha-basket
cd maravilha-basket
git remote set-url origin https://github.com/ruialexrib/maravilha-basket.git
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
git remote add origin https://github.com/ruialexrib/maravilha-basket.git
git push -u origin main
```

## Rename the existing repository

The repository slug changes to `ruialexrib/maravilha-basket`. The app name, release APK filename, Android package, signing key, Cloudflare Worker and D1 remain unchanged.

1. Review and merge the transition changes. Build Android 2.17 with the original release signing key, check its certificate against 2.16, and publish `v2.17` with the single `MaravilhaBasket-2.17-release.apk` and its SHA-256 in the release notes while the existing repository still has its original name.
2. Update every existing release installation to 2.17 before renaming. Older APKs use the original GitHub API endpoint and reject metadata redirects, so an installation left behind may need to download and install the signed APK manually. Do not uninstall the existing app. The 2.17 updater and About link use the new address directly and may be unavailable until the rename.
3. In the existing repository, open Settings → General → Repository name and enter `maravilha-basket`. Do not create a replacement repository or reuse the original name. See [GitHub's rename guide](https://docs.github.com/en/repositories/creating-and-managing-repositories/renaming-a-repository).
4. Update each local clone:

   ```sh
   git remote set-url origin https://github.com/ruialexrib/maravilha-basket.git
   git remote -v
   git fetch origin
   ```

5. Open the new repository and confirm Releases, Actions and the 2.17 asset remain available. On a device running 2.17, use Sobre → Verificar atualizações and confirm the latest version is reported. The GitHub button in Sobre should open the renamed repository. Check the family list and saved connection. Manually run the release-integrity workflow if needed.

No Worker deployment or data migration is needed. The repository name does not change the existing Docker Compose volumes if the local directory name is retained; moving or renaming the local directory can change the default Compose project name and debug key volume.

## Resume development

Open the root folder in Codex or select the connected GitHub repository. A useful first prompt is “Read AGENTS.md and docs/ESTADO.md. Check tests and the debug build without publishing or using real credentials.”

Use `$basket-android`, `$basket-worker`, `$basket-dados` or `$basket-build` for focused tasks. Codex discovers [AGENTS.md](https://developers.openai.com/codex/guides/agents-md/) and [repository skills](https://developers.openai.com/codex/skills/). When Docker is unavailable, verify the Actions run for the matching commit before reporting Docker success.
