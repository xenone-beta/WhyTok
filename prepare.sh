#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")" && pwd)"
dest="$root/source"
if [[ -e "$dest" ]]; then echo "source уже существует. Выберите чистый каталог."; exit 1; fi
work="$(mktemp -d "$root/.prepare.XXXXXXXX")"
trap 'rm -rf "$work"' EXIT
if [[ $# -eq 1 ]]; then
  file="$1"
  echo "e5bb46956978468ace85282831129ea451559971ffc0ecc64fd2d01c36d6e122  $file" | sha256sum -c -
  unzip -q "$file" -d "$work"
else
  git clone https://git.narez.xyz/narezany/MargyT.git "$work/margyt"
  git -C "$work/margyt" checkout --detach 8eb71f5ceb
  rm -rf "$work/margyt/.git"
fi
src="$work/margyt"
[[ "$(cat "$src/VERSION")" = 2.5.2 ]]
(cd "$src" && git apply --check "$root/whytok.patch" && git apply "$root/whytok.patch")
rm -f "$src/inject/java/cat/narezany/margyt"/{MusicDetail.java,MusicPage.java,MusicTab.java,OnlineMusic.java,ProfileTrack.java,TikMusic.java,Tune.java,TuneLyrics.java,TunePlayer.java,TuneRecs.java,TuneScreen.java,TuneService.java,Tunes.java}
cp -R "$root/art" "$root/inject" "$root/tests" "$src/"
cp "$root/INSTALL.md" "$root/check-dex.py" "$root/build48.sh" "$root/check-install.ps1" "$root/whytok-badges.json" "$root/plugins.json" "$root/WHY.md" "$src/"
mv "$src/README.md" "$src/UPSTREAM.md"
cp "$src/WHY.md" "$src/README.md"
mv "$src" "$dest"
echo "WhyTok подготовлен в $dest"

