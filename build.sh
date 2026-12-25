#!/bin/bash
cd "$(dirname "$0")"

echo "🔨 Очистка..."
rm -rf out
rm -f lab.jar
mkdir -p out

echo "🔨 Компиляция..."
find src -name "*.java" > sources.txt
javac -d out @sources.txt

if [ $? -ne 0 ]; then
    echo "❌ Ошибка компиляции"
    rm -f sources.txt
    exit 1
fi

echo "✅ Компиляция успешна"

echo "📦 Создание манифеста..."
echo "Main-Class: presentation.AppLauncher" > manifest.txt

echo "📦 Упаковка в JAR..."
jar cfm lab.jar manifest.txt -C out .

rm -f manifest.txt sources.txt

xattr -d com.apple.quarantine lab.jar 2>/dev/null

echo "✅ Готово! Файл: lab.jar"
echo "Запуск GUI: java -jar lab.jar"
echo "Запуск CLI: java -jar lab.jar --cli"
