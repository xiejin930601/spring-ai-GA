#!/bin/bash
# diagnose_chroma.sh - ChromaDB 连接问题诊断脚本

echo "========================================="
echo "ChromaDB 连接问题诊断"
echo "========================================="

# 1. 检查 ChromaDB 进程
echo -e "\n1. 检查 ChromaDB 进程..."
CHROMA_PID=$(pgrep -f "chroma run" | head -1)
if [ -z "$CHROMA_PID" ]; then
    echo "❌ ChromaDB 未运行"
    echo "   启动命令: chroma run --path ./chroma_data --port 8000 &"
else
    echo "✅ ChromaDB 正在运行 (PID: $CHROMA_PID)"
fi

# 2. 检查端口占用
echo -e "\n2. 检查端口 8000..."
PORT_8000=$(lsof -i :8000 | grep LISTEN)
if [ -z "$PORT_8000" ]; then
    echo "❌ 端口 8000 未被监听"
else
    echo "✅ 端口 8000 正在监听"
    echo "   $PORT_8000"
fi

# 3. 测试 ChromaDB API
echo -e "\n3. 测试 ChromaDB API..."
HEARTBEAT=$(curl -s --max-time 5 http://localhost:8000/api/v1/heartbeat 2>&1)
if [[ $? -eq 0 ]] && [[ ! "$HEARTBEAT" =~ "error" ]]; then
    echo "✅ ChromaDB API 正常"
    echo "   响应: $HEARTBEAT"
else
    echo "❌ ChromaDB API 无响应"
    echo "   错误: $HEARTBEAT"
fi

# 4. 检查集合
echo -e "\n4. 检查现有集合..."
COLLECTIONS=$(curl -s --max-time 5 http://localhost:8000/api/v1/collections 2>&1)
if [[ $? -eq 0 ]]; then
    echo "✅ 成功获取集合列表"
    echo "   $COLLECTIONS" | python3 -m json.tool 2>/dev/null || echo "   $COLLECTIONS"
else
    echo "❌ 无法获取集合列表"
fi

# 5. 检查 chroma_data 目录
echo -e "\n5. 检查数据目录..."
if [ -d "./chroma_data" ]; then
    echo "✅ chroma_data 目录存在"
    ls -lh ./chroma_data/
else
    echo "❌ chroma_data 目录不存在"
fi

# 6. 检查 Python 和 ChromaDB 版本
echo -e "\n6. 检查 ChromaDB 版本..."
if command -v python3 &> /dev/null; then
    CHROMA_VERSION=$(python3 -c "import chromadb; print(chromadb.__version__)" 2>&1)
    if [[ $? -eq 0 ]]; then
        echo "✅ ChromaDB 版本: $CHROMA_VERSION"
    else
        echo "❌ 无法获取 ChromaDB 版本"
        echo "   错误: $CHROMA_VERSION"
    fi
else
    echo "❌ Python3 未安装"
fi

# 7. 检查代理（如果使用）
echo -e "\n7. 检查代理服务器（端口 8001）..."
PROXY_PID=$(pgrep -f "chroma_proxy.py" | head -1)
if [ -z "$PROXY_PID" ]; then
    echo "⚠️  代理服务器未运行（如果不使用代理可忽略）"
else
    echo "✅ 代理服务器正在运行 (PID: $PROXY_PID)"
fi

echo -e "\n========================================="
echo "诊断完成"
echo "========================================="
echo ""
echo "建议操作："
echo "1. 如果 ChromaDB 未运行，执行:"
echo "   chroma run --path ./chroma_data --port 8000 &"
echo ""
echo "2. 如果 API 无响应，重启 ChromaDB:"
echo "   pkill -f chroma"
echo "   chroma run --path ./chroma_data --port 8000 &"
echo ""
echo "3. 如果仍有问题，删除数据目录重新开始:"
echo "   rm -rf chroma_data"
echo "   mkdir chroma_data"
echo "   chroma run --path ./chroma_data --port 8000 &"
