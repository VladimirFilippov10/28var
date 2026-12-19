cat << 'EOF' > Run.command
#!/bin/bash
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
find . -name "*.java" > sources.txt
javac -d out @sources.txt
if [ $? -ne 0 ]; then
    echo "ОШИБКА КОМПИЛЯЦИИ"
    read -p "Нажмите Enter..."
    exit 1
fi
echo "=== Main ==="
java -cp out Main
echo ""
echo "=== StreamDemo ==="
java -cp out StreamDemo
echo ""
read -p "Нажмите Enter для выхода..."
EOF
chmod +x Run.command