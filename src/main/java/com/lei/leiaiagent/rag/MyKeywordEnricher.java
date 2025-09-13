package com.lei.leiaiagent.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.KeywordMetadataEnricher;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MyKeywordEnricher {

    // 2. 引入阿里云灵积大模型
    @Resource
    private ChatModel dashscopeChatModel;

    /**
     * 基于 AI 的文档元信息增强器 (为文档补充元信息)
     * @param documents
     * @return
     */
    public List<Document> enrichDocument(List<Document> documents){
        // 1. 实例一个元信息增强器, 参数是 chatmodel 、生成的元信息数量
        KeywordMetadataEnricher keywordMetadataEnricher = new KeywordMetadataEnricher(dashscopeChatModel, 5);

        // 3. 将生成的元信息, 应用到传入的文档列表参数, 并返回文档列表
        return keywordMetadataEnricher.apply(documents);
    }
}
