#!/bin/bash
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
echo "🔨 Компиляция..."
javac -d out *.java
if [ $? -eq 0 ]; then
    echo "✅ Успешно"
    echo ""
    echo "🚀 Запуск Main..."
    echo "=========================="
    java -cp out Main
    echo ""
    echo "🚀 Запуск StreamDemo..."
    echo "=========================="
    java -cp out StreamDemo
else
    echo "❌ Ошибка компиляции"
    exit 1
fi
