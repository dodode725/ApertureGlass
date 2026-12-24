#!/usr/bin/env bash
set -euo pipefail
: "${GRADLE_LIB:?Set GRADLE_LIB to Gradle 8.9 lib/}"
here="$(cd "$(dirname "$0")";pwd)"
out="$(mktemp -d)"
trap 'rm -rf -- "$out"' EXIT
stdlib="$GRADLE_LIB/kotlin-stdlib-1.9.23.jar"
java -cp "$GRADLE_LIB/*" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-reflect -no-stdlib -jvm-target 17 -classpath "$stdlib" -d "$out/check.jar" \
 "$here/../src/main/java/jp/aperture/signal/SignalField.kt" "$here/FieldTest.kt"
java -cp "$stdlib:$out/check.jar" jp.aperture.signal.FieldTestKt
