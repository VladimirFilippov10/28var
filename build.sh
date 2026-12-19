#!/bin/bash
cd "$(dirname "$0")"

# Очистка
rm -rf out
rm -f lab.jar
mkdir -p out

# Компиляция
echo "🔨 Компиляция..."
javac -d out *.java

if [ $? -ne 0 ]; then
    echo "❌ Ошибка компиляции"
    exit 1
fi

echo "✅ Компиляция успешна"

# Создание манифеста
echo "Main-Class: Main" > manifest.txt
echo "Class-Path: ." >> manifest.txt

# Упаковка в JAR
echo "📦 Создание lab.jar..."
jar cfm lab.jar manifest.txt -C out .

# Очистка временных файлов
rm -f manifest.txt

echo "✅ Готово! Файл: lab.jar"
echo ""
echo "Запуск: java -jar lab.jar"
