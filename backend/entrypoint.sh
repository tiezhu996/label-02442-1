#!/bin/bash

MODE=${1:-web}

case "$MODE" in
    web)
        echo "=========================================="
        echo "  启动模式: Web 服务"
        echo "  API 地址: http://localhost:8080/api"
        echo "=========================================="
        exec java -jar app.jar
        ;;
    console)
        echo "=========================================="
        echo "  启动模式: 控制台交互"
        echo "=========================================="
        exec java -jar app.jar --spring.profiles.active=console
        ;;
    *)
        echo "用法: $0 {web|console}"
        echo "  web     - 启动 Web 服务 (默认)"
        echo "  console - 启动控制台交互模式"
        exit 1
        ;;
esac
