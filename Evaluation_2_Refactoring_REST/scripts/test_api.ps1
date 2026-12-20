# Tests HTTP reproductibles de l'API REST UniShop (évaluation 2).
# Prérequis : l'application tourne sur http://localhost:8086
$root  = Split-Path -Parent $PSScriptRoot
$base  = Join-Path $root 'Tests'
$corps = Join-Path $root 'Tests\tests'
$api   = "http://localhost:8086/api"

function Appel($nom, $methode, $url, $fichierCorps) {
    if ($fichierCorps) {
        $code = curl.exe -s -X $methode -H "Content-Type: application/json" `
                  --data-binary "@$corps\$fichierCorps" -o "$base\$nom.json" -w "%{http_code}" $url
    } else {
        $code = curl.exe -s -o "$base\$nom.json" -w "%{http_code}" $url
    }
    Write-Output ("{0,-32} HTTP {1}" -f $nom, $code)
}

Appel "eval2_produits"            "GET"  "$api/produits"                    $null
Appel "eval2_produit_1"           "GET"  "$api/produits/1"                  $null
Appel "eval2_recherche"           "GET"  "$api/produits/recherche?q=souris" $null
Appel "eval2_produit_404"         "GET"  "$api/produits/999"                $null
Appel "eval2_commande_post"       "POST" "$api/commandes"                   "commande_valide.json"
Appel "eval2_commande_invalid"    "POST" "$api/commandes"                   "commande_invalide.json"
Appel "eval2_stock_insuffisant"   "POST" "$api/commandes"                   "commande_stock_insuffisant.json"
Appel "eval2_openapi"             "GET"  "http://localhost:8086/v3/api-docs" $null
