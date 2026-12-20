# Demarrage local des 4 microservices de l'Evaluation 4.
# Prerequis : JAVA_HOME defini et `mvn -B package` deja execute.
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$tests = Join-Path $root 'Tests'
New-Item -ItemType Directory -Force -Path $tests | Out-Null

$java = Join-Path $env:JAVA_HOME 'bin\java.exe'
if (-not (Test-Path $java)) { $java = 'java' }

$services = @(
    @{ name = 'notification-service'; module = 'notification-service'; jar = 'notification-service-4.0.0.jar'; port = 8093 },
    @{ name = 'catalog-service';      module = 'catalog-service';      jar = 'catalog-service-4.0.0.jar';      port = 8091 },
    @{ name = 'order-service';        module = 'order-service';        jar = 'order-service-4.0.0.jar';        port = 8092 },
    @{ name = 'Gateway';          module = 'Gateway';          jar = 'Gateway-4.0.0.jar';          port = 8090 }
)

$pids = @()
foreach ($s in $services) {
    $wd  = Join-Path $root $s.module
    $jar = Join-Path $wd ('target\' + $s.jar)
    if (-not (Test-Path $jar)) { throw "Jar introuvable : $jar" }

    $out = Join-Path $tests ($s.name + '.out.log')
    $err = Join-Path $tests ($s.name + '.err.log')
    $javaArgs = @('-jar', ('"' + $jar + '"'))
    $p = Start-Process -FilePath $java -ArgumentList $javaArgs -WorkingDirectory $wd `
                       -RedirectStandardOutput $out -RedirectStandardError $err -PassThru
    $pids += [pscustomobject]@{ name = $s.name; pid = $p.Id; port = $s.port }
    Write-Output ("started {0,-22} pid={1,-7} port={2}" -f $s.name, $p.Id, $s.port)
}

$pids | ConvertTo-Json -Depth 3 | Out-File (Join-Path $tests 'pids.json') -Encoding utf8

