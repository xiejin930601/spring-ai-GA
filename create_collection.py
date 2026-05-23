import chromadb

# 连接到本地 ChromaDB
client = chromadb.HttpClient(host="localhost", port=8000)

# 创建集合（如果已存在则不会报错）
collection_name = "my_collection"
try:
    collection = client.get_collection(name=collection_name)
    print(f"集合 '{collection_name}' 已存在。")
except Exception:
    collection = client.create_collection(name=collection_name)
    print(f"集合 '{collection_name}' 创建成功！")
