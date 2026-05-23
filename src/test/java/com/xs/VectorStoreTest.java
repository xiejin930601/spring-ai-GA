package com.xs;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.api.DeepSeekApi;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.util.List;

@SpringBootTest
public class VectorStoreTest {

    @Autowired
    private VectorStore vectorStore;

    @Test
    public void testVectorStore() {
        System.out.println("=== 开始测试向量存储 ===");
        
        try {
            // 1. 创建文档
            System.out.println("1. 创建测试文档...");
            Document do1 = Document.builder()
                    .text("预订航班:" +
                            "通过我们的网站或移动应用程序预订。" +
                            "预订时需要全额付款。" +
                            "确保个人信息(姓名、ID 等)的准确性，因为更正可能会产生 25 美元的费用")
                    .build();
            Document doc2 = Document.builder()
                    .text("取消预订:" +
                            "最晚在航班起飞前 48 小时取消。" +
                            "取消费用:经济舱 75 美元，豪华经济舱50 美元，商务舱 25 美元。" +
                            "退款将在 7个工作日内处理")
                    .build();
            System.out.println("   文档1长度: " + do1.getText().length());
            System.out.println("   文档2长度: " + doc2.getText().length());

            // 2. 添加到向量库
            System.out.println("\n2. 添加文档到向量库...");
            vectorStore.add(List.of(do1, doc2));
            System.out.println("   ✅ 添加成功");

            // 3. 等待一下，确保数据已索引
            Thread.sleep(1000);

            // 4. 搜索验证
            System.out.println("\n3. 搜索验证...");
            
            // 尝试多个查询词
            String[] queries = {"取消预订费用如何收取", "退票费如何收取", "航班", "退款", "预订航班时需要全额付款"};
            
            for (String query : queries) {
                System.out.println("\n   查询: '" + query + "' (长度: " + query.length() + ")");
                SearchRequest searchRequest = SearchRequest.builder()
                        .query(query)
                        .topK(2)
                        .build();
                List<Document> documents = vectorStore.similaritySearch(searchRequest);
                
                System.out.println("   搜索结果数量: " + documents.size());
                if (documents.isEmpty()) {
                    System.out.println("   ⚠️  无结果");
                } else {
                    for (Document document : documents) {
                        String preview = document.getText().length() > 60 ? 
                            document.getText().substring(0, 60) + "..." : 
                            document.getText();
                        System.out.println("   - 内容: " + preview);
                        System.out.println("     相似度分数: " + document.getScore());
                        System.out.println("     文档ID: " + document.getId());
                        
                        // 分数解读
                        double score = document.getScore();
                        if (score >= 0.8) {
                            System.out.println("     ✅ 高度相似");
                        } else if (score >= 0.5) {
                            System.out.println("     👍 中等相似");
                        } else if (score >= 0.3) {
                            System.out.println("     ⚠️  低相似度（正常范围）");
                        } else {
                            System.out.println("     ❌ 极低相似度");
                        }
                    }
                }
            }
            
            // 添加更多测试数据，验证分数是否提升
            System.out.println("\n4. 添加更多测试数据后重新搜索...");
            Document doc3 = Document.builder()
                    .text("改签规则:开车前48小时以上可免费改签。开车前24-48小时改收取5%费用。开车后改签收取40%费用。")
                    .build();
            Document doc4 = Document.builder()
                    .text("退票政策:开车前8天以上免费退票。48-8天收取5%退票费。24-48小时收取10%。不足24小时收取20%。")
                    .build();
            
            vectorStore.add(List.of(doc3, doc4));
            System.out.println("   已添加2条新文档，当前共4条文档");
            Thread.sleep(1000);
            
            // 再次搜索
            System.out.println("\n5. 添加数据后再次搜索'取消预订'...");
            SearchRequest searchRequest2 = SearchRequest.builder()
                    .query("取消预订")
                    .topK(3)
                    .build();
            List<Document> results2 = vectorStore.similaritySearch(searchRequest2);
            System.out.println("   结果数量: " + results2.size());
            for (Document doc : results2) {
                String preview = doc.getText().length() > 50 ? 
                    doc.getText().substring(0, 50) + "..." : doc.getText();
                System.out.println("   - " + preview + " (分数: " + doc.getScore() + ")");
            }
            System.out.println("\n=== 测试完成 ===");
            
        } catch (Exception e) {
            System.err.println("\n❌ 测试失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("向量存储测试失败", e);
        }
    }


}
