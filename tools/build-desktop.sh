#!/usr/bin/env bash
# Build portátil para CI e para quem não tem credencial de leitura no GitHub Packages.
set -euo pipefail
cd "$(dirname "$0")/.."
root=$PWD
cache=${PATCH_TOOLS_CACHE:-"${XDG_CACHE_HOME:-$HOME/.cache}/business-companion"}
mkdir -p "$cache" patches/build/libs
fetch() {
  local path="$cache/$1" digest="$2" url="$3"
  if ! echo "$digest  $path" | sha256sum --check --status; then
    curl --fail --location --silent --show-error --retry 3 "$url" -o "$path.part"
    echo "$digest  $path.part" | sha256sum --check
    mv "$path.part" "$path"
  fi
}
fetch desktop.jar 21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628 https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar
fetch kot.zip 222ba516cdc4052ce0be9d2ec6adf3c5c64fc53156d7dd91d1f5317809431b98 https://github.com/JetBrains/kotlin/releases/download/v2.3.20/kotlin-compiler-2.3.20.zip
fetch r8.jar 98b7741c0ed50bf86174bea93a62d1879e838fae6d7166fd4fac2787e11b3572 https://storage.googleapis.com/r8-releases/raw/8.13.17/r8.jar
fetch gson.jar 96d3dd843dc2911de01cdabcd50064cb9e860353102a0a78c96fd833d396fc7d https://repo.maven.apache.org/maven2/com/google/code/gson/gson/2.15.0/gson-2.15.0.jar
build=$(mktemp -d)
trap 'rm -rf "$build"' EXIT
unzip -q "$cache/kot.zip" -d "$build"
compiler="$build/kotlinc/bin/kotlinc"
classpath="$cache/desktop.jar:$cache/gson.jar"
"$compiler" -language-version 2.2 -jvm-target 11 -cp "$classpath" patches/src/main/kotlin/dev -d "$build/patches.jar"
mkdir "$build/dex"
java -cp "$cache/r8.jar" com.android.tools.r8.D8 --min-api 26 --lib "${JAVA_HOME:?JDK 21}" --classpath "$cache/desktop.jar" --output "$build/dex" "$build/patches.jar"
version=$(sed -n 's/^version *= *//p' gradle.properties)
out="$root/patches/build/libs/patches-$version.mpp"
printf 'Name: Business Companion Patches\nVersion: %s\nDescription: Patches de recursos para WhatsApp Business\nAuthor: willymatheus2016-art\nLicense: GPLv3\n' "$version" > "$build/manifest"
cp "$build/patches.jar" "$out"
jar ufm "$out" "$build/manifest" -C "$build/dex" classes.dex
"$compiler" -language-version 2.2 -cp "$classpath" patches/src/main/kotlin/util/PatchListGenerator.kt -d "$build/catalog.jar"
(cd patches && java -cp "$build/catalog.jar:$classpath" util.PatchListGeneratorKt "$out")
python3 tests/check_bundle.py
