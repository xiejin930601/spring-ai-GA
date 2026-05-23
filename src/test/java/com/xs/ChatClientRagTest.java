package com.xs;

import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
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
public class ChatClientRagTest {

    @Autowired
    private VectorStore vectorStore;

    @BeforeEach
    public void init() {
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
        vectorStore.add(List.of(do1, doc2));

    }

    @Test
    public void testRag(@Autowired DashScopeEmbeddingModel embeddingModel,@Autowired ChatModel chatModel){
        ChatClient chatClient = ChatClient.builder(chatModel).build();
//        String content = chatClient.prompt().user("取消预定需要多少费用").call().content();
//        System.out.println(content);

        String content1 = chatClient
                .prompt()
                .user("取消预定需要多少费用").advisors(
                        SimpleLoggerAdvisor.builder().build(),
                        QuestionAnswerAdvisor.builder(vectorStore).searchRequest(
                                SearchRequest.builder().topK(2).build()
                        ).build()
                )
                .call().content();
        System.out.println(content1);
    }


    @TestConfiguration
    static class TestConfig{
        @Bean
        @Primary
        public ChatModel chatModel(DeepSeekApi deepSeekApi) {
            return DeepSeekChatModel.builder().deepSeekApi(deepSeekApi).build();
        }

        @Bean
        public DeepSeekApi deepSeekApi() {
            return DeepSeekApi.builder().apiKey("sk-104224f5fac14898acb08253d776d117")
                    .baseUrl("https://api.deepseek.com/v1").build();
        }
    }
}
