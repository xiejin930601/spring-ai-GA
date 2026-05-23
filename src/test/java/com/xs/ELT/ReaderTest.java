package com.xs.ELT;

import com.xs.config.ChineseRegexTextSplitter;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;

import java.util.List;

@SpringBootTest
public class ReaderTest {

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    ChatModel chatModel;

    @Test
    public void testTXTReader(@Value("classpath:rule.txt")Resource resource) {
//        TextReader textReader = new TextReader(resource);
////        TokenTextSplitter splitter = TokenTextSplitter.builder()
////                .withChunkSize(200)         // 每个块最大 300 tokens
////                .withMinChunkSizeChars(50)  // 最小字符数 50
////                .withMaxNumChunks(100)      // 最大分块数
////                .withKeepSeparator(true)    // 保留分隔符
////                .build();
//
//        ChineseRegexTextSplitter splitter = new ChineseRegexTextSplitter(200);
//        List<Document> documents = splitter.split(textReader.read());
//        vectorStore.add(documents);

        List<Document> documents1 = vectorStore.similaritySearch(SearchRequest.builder().query("退票规则").topK(10).build());
        documents1.forEach(document -> {
            System.out.println(document.getText());
            System.out.println(document.getScore());});

//        ChatClient chatClient = ChatClient.builder(chatModel).build();
//
//        String content1 = chatClient
//                .prompt()
//                .user("退票需要多少费用").advisors(
//                        SimpleLoggerAdvisor.builder().build(),
//                        QuestionAnswerAdvisor.builder(vectorStore).searchRequest(
//                                SearchRequest.builder().topK(2).build()
//                        ).build()
//                )
//                .call().content();
//        System.out.println(content1);
    }

}
