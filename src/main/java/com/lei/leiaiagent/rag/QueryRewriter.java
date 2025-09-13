package com.lei.leiaiagent.rag;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.stereotype.Component;

@Component
public class QueryRewriter {

    // 1. 使用构造函数的方式, 设置查询重写器
    private final QueryTransformer queryTransformer;

    public QueryRewriter(ChatModel dashscopeChatModel){
        ChatClient.Builder builder = ChatClient.builder(dashscopeChatModel);

        // 2. 参考官方文档, 构造查询重写转换器
        queryTransformer = RewriteQueryTransformer.builder()
                .chatClientBuilder(builder)
                .build();
    }

    /**
     * 执行查询重写
     * @param prompt
     * @return
     */
    public String doQueryRewrite(String prompt){
        // 3. 定义一个查询对象, 便于后续查询重写器转换
        Query query = new Query(prompt);

        // 4. 执行查询重写
        Query transformQuery = queryTransformer.transform(query);

        // 5. 输出重写后的查询
        return transformQuery.text();
    }
}
