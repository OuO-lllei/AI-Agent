package com.lei.leiaiagent.rag;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

/**
 * 创建自定义的 RAG 检索增强顾问工厂
 */

public class LoveAppRagCustomAdvisorFactory {

    /**
     * 创建自定义的 RAG 检索增强顾问
     * @param vectorStore 指定使用的向量数据库
     * @param status  指定过滤文档的状态标签
     * @return
     */
    public static Advisor createLoveAppRagCustomAdvisor(VectorStore vectorStore, String status){

        // 2. 构造一个过滤表达式, 根据参数指定的状态, 来过滤文档
        Filter.Expression expression = new FilterExpressionBuilder()
                .eq("status", status)
                .build();

        // 1. 使用向量数据库的文档检索器 (使用参数指定向量数据库)
        VectorStoreDocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                // 3. 在文档过滤器指定过滤表达式
                .filterExpression(expression)
                // 4. 指定相似度阈值
                .similarityThreshold(0.5)
                // 5. 返回文档的数量
                .topK(3)
                .build();

        // 6. 构建检索增强顾问
        return RetrievalAugmentationAdvisor.builder()
                // 7. 指定文档检索增强器
                .documentRetriever(documentRetriever)
                // 8. 使用自定义的查询增强器,
                // 没有检索出知识库文档时, 给用户提供自定义的回答
                 .queryAugmenter(LoveAppContextualQueryAugmenterFactory.createInstance())
                .build();
    }
}
