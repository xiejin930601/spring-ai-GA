#!/bin/bash
# quick_clear_chroma.sh - 快速清空 ChromaDB 数据

echo "=========================================="
echo "快速清空 ChromaDB 数据"
echo "=========================================="

# 检查 ChromaDB 是否运行
echo -e "\n1. 检查 ChromaDB 状态..."
HEARTBEAT=$(curl -s --max-time 3 http://localhost:8000/api/v1/heartbeat 2>&1)
if [ $? -ne 0 ]; then
    echo "❌ ChromaDB 未运行"
    exit 1
fi
echo "✅ ChromaDB 正常运行"

# 显示当前集合
echo -e "\n2. 当前集合列表:"
COLLECTIONS=$(curl -s http://localhost:8000/api/v1/collections)
echo "$COLLECTIONS" | python3 -m json.tool 2>/dev/null || echo "$COLLECTIONS"

# 确认删除
echo -e "\n⚠️  警告: 这将永久删除所有数据！"
read -p "继续吗？(yes/no): " CONFIRM
if [ "$CONFIRM" != "yes" ]; then
    echo "❌ 操作已取消"
    exit 0
fi

# 使用 Python 脚本删除
echo -e "\n3. 开始删除..."
python3 clear_chroma_data.py localhost 8000 <<EOF
yes
EOF

echo -e "\n=========================================="
echo "清理完成"
echo "=========================================="
