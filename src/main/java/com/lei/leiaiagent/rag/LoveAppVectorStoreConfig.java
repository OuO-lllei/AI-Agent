package com.lei.leiaiagent.rag;


import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 恋爱大师向量数据库配置 (初始化基于内存的向量数据库 bean)
 */
@Configuration
public class LoveAppVectorStoreConfig {

    // 1. 引入自定义的文档加载器
    @Resource
    private LoveAppDocumentLoader loveAppDocumentLoader;

    @Resource
    private MyTokenTextSplitter myTokenTextSplitter;

    @Resource
    private MyKeywordEnricher myKeywordEnricher;


    /**
     * 2. 引入 VectorStore 类型的 bean, 便于后续实现 VectorStore 内的接口, 将文档转为向量
     * 3. 将文档转为向量, 需要调用 Embedding 模型, Spring AI 、阿里云都提供了该模型的注入, 这里使用 Spring AI 的
     */
    @Bean
    VectorStore loveAppVectorStore(EmbeddingModel dashscopeEmbeddingModel){
        // 4. 参数的 dashscopeEmbeddingModel 是 spring ai 里根据名称注入的 bean, 点击该方法左侧的绿点即可 cv

        // 5. 初始化一个简易的、基于内存的 VectorStore 向量存储(内置 embedding 模型)
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel).build();

        // 6. 加载文档
        List<Document> documentList = loveAppDocumentLoader.loadMarkdowns();

        // 7. 将加载的文档, 使用智能切词器切分, 得到一个新的文档
        // List<Document> splitDocument = myTokenTextSplitter.splitCustomized(documentList);

        // 9. 使用元信息增强器(基于 AI 生成文档元信息), 为文档列表的每个文档生成并应用元信息
        List<Document> enrichedDocument = myKeywordEnricher.enrichDocument(documentList);

        // 8. 将文档转为向量, 并存入向量数据库中
        // simpleVectorStore.add(documentList);
        // simpleVectorStore.add(splitDocument);
        simpleVectorStore.add(enrichedDocument);

        return simpleVectorStore;
    }
}















