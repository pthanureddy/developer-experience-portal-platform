$ErrorActionPreference = 'Stop'

$mavenCache = "$PSScriptRoot\..\..\tmp\m2-portal"

Push-Location "$PSScriptRoot\..\catalog-service"
try { .\mvnw.cmd --batch-mode "-Dmaven.repo.local=$mavenCache" verify } finally { Pop-Location }

Push-Location "$PSScriptRoot\..\activity-service"
try { .\mvnw.cmd --batch-mode "-Dmaven.repo.local=$mavenCache" verify } finally { Pop-Location }

Push-Location "$PSScriptRoot\..\portal-web"
try {
    npm test -- --watch=false --browsers=ChromeHeadless
    npm run build
} finally { Pop-Location }

docker compose -f "$PSScriptRoot\..\compose.yaml" config --quiet
Write-Host 'All source, test, frontend build, and Compose configuration checks passed.'
