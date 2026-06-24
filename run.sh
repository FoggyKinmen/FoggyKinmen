#!/usr/bin/env bash
# 霧中的金門 — Server 啟動腳本
set -e
SRC=src OUT=out
echo "編譯中..."
mkdir -p "$OUT"
find "$SRC" -name "*.java" > _src.txt
javac -encoding UTF-8 -d "$OUT" @_src.txt
rm _src.txt
cp client.html "$OUT/"
cp -r resources "$OUT/" 2>/dev/null || true
echo "啟動 Server..."
echo ""
# Usage: ./run.sh [port] [--silent]
# 預設 port: 8766 (HTTP + WebSocket 共用同一 port)
cd "$OUT"
java -cp . jinmen.Main "$@"
