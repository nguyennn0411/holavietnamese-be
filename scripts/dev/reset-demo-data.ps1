param([string]$MavenCommand = 'mvn')
$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path

Push-Location $repoRoot
try {
    $envFile = Join-Path $repoRoot '.env'
    if (-not (Test-Path -LiteralPath $envFile)) { throw 'Local .env is required.' }
    $dbUrl = Get-Content -LiteralPath $envFile | Where-Object { $_ -match '^DB_URL=' } | Select-Object -First 1
    if ($dbUrl -notmatch '^DB_URL=jdbc:mysql://(127\.0\.0\.1|localhost):[0-9]+/') {
        throw 'Demo reset requires a local loopback MySQL connection in .env.'
    }
    $arguments = '--spring.profiles.active=local --server.port=0 --spring.devtools.restart.enabled=false --app.demo.reset.enabled=true --app.demo.reset.confirm=learnerdemo'
    & $MavenCommand -DskipTests spring-boot:run "-Dspring-boot.run.arguments=$arguments"
    if ($LASTEXITCODE -ne 0) { throw 'Demo reset failed; inspect the backend startup error.' }
    Write-Host 'Demo learner reset and learning progress initialization completed.'
} finally {
    Pop-Location
}
