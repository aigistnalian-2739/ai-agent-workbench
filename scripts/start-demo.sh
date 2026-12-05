#!/usr/bin/env bash
set -e
echo "=== Starting Enterprise AI Agent Workbench (Pure Spring Boot + Embedded H2 + Local RAG) ==="
if [ -f .env ]; then
  set -a && source .env && set +a
fi
echo "Open http://localhost:8080 once startup completes."
cd backend && mvn spring-boot:run
