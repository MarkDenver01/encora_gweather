#!/usr/bin/env bash
set -euo pipefail

echo "== Clean =="
./gradlew clean

echo "== Run JVM unit tests (all modules) =="
./gradlew test

echo ">>>>> All unit tests passed <<<<<"