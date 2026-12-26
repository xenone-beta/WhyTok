#!/usr/bin/env bash
set -euo pipefail
if [[ $# -lt 1 ]]; then echo "Usage: bash build48.sh tiktok-48.3.3.apk [signing options]"; exit 2; fi
apk="$(realpath "$1")"
shift
cd "$(dirname "$0")"
if [[ ! -f build.sh ]]; then cd source; fi
echo "1440dacb5f574e5fa2a4d0010914e056543e2667395cad8978a662e0db8cf890  $apk" | sha256sum -c -
mkdir -p build
export MARGYT_ART=1 MARGYT_PORT_SCAN=1 MARGYT_WORKERS="${MARGYT_WORKERS:-2}" MARGYT_JOBS="${MARGYT_JOBS:-4}" MARGYT_HEAP="${MARGYT_HEAP:-2400m}"
echo "Diagnostic build only. Inspect the PORTMISS entries in build/diagnostics.log before testing."
bash build.sh "$apk" "$@" 2>&1 | tee build/diagnostics.log
