# Arret des processus demarres par start_all.ps1.
$root = Split-Path -Parent $PSScriptRoot
$file = Join-Path $root 'Tests\pids.json'
if (Test-Path $file) {
    $list = Get-Content -Raw -Encoding UTF8 $file | ConvertFrom-Json
    foreach ($p in $list) {
        Stop-Process -Id $p.pid -Force -ErrorAction SilentlyContinue
        Write-Output ("stopped {0} pid={1}" -f $p.name, $p.pid)
    }
} else {
    Write-Output "Aucun fichier pids.json ; recherches les ports 8090-8093."
    foreach ($port in 8090,8091,8092,8093) {
        Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue |
            ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }
    }
}
