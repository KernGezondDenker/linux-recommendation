# =====================================================================
# Demonstration de la bascule MySQL <-> MongoDB (cahier 5.3, NF-03).
#
#   powershell -ExecutionPolicy Bypass -File .\docs\demo-bascule.ps1
#
# "powershell -File" ouvre un processus separe : la variable
# SPRING_PROFILES_ACTIVE posee ici ne reste pas dans le terminal.
#
# Aucun accent dans ce fichier : PowerShell 5.1 lit un .ps1 sans BOM
# dans l'encodage de Windows, et les accents s'afficheraient mal.
# =====================================================================

# Une erreur PowerShell arrete le script au lieu de le laisser continuer
# sur un etat faux. Ne couvre PAS docker : voir $LASTEXITCODE plus bas.
$ErrorActionPreference = 'Stop'

# Une variable jamais definie (faute de frappe dans son nom) devient une
# erreur qui la nomme, au lieu d'une valeur vide passee en silence.
Set-StrictMode -Version 1.0

# Masque la barre de progression d'Invoke-WebRequest, qui polluerait
# l'ecran pendant la demonstration.
$ProgressPreference = 'SilentlyContinue'

$urlCatalogue = 'http://localhost:8081'
$urlRecommandation = 'http://localhost:8082'

# Profil interroge pendant la demonstration : un debutant, bureautique et
# ecole, qui prefere un systeme leger. Choisi parce que son top 3 n'a
# aucune egalite de score : a egalite, l'ordre dependrait de celui que
# rend la base, et la comparaison pourrait echouer sans vraie difference.
$machineDemo = '{"ramMb":8192,"storageGb":256,"cpuMhz":3000,"cpuCores":4,"is32bitOnly":false,"hasProprietaryGpu":true,"skillLevel":1,"selectedUseCases":["OFFICE","EDUCATION"],"prefersLightweight":true}'

# Se place a la racine du depot, ou se trouve docker-compose.yml, quel
# que soit le dossier d'ou le script est lance.
Set-Location (Split-Path $PSScriptRoot -Parent)

# Attend qu'un service soit pret. "docker compose up -d" rend la main des
# que les conteneurs tournent, avant que Spring ait demarre.
# /actuator/health ne rend 200 qu'une fois le service pret, donnees de
# reference chargees comprises pour catalog-service en profil mongo.
function Wait-Service {
    param(
        [Parameter(Mandatory)][string]$Nom,
        [Parameter(Mandatory)][string]$Url,
        [int]$DelaiMaxSecondes = 90
    )
    $limite = (Get-Date).AddSeconds($DelaiMaxSecondes)
    while ((Get-Date) -lt $limite) {
        try {
            # -UseBasicParsing : sans lui, PowerShell 5.1 passe par le
            # moteur d'Internet Explorer pour lire la reponse.
            # -TimeoutSec : une requete bloquee ne fige pas la boucle.
            $reponse = Invoke-WebRequest -Uri "$Url/actuator/health" -UseBasicParsing -TimeoutSec 2
            if ($reponse.StatusCode -eq 200) { return }
        }
        catch {
            # Attendu pendant le demarrage : connexion refusee, puis 503.
            # Visible seulement si $VerbosePreference vaut 'Continue'.
            Write-Verbose "pas encore pret : $($_.Exception.Message)"
        }
        Start-Sleep -Milliseconds 500
    }
    throw "$Nom ne repond pas apres $DelaiMaxSecondes s. Voir : docker compose logs $Nom"
}

# Lit dans les logs le profil que Spring annonce au demarrage. C'est la
# preuve de la bascule : la valeur vient du service, et non du script.
# -Last 1 : apres un simple redemarrage, les logs contiennent plusieurs
# demarrages, et seul le dernier compte.
function Get-ProfilActif {
    $trouve = docker compose logs --no-log-prefix catalog-service |
        Select-String -Pattern 'profile is active: "(\w+)"' |
        Select-Object -Last 1
    if ($null -eq $trouve) {
        throw 'profil actif introuvable dans les logs de catalog-service'
    }
    return $trouve.Matches[0].Groups[1].Value
}

# Demarre la pile avec le profil demande. Compose ne recree que les
# conteneurs dont la configuration a change : lors de la bascule, seul
# catalog-service l'est, et les autres restent "Running".
function Start-Catalogue {
    param(
        # Une faute de frappe est refusee ici. Sinon, docker compose
        # reussirait et le service s'arreterait juste apres.
        [Parameter(Mandatory)]
        [ValidateSet('mysql', 'mongo')]
        [string]$Profil
    )

    $env:SPRING_PROFILES_ACTIVE = $Profil
    docker compose up -d
    if ($LASTEXITCODE -ne 0) {
        throw "docker compose a echoue (code $LASTEXITCODE)"
    }
    Wait-Service -Nom 'catalog-service' -Url $urlCatalogue
    Wait-Service -Nom 'recommendation-service' -Url $urlRecommandation

    # Ne jamais croire la seule variable : on compare avec ce que Spring
    # a reellement charge.
    $actif = Get-ProfilActif
    if ($actif -ne $Profil) {                                # TODO 5 : le profil actif n'est pas celui demande
        throw "profil actif : $actif, attendu : $Profil"
    }
    Write-Host "catalog-service pret, profil actif annonce par Spring : $actif"
}

# Interroge une adresse et rend la reponse JSON en objets PowerShell.
# Sans $Corps : un GET. Avec $Corps : un POST de ce JSON.
function Get-Donnees {
    param(
        [Parameter(Mandatory)][string]$Uri,
        [string]$Corps
    )

    $parametres = @{ Uri = $Uri; UseBasicParsing = $true; TimeoutSec = 10 }
    if ($Corps) {
        $parametres.Method = 'POST'
        $parametres.ContentType = 'application/json'
        $parametres.Body = $Corps
    }
    $reponse = Invoke-WebRequest @parametres

    # Decodage explicite en UTF-8 : l'API n'annonce pas d'encodage, et
    # PowerShell 5.1 suppose alors ISO-8859-1, qui casse les accents.
    $texte = [System.Text.Encoding]::UTF8.GetString($reponse.RawContentStream.ToArray())
    $donnees = $texte | ConvertFrom-Json

    # Une liste vide des deux cotes serait jugee "identique" sans rien
    # prouver : on s'arrete ici. Les deux tests sont utiles : pour "[]",
    # PowerShell 7 rend $null et la version 5.1 un tableau vide.
    if ($null -eq $donnees -or @($donnees).Count -eq 0) {
        throw "$Uri : reponse vide"
    }
    return $donnees
}

# Met un objet a plat : une ligne "chemin = valeur" par valeur simple,
# par exemple "[0].useCaseWeights.GAMING = 3". Les deux bases rendent les
# cles de useCaseWeights dans un ordre different : avec le chemin complet
# sur chaque ligne, cet ordre ne compte plus.
# L'ordre des tableaux, lui, compte : c'est le classement affiche.
function ConvertTo-Lignes {
    param($Valeur, [string]$Chemin = '')

    if ($null -eq $Valeur) {
        # Ecrit en toutes lettres : une exigence non publiee (null) ne
        # doit pas se confondre avec un texte vide.
        "$Chemin = null"
    }
    elseif ($Valeur -is [array]) {
        for ($i = 0; $i -lt $Valeur.Count; $i++) {
            ConvertTo-Lignes $Valeur[$i] "$Chemin[$i]"
        }
    }
    elseif ($Valeur -is [System.Management.Automation.PSCustomObject]) {
        foreach ($p in $Valeur.PSObject.Properties) {
            ConvertTo-Lignes $p.Value "$Chemin.$($p.Name)"
        }
    }
    else {
        "$Chemin = $Valeur"
    }
}

# Releve les trois reponses comparees, chacune sous son nom.
# [ordered] : l'affichage suivra toujours le meme ordre.
function Get-Releve {
    $releve = [ordered]@{}
    $releve['distributions'] = ConvertTo-Lignes (Get-Donnees "$urlCatalogue/api/v1/distributions")
    $releve['use-cases'] = ConvertTo-Lignes (Get-Donnees "$urlCatalogue/api/v1/use-cases")
    $releve['recommandation'] = ConvertTo-Lignes (Get-Donnees "$urlRecommandation/api/v1/recommendations" $machineDemo)
    return $releve
}

# Compare deux releves, reponse par reponse, et affiche chaque ecart avec
# la base d'ou il vient. Rend $true si tout est identique.
function Compare-Releve {
    param($Mysql, $Mongo)

    $identique = $true
    foreach ($nom in $Mysql.Keys) {
        # -CaseSensitive : par defaut, "OFFICE" et "office" seraient egaux.
        # @(...) : garantit un tableau, meme avec zero ou un seul ecart.
        $ecarts = @(Compare-Object -ReferenceObject $Mysql[$nom] -DifferenceObject $Mongo[$nom] -CaseSensitive)

        if ($ecarts.Count -eq 0) {
            Write-Host "$nom : identique ($($Mysql[$nom].Count) valeurs)" -ForegroundColor Green
        }
        else {
            Write-Host "$nom : DIFFERENT" -ForegroundColor Red
            foreach ($ecart in $ecarts) {
                # "<=" : ligne presente seulement dans la reference (mysql)
                $base = if ($ecart.SideIndicator -eq '<=') { 'mysql' } else { 'mongo' }
                Write-Host "  $base : $($ecart.InputObject)"
            }
            # Pas de return ici : on veut voir les ecarts des trois
            # reponses, et pas seulement ceux de la premiere.
            $identique = $false
        }
    }
    return $identique
}

# Le chronometre couvre toute la demonstration, premier demarrage compris.
# Objectif de la tache #144 : moins de 5 minutes.
$chronoStart = Get-Date

try {
    Start-Catalogue -Profil 'mysql'
    $releveMysql = Get-Releve
    Start-Catalogue -Profil 'mongo'
    $releveMongo = Get-Releve

    if (Compare-Releve -Mysql $releveMysql -Mongo $releveMongo) {
        Write-Host 'Les deux bases rendent les memes reponses.' -ForegroundColor Green
    }
    else {
        # throw : le script se termine en erreur, et pas seulement en rouge.
        throw 'Les deux bases ne rendent pas les memes reponses.'
    }

    # Arrete AVANT la pause : le temps passe a montrer le site au jury ne
    # fait pas partie de la mesure.
    $chronoEnd = Get-Date
    Write-Host ('Duree : {0:N0} s' -f ($chronoEnd - $chronoStart).TotalSeconds)

    # Pause : le site complet tourne sur MongoDB, le jury peut l'essayer.
    Write-Host 'Le site utilise maintenant MongoDB : http://localhost:5173'
    Read-Host 'Entree pour revenir a mysql' | Out-Null
}
finally {
    # Reussite, erreur ou Ctrl+C : la pile revient a son profil habituel.
    # Pas de Start-Catalogue ni de throw ici : une seconde erreur
    # cacherait la premiere, celle qui explique l'echec.
    Write-Host 'Retour au profil mysql.'
    $env:SPRING_PROFILES_ACTIVE = 'mysql'
    docker compose up -d
    if ($LASTEXITCODE -ne 0) {
        Write-Warning 'Retour a mysql impossible. Lancer : docker compose up -d'
    }
}