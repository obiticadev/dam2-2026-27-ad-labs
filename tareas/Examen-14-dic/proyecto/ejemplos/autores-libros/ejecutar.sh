#!/usr/bin/env bash
# Uso: bash ejecutar.sh [Clase] [argumentos]
#   bash ejecutar.sh                       -> programas.Main
#   bash ejecutar.sh Ejercicio1            -> programas.Ejercicio1
#   bash ejecutar.sh PrepararBase          -> herramientas.PrepararBase
#   bash ejecutar.sh PrepararBase --recrear
# Compila con javac (sin Maven) y ejecuta desde la carpeta del proyecto.
set -euo pipefail
cd "$(dirname "$0")"

if [ -x jdk/bin/javac ]; then
    JBIN="jdk/bin/"
elif [ -x ../../jdk/bin/javac ]; then
    JBIN="../../jdk/bin/"
elif [ -n "${JAVA_HOME:-}" ]; then
    JBIN="$JAVA_HOME/bin/"
else
    JBIN=""
fi
if ! "${JBIN}javac" -version >/dev/null 2>&1; then
    echo "No se encuentra javac. Instala un JDK 21+, define JAVA_HOME o copia un JDK en la carpeta jdk/ del proyecto." >&2
    exit 1
fi

# Los ejemplos usan las bibliotecas (y el JDK) del proyecto principal, dos carpetas arriba.
if [ -d lib ]; then
    LIB="lib"
elif [ -d ../../lib ]; then
    LIB="../../lib"
else
    echo "No se encuentra la carpeta lib con las bibliotecas." >&2
    exit 1
fi

case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) SEP=";" ;;
    *) SEP=":" ;;
esac

CLASE="${1:-Main}"
[ $# -gt 0 ] && shift
if [[ "$CLASE" != *.* ]]; then
    if [ -f "src/main/java/herramientas/$CLASE.java" ]; then
        CLASE="herramientas.$CLASE"
    else
        CLASE="programas.$CLASE"
    fi
fi

mkdir -p datos
rm -rf target/classes
mkdir -p target/classes
mapfile -d '' FUENTES < <(find src/main/java -name '*.java' -print0)
"${JBIN}javac" -encoding UTF-8 -proc:none -d target/classes -cp "$LIB/*" "${FUENTES[@]}"
cp -r src/main/resources/. target/classes/

exec "${JBIN}java" -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Djava.util.logging.config.file=src/main/resources/logging.properties \
    -cp "target/classes${SEP}$LIB/*" "$CLASE" "$@"
