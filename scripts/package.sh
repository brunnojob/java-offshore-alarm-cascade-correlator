#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

rid=${1:?Usage: scripts/package.sh RID}
case "$rid" in
  linux-x64|linux-arm64|osx-x64|osx-arm64) ext=; suffix=.tar.gz ;;
  win-x64) ext=.exe; suffix=.zip ;;
  *) printf 'Unsupported platform: %s\n' "$rid" >&2; exit 2 ;;
esac

stage=$(mktemp -d)
trap 'rm -rf -- "$stage"' EXIT
output_dir="$PWD/dist/release"
mkdir -p "$output_dir"

mkdir -p build/classes
javac --release 21 -d build/classes Main.java
jar --create --file "$stage/alarm-cascade.jar" --main-class Main -C build/classes .
jlink --add-modules java.base --strip-debug --no-header-files --no-man-pages --compress=zip-6 --output "$stage/runtime"
"$stage/runtime/bin/java$ext" -jar "$stage/alarm-cascade.jar" --self-test
"$stage/runtime/bin/java$ext" -jar "$stage/alarm-cascade.jar" --demo --fast
"$stage/runtime/bin/java$ext" -jar "$stage/alarm-cascade.jar" < examples/input.txt

cp LICENSE "$stage/LICENSE"
target="$output_dir/alarm-cascade-$rid$suffix"
if [[ "$rid" == win-* ]]; then
  python -m zipfile -c "$target" "$stage"/*
else
  tar -czf "$target" -C "$stage" .
fi

python - "$target" <<'PYTHON'
from hashlib import file_digest
from pathlib import Path
import sys

archive = Path(sys.argv[1])
with archive.open("rb") as stream:
    digest = file_digest(stream, "sha256").hexdigest()
archive.with_name(archive.name + ".sha256").write_text(
    f"{digest}  {archive.name}\n", encoding="ascii", newline="\n"
)
PYTHON
