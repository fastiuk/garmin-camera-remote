#!/bin/bash
# Builds the watch app.
#   build.sh [--beta] [device]
# The device is for the .prg, Instinct 3 Solar 45 mm if not given.
#   bin/Spusk.prg    for the simulator or for copying to GARMIN/Apps
#   bin/Spusk.iq     for the Connect IQ store, all watches of manifest.xml
# With --beta both get the id of the beta app, which the debug build of the phone app listens to;
# otherwise the public id, for the release build. See android/app/build.gradle.kts.
# The signing key is ../../developer_key; set GARMIN_KEY to use another one.
set -euo pipefail
cd "$(dirname "$0")"
PUBLIC_ID=dc30df637b1a4fcd94587127e1d75809
BETA_ID=3b749d3f306a4da19e7cd288c260286a
JUNGLE=monkey.jungle
if [ "${1:-}" = --beta ]; then
    shift
    trap 'rm -f beta.xml beta.jungle' EXIT
    sed "s/$PUBLIC_ID/$BETA_ID/" manifest.xml > beta.xml
    sed 's/manifest.xml/beta.xml/' monkey.jungle > beta.jungle
    JUNGLE=beta.jungle
fi
DEV=${1:-instinct3solar45mm}
KEY=${GARMIN_KEY:-../../developer_key}
SDK=$(tr -d '\r\n' < "$HOME/Library/Application Support/Garmin/ConnectIQ/current-sdk.cfg")
[ -f "$KEY" ] || { echo "Signing key not found: $KEY" >&2; exit 1; }
mkdir -p bin
"${SDK%/}/bin/monkeyc" -f "$JUNGLE" -d "$DEV" -y "$KEY" -r -w -l 2 -o bin/Spusk.prg
"${SDK%/}/bin/monkeyc" -e -f "$JUNGLE" -y "$KEY" -r -w -l 2 -o bin/Spusk.iq
