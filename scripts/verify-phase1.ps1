$ErrorActionPreference = "Stop"

Write-Host "Checking Java..."
java -version
Write-Host "Checking Maven..."
mvn -version

Write-Host "Checking Redis from Phase 0..."
docker compose exec redis redis-cli ping

Write-Host "Building Phase 1..."
mvn clean verify

Write-Host "Phase 1 build completed."
Write-Host "Start discovery-service and api-gateway in two PowerShell windows as described in README.md."
