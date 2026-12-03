#!/bin/bash
# Compila y ejecuta la Practica 3.
# Uso: ./run.sh            -> demo con los ejemplos del PDF (MyApp)
#      ./run.sh pruebas    -> pruebas automaticas (Pruebas)
set -e
cd "$(dirname "$0")"

rm -rf bin && mkdir -p bin
javac --release 11 -d bin $(find src -name "*.java")

if [ "$1" = "pruebas" ]; then
    java -cp bin ito.ed.clases.Pruebas
else
    java -cp bin ito.ed.clases.MyApp
fi
