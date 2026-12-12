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

# La version est ecrite dans .env, et non passee en variable
# d'environnement : un "docker compose up -d" manuel ulterieur la
# conservera au lieu de revenir silencieusement a l'ancienne.
sed -i "s/^${variable}=.*/${variable}=${version}/" .env

# Seul le service publie est telecharge et recree ; les autres
# conteneurs et le volume mysql-data ne sont pas touches.
docker compose -f docker-compose.prod.yml pull "$conteneur"
docker compose -f docker-compose.prod.yml up -d "$conteneur"

# "up -d" rend la main avant la fin du demarrage de Spring. On attend
# jusqu'a une minute ; en cas d'echec, set -e fait echouer le script,
# donc le job GitHub. Limite : la sonde est servie par
# recommendation-service, elle ne prouve pas le redemarrage de catalog.
curl --fail --silent --show-error --retry 12 --retry-delay 5 --retry-all-errors \
  http://localhost/actuator/health
echo
echo "$conteneur deploye en version $version"