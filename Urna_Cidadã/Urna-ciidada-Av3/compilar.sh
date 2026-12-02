#!/bin/sh
# Requer JDK 17+ (javac). Uso: ./compilar.sh && ./executar.sh
# Para rodar também os testes, use o Maven: mvn clean package
set -e
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java')
echo "Compilado em ./out"
