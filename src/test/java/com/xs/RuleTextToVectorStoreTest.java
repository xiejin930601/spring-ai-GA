package com.xs;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import java.util.List;

/**
 * 将 rule.txt 文件中的文本进行 ETL 处理并存储到 ChromaDB
 * ETL = Extract(提取) + Transform(转换/分块) + Load(加载/存储)
 */
@SpringBootTest
public class RuleTextToVectorStoreTest {

    @Autowired
    private VectorStore vectorStore;

    @Test
    public void testProcessAndStoreRuleText() {
        System.out.println("=== 开始处理 rule.txt 文件 ===\n");

        try {
            // ==================== 1. Extract（提取）====================
            System.out.println("步骤 1: 读取 rule.txt 文件...");
            TextReader textReader = new TextReader(new ClassPathResource("rule.txt"));
            
            // 添加自定义元数据
            textReader.getCustomMetadata().put("source", "rule.txt");
            textReader.getCustomMetadata().put("type", "高铁规则文档");
            
            List<Document> documents = textReader.read();
            System.out.println("   ✅ 读取成功");
            System.out.println("   文档数量: " + documents.size());
            System.out.println("   文档总长度: " + documents.get(0).getText().length() + " 字符");
            System.out.println("   前100字符: " + documents.get(0).getText().substring(0, Math.min(100, documents.get(0).getText().length())) + "...\n");

            // ==================== 2. Transform（转换/分块）====================
            System.out.println("步骤 2: 文本分块处理...");
            
            // 创建文本分割器
            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .withChunkSize(300)         // 每个块最大 300 tokens
                    .withMinChunkSizeChars(50)  // 最小字符数 50
                    .withMaxNumChunks(100)      // 最大分块数
                    .withKeepSeparator(true)    // 保留分隔符
                    .build();
            
            // 执行分块
            List<Document> chunks = splitter.apply(documents);
            System.out.println("   ✅ 分块成功");
            System.out.println("   分块数量: " + chunks.size());
            
            // 显示每个块的详细信息
            for (int i = 0; i < chunks.size(); i++) {
                Document chunk = chunks.get(i);
                String preview = chunk.getText().length() > 80 ? 
                    chunk.getText().substring(0, 80) + "..." : 
                    chunk.getText();
                System.out.println("   块 " + (i+1) + ": " + preview.length() + " 字符 - " + preview);
            }
            System.out.println();

            // ==================== 3. Load（加载/存储）====================
            System.out.println("步骤 3: 向量化并存储到 ChromaDB...");
            
            // 添加到向量库（会自动调用 EmbeddingModel 生成向量）
            vectorStore.add(chunks);
            
            System.out.println("   ✅ 存储成功");
            System.out.println("   已存储 " + chunks.size() + " 个文档块到 ChromaDB\n");

            // ==================== 4. 验证存储结果 ====================
            System.out.println("步骤 4: 验证存储结果...");
            Thread.sleep(1000); // 等待索引完成
            
            // 测试搜索
            String[] testQueries = {"改签规则", "退票费", "开车前48小时", "购票渠道"};
            
            for (String query : testQueries) {
                System.out.println("\n   查询: \"" + query + "\"");
                List<Document> results = vectorStore.similaritySearch(
                    org.springframework.ai.vectorstore.SearchRequest.builder()
                        .query(query)
                        .topK(2)
                        .build()
                );
                
                System.out.println("   找到 " + results.size() + " 条结果:");
                for (Document result : results) {
                    String textPreview = result.getText().length() > 60 ? 
                        result.getText().substring(0, 60) + "..." : 
                        result.getText();
                    System.out.println("     - 分数: " + String.format("%.4f", result.getScore()) + 
                                     " | 内容: " + textPreview);
                }
            }
            
            System.out.println("\n=== 处理完成 ===");
            System.out.println("✅ rule.txt 文件已成功向量化并存储到 ChromaDB");
            
        } catch (Exception e) {
            System.err.println("\n❌ 处理失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("ETL 处理失败", e);
        }
    }
}
