$ErrorActionPreference = 'Stop'

function Assert-NativeSuccess {
    param(
        [Parameter(Mandatory)] [string] $Step,
        [Parameter(Mandatory)] [int] $ExitCode
    )

    if ($ExitCode -ne 0) {
        throw "$Step failed with exit code $ExitCode."
    }
}

$repositoryRoot = (Resolve-Path "$PSScriptRoot\..").Path
$mavenCache = Join-Path $repositoryRoot '.cache\maven'

$nodeExecutable = if ($env:PORTAL_NODE_EXE) {
    (Resolve-Path -LiteralPath $env:PORTAL_NODE_EXE).Path
} else {
    (Get-Command node -ErrorAction Stop).Source
}
$nodeDirectory = Split-Path -Parent $nodeExecutable
$env:PATH = "$nodeDirectory$([IO.Path]::PathSeparator)$env:PATH"

$nodeVersion = (& $nodeExecutable --version).Trim()
Assert-NativeSuccess -Step 'Node runtime check' -ExitCode $LASTEXITCODE
$versionMatch = [regex]::Match($nodeVersion, '^v(?<major>\d+)\.(?<minor>\d+)\.(?<patch>\d+)$')
if (-not $versionMatch.Success) {
    throw "Could not parse Node version: $nodeVersion"
}
$major = [int] $versionMatch.Groups['major'].Value
$minor = [int] $versionMatch.Groups['minor'].Value
$patch = [int] $versionMatch.Groups['patch'].Value
$supportedNode = ($major -eq 22 -and ($minor -gt 22 -or ($minor -eq 22 -and $patch -ge 3))) `
    -or ($major -eq 24 -and ($minor -gt 15 -or ($minor -eq 15 -and $patch -ge 0))) `
    -or $major -ge 26
if (-not $supportedNode) {
    throw "Angular 22 requires Node ^22.22.3, ^24.15.0, or >=26.0.0; found $nodeVersion."
}

$npmCommand = (Get-Command npm -ErrorAction Stop).Source
$npmCli = Join-Path (Split-Path -Parent $npmCommand) 'node_modules\npm\bin\npm-cli.js'
if (-not (Test-Path -LiteralPath $npmCli -PathType Leaf)) {
    throw "Could not locate npm CLI beside $npmCommand."
}

function Invoke-PortalNpm {
    & $nodeExecutable $npmCli @args
}

Push-Location $repositoryRoot
try {
    & '.\catalog-service\mvnw.cmd' --batch-mode "-Dmaven.repo.local=$mavenCache" -f '.\pom.xml' clean verify
    Assert-NativeSuccess -Step 'Java reactor verification' -ExitCode $LASTEXITCODE
} finally {
    Pop-Location
}

Push-Location (Join-Path $repositoryRoot 'portal-web')
try {
    Invoke-PortalNpm ci
    Assert-NativeSuccess -Step 'Frontend dependency install' -ExitCode $LASTEXITCODE
    Invoke-PortalNpm audit --audit-level=low
    Assert-NativeSuccess -Step 'Frontend dependency audit' -ExitCode $LASTEXITCODE
    Invoke-PortalNpm run test:elements
    Assert-NativeSuccess -Step 'Stencil component tests' -ExitCode $LASTEXITCODE
    Invoke-PortalNpm exec -- playwright install chromium
    Assert-NativeSuccess -Step 'Angular test browser install' -ExitCode $LASTEXITCODE
    Invoke-PortalNpm run test:angular
    Assert-NativeSuccess -Step 'Angular library and application tests' -ExitCode $LASTEXITCODE
    Invoke-PortalNpm run build
    Assert-NativeSuccess -Step 'Stencil, Angular library, and application production builds' -ExitCode $LASTEXITCODE
} finally {
    Pop-Location
}

docker compose -f (Join-Path $repositoryRoot 'compose.yaml') config --quiet
Assert-NativeSuccess -Step 'Docker Compose validation' -ExitCode $LASTEXITCODE
Write-Host "Java, Stencil, Angular, dependency-audit, production-build, and Compose checks passed with $nodeVersion."
