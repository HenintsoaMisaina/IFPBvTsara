#!/usr/bin/env bash
# deploy.sh : compile le projet, arrête Tomcat, déploie l'appli, redémarre Tomcat.

# -e : arrêt à la première erreur / -u : variable non définie = erreur
# -o pipefail : une erreur dans un pipe fait échouer toute la commande
set -euo pipefail


APP_NAME="IFPBvTsara"
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_DIR="$PROJECT_DIR/build"
TOMCAT_WEBAPPS="/home/misaina/Documents/tomcat/Apache-Tomcat-9.0.118/apache-tomcat-9.0.118/webapps"
TOMCAT_HOME="$(dirname "$TOMCAT_WEBAPPS")"
APP_DIR="$TOMCAT_WEBAPPS/$APP_NAME"

cd "$PROJECT_DIR"

command -v javac >/dev/null || { echo "javac introuvable : installe un JDK"; exit 1; }
chmod +x "$TOMCAT_HOME"/bin/*.sh


echo "==> [1/4] Compilation"
rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR/classes"


mapfile -t SOURCES < <(find src/main/java -name '*.java')
if [ "${#SOURCES[@]}" -eq 0 ]; then
    echo "Aucun fichier .java trouvé"
    exit 1
fi

javac -encoding UTF-8 \
    -cp "lib/*:$TOMCAT_HOME/lib/servlet-api.jar" \
    -d "$BUILD_DIR/classes" \
    "${SOURCES[@]}"

echo "==> [2/4] Arrêt de Tomcat"

TOMCAT_PATTERN="catalina.home=$TOMCAT_HOME"

if pgrep -f "$TOMCAT_PATTERN" >/dev/null; then
    "$TOMCAT_HOME/bin/shutdown.sh" >/dev/null
    # Attend jusqu'à 15 s que le processus disparaisse
    for _ in $(seq 1 15); do
        pgrep -f "$TOMCAT_PATTERN" >/dev/null || break
        sleep 1
    done
    # S'il tourne encore, on le tue de force
    if pgrep -f "$TOMCAT_PATTERN" >/dev/null; then
        echo "    Tomcat ne s'arrête pas, arrêt forcé"
        pkill -9 -f "$TOMCAT_PATTERN"
    fi
else
    echo "    Tomcat n'était pas lancé"
fi

echo "==> [3/4] Déploiement dans $APP_DIR"

# Supprime l'ancien WAR et l'ancien dossier : sinon Tomcat peut ré-extraire le vieux WAR
# ou garder des fichiers périmés
rm -rf "$TOMCAT_WEBAPPS/$APP_NAME.war" "$APP_DIR"

mkdir -p "$APP_DIR/WEB-INF/classes" "$APP_DIR/WEB-INF/lib"

cp -r "$BUILD_DIR/classes/." "$APP_DIR/WEB-INF/classes/"
cp lib/*.jar "$APP_DIR/WEB-INF/lib/"
rm -f "$APP_DIR/WEB-INF/lib/servlet-api.jar"     # Tomcat le fournit déjà : ne pas le mettre dans WEB-INF/lib
cp -r src/main/webapp/. "$APP_DIR/"              # JSP + WEB-INF/web.xml
rm -rf "$APP_DIR/WEB-INF/.vscode"                # inutile en prod

echo "==> [4/4] Démarrage de Tomcat"
"$TOMCAT_HOME/bin/startup.sh"

echo

echo "Logs          : tail -f \"$TOMCAT_HOME/logs/catalina.out\""



#compilation dans terminal :
# javac -cp "lib/*" -d build/classes $(find src/main/java -name '*.java')