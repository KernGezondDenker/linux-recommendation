#!/usr/bin/env bash
# =====================================================================
# Deploiement d'un service sur la VM, appele par la CI (release-please.yml).
#
# Ce script est la SEULE commande que la cle SSH de la CI peut lancer :
# dans ~/.ssh/authorized_keys, la cle est precedee de
#   restrict,command="/usr/local/bin/deployer-linuxreco"
# sshd ignore alors la commande envoyee par la CI et lance ce script, en
# placant la commande d'origine dans SSH_ORIGINAL_COMMAND.
#
# Installation sur la VM (proprietaire root : l'utilisateur ne peut pas
# le modifier) :
#   sudo install -o root -g root -m 755 deployer-linuxreco.sh /usr/local/bin/deployer-linuxreco
#
# Usage, y compris pour un retour arriere manuel sur la VM :
#   SSH_ORIGINAL_COMMAND="catalog 0.2.1" deployer-linuxreco
# =====================================================================
set -euo pipefail

# Attendu : "<service> <version>", rien de plus.
read -r service version reste <<< "${SSH_ORIGINAL_COMMAND:-}"
[[ -z "${reste:-}" ]] || { echo "refuse : trop d'arguments" >&2; exit 1; }

# Liste blanche : seuls les trois services publies peuvent etre deployes.
case "$service" in
  catalog)        variable=CATALOG_VERSION;        conteneur=catalog-service ;;
  recommendation) variable=RECOMMENDATION_VERSION; conteneur=recommendation-service ;;
  web)            variable=WEB_VERSION;            conteneur=web ;;
  *) echo "refuse : service inconnu" >&2; exit 1 ;;
esac

# La version est inseree dans le programme de sed : sans ce controle,
# une valeur comme "1/;e <commande>;s/" executerait une commande shell.
# Chiffres et points uniquement, au format des releases (x.y.z).
[[ "${version:-}" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || { echo "refuse : version invalide" >&2; exit 1; }

cd "$HOME/linuxreco"

# Sans cette verification, sed ne remplacerait rien en silence et
# l'ancienne version resterait en ligne.
grep -q "^${variable}=" .env || { echo "refuse : $variable absent du .env" >&2; exit 1; }

# L'image est telechargee AVANT de modifier .env : si elle est introuvable
# ou si le reseau tombe, set -e arrete le script ici, et .env garde la
# version en ligne. "env" donne la nouvelle version a cette seule commande :
# une variable d'environnement passe avant la valeur du .env.
env "${variable}=${version}" docker compose -f docker-compose.prod.yml pull "$conteneur"

# La version est ecrite dans .env, et non passee en variable
# d'environnement : un "docker compose up -d" manuel ulterieur la
# conservera au lieu de revenir silencieusement a l'ancienne.
sed -i "s/^${variable}=.*/${variable}=${version}/" .env

# Seul le service publie est recree ; les autres conteneurs et le volume
# mysql-data ne sont pas touches.
docker compose -f docker-compose.prod.yml up -d "$conteneur"

# "up -d" rend la main avant la fin du demarrage de Spring. Le catalogue
# met environ 48 secondes a demarrer sur la VM (mesure du 26/12/2026) : on
# reessaie pendant au moins deux minutes par route. Ensuite, set -e fait
# echouer le script, donc le job GitHub.
# --max-time 10 : sans lui, nginx peut garder un essai 60 secondes avant
# de repondre 504, et le job durerait beaucoup trop longtemps.
#
# Deux routes, car chacune ne prouve que son service :
#   /actuator/health   : nginx, puis recommendation-service
#   /api/v1/use-cases  : nginx, puis catalog-service, puis MySQL. Une
#                        migration en echec empeche le catalogue de
#                        demarrer, et nginx repond alors 502.
# Un curl par route : avec deux adresses dans la meme commande, curl ne
# rend que le resultat de la derniere.
for route in /actuator/health /api/v1/use-cases; do
  curl --fail --silent --show-error --output /dev/null \
    --max-time 10 --retry 24 --retry-delay 5 --retry-all-errors \
    "http://localhost${route}"
  echo "OK : ${route}"
done
echo "$conteneur deploye en version $version"
