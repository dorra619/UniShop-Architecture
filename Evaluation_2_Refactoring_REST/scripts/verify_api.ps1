# Vérification HTTP réelle de l'API REST UniShop (évaluation 2).
# Prérequis : l'application est démarrée sur http://localhost:8086.
# Les résultats sont écrits dans un dossier séparé afin de ne pas écraser les preuves historiques.
$ErrorActionPreference = 'Continue'

$root   = Split-Path -Parent $PSScriptRoot
$out    = Join-Path $root 'Tests\recheck'
$bodies = Join-Path $root 'Tests\tests'
$api    = 'http://localhost:8086/api'
New-Item -ItemType Directory -Force -Path $out | Out-Null

function Appel {
    param(
        [string]$name,
        [string]$method,
        [string]$url,
        [string]$bodyFile = '',
        [string]$expected = ''
    )
    $target = Join-Path $out ($name + '.json')
    if ($bodyFile) {
        $bodyPath = Join-Path $bodies $bodyFile
        $status = & curl.exe -s -X $method -H "Content-Type: application/json; charset=utf-8" `
                             --data-binary "@$bodyPath" -o $target -w "%{http_code}" $url
    } else {
        $status = & curl.exe -s -X $method -o $target -w "%{http_code}" $url
    }
    if (-not $status) { $status = 'ERR' }
    Write-Host ("{0,-32} {1,-6} HTTP {2,-4} (attendu {3})" -f $name, $method, $status, $expected)
    return [pscustomobject]@{
        name = $name; method = $method; status = $status
        expected = $expected; file = (Split-Path $target -Leaf)
    }
}

$results = @()
$results += Appel 'eval2_produits'          GET  "$api/produits"                    '' '200'
$results += Appel 'eval2_produit_1'         GET  "$api/produits/1"                  '' '200'
$results += Appel 'eval2_recherche'         GET  "$api/produits/recherche?q=souris" '' '200'
$results += Appel 'eval2_produit_404'       GET  "$api/produits/999"                '' '404'
$results += Appel 'eval2_commande_post'     POST "$api/commandes" 'commande_valide.json'         '201'
$results += Appel 'eval2_commande_invalide' POST "$api/commandes" 'commande_invalide.json'       '400'
$results += Appel 'eval2_stock_insuffisant' POST "$api/commandes" 'commande_stock_insuffisant.json' '409'
$results += Appel 'eval2_openapi'           GET  'http://localhost:8086/v3/api-docs' '' '200'

$results | ConvertTo-Json -Depth 4 | Set-Content -Encoding UTF8 (Join-Path $out 'http_summary_recheck.json')
Write-Host ("Résumé réel enregistré : {0}" -f (Join-Path $out 'http_summary_recheck.json'))
