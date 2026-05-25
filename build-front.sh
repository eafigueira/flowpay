#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
echo
echo " FlowPay - build do React (frontend/dist -> backend/target/classes/static)"
echo
./mvnw -pl backend -Pbuild-front "$@"
