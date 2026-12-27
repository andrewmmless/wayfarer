# Back up or restore every account and save. See "Backups" in docs/DEPLOYMENT.md.
#   .\scripts\backup.ps1                      save a copy to your user folder, wayfarer-backups
#   .\scripts\backup.ps1 check   <file>       see whether a backup file is whole
#   .\scripts\backup.ps1 restore <file>       fill an EMPTY database from a file (refuses one with players)
# Asks for the database details if they are not already set. They are used for this run only and are not stored.
param([ValidateSet('save','check','restore')][string]$What = 'save', [string]$File = '')
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$jar = Get-ChildItem (Join-Path $root 'target') -Filter 'rpg-game-*.jar' -ErrorAction SilentlyContinue | Sort-Object LastWriteTime | Select-Object -Last 1
if (-not $jar) { Write-Host 'Build the game first: .\mvnw -q package -DskipTests'; exit 1 }
$old = @{}
foreach ($n in 'DATABASE_URL','DATABASE_USERNAME','DATABASE_PASSWORD') { $old[$n] = [Environment]::GetEnvironmentVariable($n) }
$code = 1
try {
    if ($What -ne 'check') {
        if (-not $env:DATABASE_URL) {
            $env:DATABASE_URL = Read-Host 'DATABASE_URL (from Render, starts with jdbc:postgresql://)'
            $env:DATABASE_USERNAME = Read-Host 'DATABASE_USERNAME'
            $secret = Read-Host 'DATABASE_PASSWORD' -AsSecureString
            $env:DATABASE_PASSWORD = (New-Object System.Net.NetworkCredential('', $secret)).Password
        }
    }
    $opts = @('-cp', $jar.FullName, '-Dloader.main=SaveBackup', 'org.springframework.boot.loader.launch.PropertiesLauncher', $What)
    if ($File) { $opts += $File }
    & java @opts
    $code = $LASTEXITCODE
} finally {
    foreach ($n in $old.Keys) { [Environment]::SetEnvironmentVariable($n, $old[$n]) }
}
exit $code
