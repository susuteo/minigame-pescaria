#!/bin/bash

echo "==== Minigame Pescaria ===="
echo ""

# Compilar
echo "Compilando..."
javac *.java

if [ $? -eq 0 ]; then
    echo "Iniciando..."
    echo ""
    java FishingGame
else
    echo "Erro na compilação!"
    echo "Verifique se o JDK está instalado corretamente."
    exit 1
fi