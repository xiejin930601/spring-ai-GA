package com.xs.config;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TextSplitter;
import java.util.ArrayList;
import java.util.List;

public class ChineseRegexTextSplitter extends TextSplitter {
    private final int chunkSize; // 每个分块的目标字符数

    public ChineseRegexTextSplitter(int chunkSize) {
        this.chunkSize = chunkSize;
    }

    @Override
    protected List<String> splitText(String text) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return chunks;
        }

        // 核心：利用正则表达式在中文句号、问号、感叹号以及英文标点和换行处切分，并保留分隔符
        // (?<=...) 是正则的“正向后顾”，表示匹配这些符号后面的位置
        String[] sentences = text.split("(?<=[。！？.!?])");

        StringBuilder currentChunk = new StringBuilder();

        for (String sentence : sentences) {
            if (sentence.trim().isEmpty()) continue;

            // 如果当前块加上新句子不超过最大大小，就继续追加
            if (currentChunk.length() + sentence.length() <= chunkSize) {
                currentChunk.append(sentence);
            } else {
                // 超过大小限制，先保存当前完整的块
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString());
                }
                // 将当前句子作为新块的开始
                currentChunk = new StringBuilder(sentence);
            }
        }
        // 别忘了添加最后一个块
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString());
        }
        return chunks;
    }
}
