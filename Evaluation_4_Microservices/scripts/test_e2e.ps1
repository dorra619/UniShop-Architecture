# Tests HTTP reels de bout en bout via la passerelle (port 8090).
# Aucune communication n'est simulee : les 4 processus Spring Boot doivent etre demarres.
# curl.exe conserve les corps de reponse meme pour les codes 4xx/5xx.
$ErrorActionPreference = 'Continue'

$root   = Split-Path -Parent $PSScriptRoot
$tests  = Join-Path $root 'Tests'
$bodies = Join-Path $root 'Tests'
$base   = 'http://localhost:8090'
New-Item -ItemType Directory -Force -Path $tests | Out-Null

function Call {
    param(
        [string]$name,
        [string]$method,
        [string]$url,
        [string]$bodyFile = '',
        [string]$expected = ''
    )

    $out = Join-Path $tests ($name + '.json')
    if ($bodyFile) {
        $bodyPath = Join-Path $bodies $bodyFile
        $status = & curl.exe -s -X $method -H "Content-Type: application/json; charset=utf-8" `
                             --data-binary "@$bodyPath" -o $out -w "%{http_code}" $url
    } else {
        $status = & curl.exe -s -X $method -o $out -w "%{http_code}" $url
    }
    if (-not $status) { $status = 'ERR' }

    Write-Host ("{0,-32} {1,-6} HTTP {2,-4} (attendu {3})" -f $name, $method, $status, $expected)
    return [pscustomobject]@{
        name = $name; method = $method; url = $url
        status = $status; expected = $expected; file = (Split-Path $out -Leaf)
    }
}

$results = @()
$results += Call 'e4_gateway_health'        GET  "$base/health"                           '' '200'
$results += Call 'e4_sante_services'        GET  "$base/api/sante"                       '' '200'
$results += Call 'e4_catalogue'             GET  "$base/api/produits"                   '' '200'
$results += Call 'e4_produit_detail'        GET  "$base/api/produits/2"                  '' '200'
$results += Call 'e4_recherche'             GET  "$base/api/produits/recherche?q=souris" '' '200'
$results += Call 'e4_commande_valide'       POST "$base/api/commandes" 'commande_valide.json'    '201'
$results += Call 'e4_commande_refusee'      POST "$base/api/commandes" 'commande_refusee.json'   '409'
$results += Call 'e4_commande_invalide'     POST "$base/api/commandes" 'commande_invalide.json'  '400'

$valid = $null
try { $valid = Get-Content -Raw -Encoding UTF8 (Join-Path $tests 'e4_commande_valide.json') | ConvertFrom-Json } catch { }
if ($valid -and $valid.id) {
    $results += Call 'e4_commande_detail'   GET  "$base/api/commandes/$($valid.id)"     '' '200'
}

$results += Call 'e4_catalogue_apres'       GET  "$base/api/produits/2"                  '' '200'
$results += Call 'e4_notifications'         GET  "$base/api/notifications"              '' '200'
$results += Call 'e4_direct_catalog_health' GET  'http://localhost:8091/health'          '' '200'
$results += Call 'e4_direct_order_health'   GET  'http://localhost:8092/health'          '' '200'
$results += Call 'e4_direct_notif_health'   GET  'http://localhost:8093/health'          '' '200'

$results | ConvertTo-Json -Depth 5 | Out-File (Join-Path $tests 'http_summary.json') -Encoding utf8
Write-Output ("Total appels : {0}" -f $results.Count)
