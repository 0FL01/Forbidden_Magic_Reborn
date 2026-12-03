#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
if [ "$#" -eq 0 ]; then set -- build; fi
exec bash ./gradlew "$@"
