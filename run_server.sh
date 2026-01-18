#!/bin/bash
# Este script compila e executa a GUI do ScreenServer.

mkdir -p out

echo "Compilando arquivos do servidor..."

# Encontre todos os arquivos .java no diretório src
find src -name "*.java" > sources.txt

# Compile todos os arquivos .java encontrados
javac -d out @sources.txt

if [ $? -ne 0 ]; then
  echo "A compilação falhou. Por favor, verifique os erros."
  rm sources.txt
  exit 1
fi

rm sources.txt

echo "Iniciando a GUI do servidor..."
java -cp out com.example.demo.ScreenServerGUI
