#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
echo "Executando testes do backend..."
./mvnw test -pl backend -Dskip.frontend.build=true -q
echo "Executando testes do frontend..."
cd frontend
npm ci
npm test
