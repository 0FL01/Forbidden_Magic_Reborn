#!/usr/bin/env bash
# One-command build for Forbidden Magic: Reborn.
#
# Why this script exists — plain `gradle build` is unreliable on this machine:
#   1. JAVA_HOME points at a JRE 8 (jre1.8.0_511, no javac) while `javac` on
#      PATH is 25, so neither can compile 1.8 sources for ForgeGradle 3.
#   2. ~/.gradle/gradle.properties used to pin org.gradle.java.home to a JDK 17
#      path that no longer exists. Every build that had to START a daemon died
#      with "Could not dispatch a message to the daemon" — --no-daemon simply
#      made it visible because it always starts a fresh one.
#   3. The project path contains CJK characters and gradle.properties is
#      decoded as ISO-8859-1, so the JDK path cannot be stored there.
#
# This script pins the JDK on the command line (where the path survives
# unmangled) and always builds offline against the local ForgeGradle cache.
#
# Usage:
#   ./build.sh                      full build, jar lands in build/libs/
#   ./build.sh clean build          extra arguments are passed to Gradle
#   ./build.sh compileJava          compile only, fast feedback
#   RESET=1 ./build.sh              stop stale daemons first (use if it hangs)

set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT" || exit 1

ZULU="$ROOT/../build-tools/zulu8.78.0.19-ca-jdk8.0.412-win_x64"
GRADLE_BIN="${GRADLE_BIN:-$HOME/.gradle/wrapper/dists/gradle-4.10.3-bin/31t79e2qsceia4mkbojplrgx/gradle-4.10.3/bin/gradle}"

die() {
    printf '\n[build] ERROR: %s\n' "$*" >&2
    exit 1
}

[ -d "$ZULU" ] || die "JDK 8 not found at $ZULU (was build-tools moved?)"
[ -f "$ZULU/bin/javac.exe" ] || die "$ZULU is not a JDK (no bin/javac.exe); point it at a full JDK 8"
[ -f "$GRADLE_BIN" ] || die "Gradle 4.10.3 launcher not found: $GRADLE_BIN (override with GRADLE_BIN=...)"

export JAVA_HOME="$ZULU"
export PATH="$JAVA_HOME/bin:$PATH"

JVMARGS="-Xmx2G -XX:MaxMetaspaceSize=512m -Dfile.encoding=UTF-8 -Duser.language=en -Duser.country=US"

if [ "$#" -gt 0 ]; then
    TASKS=("$@")
else
    TASKS=(build)
fi

if [ "${RESET:-0}" = "1" ]; then
    printf '[build] stopping existing daemons\n'
    "$GRADLE_BIN" --stop >/dev/null 2>&1
fi

printf '[build] jdk    : %s\n' "$JAVA_HOME"
printf '[build] gradle : %s\n' "$GRADLE_BIN"
printf '[build] tasks  : %s\n\n' "${TASKS[*]}"

"$GRADLE_BIN" "${TASKS[@]}" --offline --console=plain \
    -Dorg.gradle.java.home="$JAVA_HOME" \
    -Dorg.gradle.jvmargs="$JVMARGS"
STATUS=$?

if [ "$STATUS" -ne 0 ]; then
    printf '\n[build] FAILED (exit %s)\n' "$STATUS" >&2
    printf '[build] If the log ends with "Could not dispatch a message to the daemon",\n' >&2
    printf '        the cached daemon is stale: run  RESET=1 ./build.sh\n' >&2
    exit "$STATUS"
fi

JAR="$(ls -t build/libs/*.jar 2>/dev/null | head -1)"
if [ -n "${JAR:-}" ]; then
    printf '[build] OK     %s\n' "$JAR"
    printf '[build]        %s bytes   sha256:%s\n' "$(stat -c %s "$JAR")" "$(sha256sum "$JAR" | cut -c1-16)"
fi
