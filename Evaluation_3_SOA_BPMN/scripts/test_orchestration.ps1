# Tests HTTP de bout en bout de l'orchestrateur BPMN (évaluation 3).
# Prérequis : API Éval 2 sur :8086 et orchestrateur Camunda sur :8087.
$root  = Split-Path -Parent $PSScriptRoot
$base  = Join-Path $root 'Tests'
$corps = Join-Path $root 'Tests\tests'
$api   = "http://localhost:8087"

function Appel($nom, $methode, $url, $fichierCorps) {
    if ($fichierCorps) {
        $code = curl.exe -s -X $methode -H "Content-Type: application/json" `
                  --data-binary "@$corps\$fichierCorps" -o "$base\$nom.json" -w "%{http_code}" $url
    } else {
        $code = curl.exe -s -o "$base\$nom.json" -w "%{http_code}" $url
    }
    Write-Output ("{0,-34} HTTP {1}" -f $nom, $code)
}

Appel "eval3_definition"        "GET"  "$api/process/definition"                         $null
Appel "eval3_commande_valide"   "POST" "$api/process/commandes"  "demande_valide.json"
Appel "eval3_commande_refusee"  "POST" "$api/process/commandes"  "demande_refusee.json"
Appel "eval3_demande_invalide"  "POST" "$api/process/commandes"  "demande_invalide.json"
Appel "eval3_instances"         "GET"  "$api/process/instances"                           $null
Appel "eval3_engine_rest_def"   "GET"  "$api/engine-rest/process-definition?processDefinitionKey=unishop_commande" $null
