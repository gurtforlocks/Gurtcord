#!/usr/bin/env bash
# Turns a checkout of Valenced/valenced-manager into Slimecord Manager.
# Usage: rebrand-manager.sh <manager checkout> <this repo checkout>
set -euo pipefail
MGR="$1"; SELF="$2"
G="$MGR/app/build.gradle.kts"
RES="$MGR/app/src/main/res"
REPO="gurtforlocks/Gurtcord"
# Public half of signing/bundle-signing.key. The manager only trusts patches signed with it.
BUNDLE_PUBKEY="a7f9e01a7b40dfbe2232a97e318778caea342772b07f73a4bcdbaf8b956705b1"

# Where the module and patches are downloaded from
sed -i 's#Valenced/valenced\([^-]\)#'"$REPO"'\1#' "$G"
# Never offer the official manager's updates
sed -i 's#"Valenced/valenced-manager"#"gurtforlocks/does-not-exist"#' "$MGR/app/src/main/java/app/valenced/manager/ui/viewmodel/home/HomeViewModel.kt"
# Trusted patch-signing key
sed -i -E "s/^patchesPublicKey *=.*/patchesPublicKey = $BUNDLE_PUBKEY/" "$MGR/gradle.properties"
# Own app id, so it installs next to the official manager
sed -i -E 's/(applicationId *= *)"[^"]+"/\1"dev.slimecord.manager"/' "$G"
# Name of the patched Discord, its package name and its icon colour (black)
sed -i '/"MOD_NAME"/s/Valenced/Slimecord/' "$G"
sed -i '/"MODDED_APP_PACKAGE_NAME"/s/app\.valenced/app.slimecord/' "$G"
sed -i '/"MODDED_APP_ICON",/s/0xFF37EBFF/0xFF000000/' "$G"
# Visible text
grep -rlE 'Valenced' "$RES/values" | xargs -r sed -i 's/Valenced/Slimecord/g'

# Manager launcher icon
mkdir -p "$RES/drawable-nodpi"
cp "$SELF/branding/manager-icon.png" "$RES/drawable-nodpi/slime_icon.png"
for f in ic_launcher ic_launcher_round; do
cat > "$RES/mipmap-anydpi-v26/$f.xml" << 'XML'
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background"/>
    <foreground>
        <inset android:drawable="@drawable/slime_icon" android:inset="16%" />
    </foreground>
</adaptive-icon>
XML
done
sed -i 's/#FF37EBFF/#FF020202/' "$RES/drawable/ic_launcher_background.xml"

# Fail loudly if any rewrite did not land
chk() { grep -qF -- "$2" "$1" || { echo "REBRAND FAILED: '$2' missing from $1"; exit 1; }; }
chk "$G" '"REPO", "\"gurtforlocks/Gurtcord\""'
chk "$G" 'applicationId = "dev.slimecord.manager"'
chk "$G" '"MOD_NAME", "\"Slimecord\""'
chk "$G" '"MODDED_APP_PACKAGE_NAME", "\"app.slimecord\""'
chk "$G" '"MODDED_APP_ICON", "0xFF000000"'
chk "$MGR/gradle.properties" "$BUNDLE_PUBKEY"
chk "$MGR/app/src/main/java/app/valenced/manager/ui/viewmodel/home/HomeViewModel.kt" 'gurtforlocks/does-not-exist'
chk "$RES/values/strings.xml" 'Slimecord Manager'
chk "$RES/drawable/ic_launcher_background.xml" '#FF020202'
chk "$RES/mipmap-anydpi-v26/ic_launcher.xml" '@drawable/slime_icon'
test -s "$RES/drawable-nodpi/slime_icon.png"
echo "Rebrand OK"
