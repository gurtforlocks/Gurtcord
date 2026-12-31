# Slimecord

Slimecord is a rebranded build of [Valenced](https://github.com/Valenced/valenced), a Discord mobile client modification.
It is licensed under GPL-3.0 (see LICENSE). `android/patches` is AGPL-3.0. All credit for the code goes to the Valenced authors.

- Every push to `main` builds the Android loader and patches and publishes them under **Releases** (old builds stay).
- Run **Actions → Build Slimecord Manager** to build the manager app (published as a pre-release).
- The patched Discord installs as **Slimecord** (`app.slimecord`) with a black icon.
- Extra plugins and themes come from Valenced's community plugin repository, which the app adds by default.
