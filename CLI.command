#!/bin/bash
cd "$(dirname "$0")"

if [ ! -f lab.jar ]; then
    echo "Файл lab.jar не найден. Сначала запустите build.sh"
    read -p "Нажмите Enter для выхода..."
    exit 1
fi

java -jar lab.jar --cli
read -p "Нажмите Enter для выхода..."
