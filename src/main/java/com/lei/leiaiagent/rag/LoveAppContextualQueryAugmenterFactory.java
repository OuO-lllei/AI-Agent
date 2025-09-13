package com.lei.leiaiagent.rag;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;

/**
 * 创建上下文查询增强器的工厂
 */
public class LoveAppContextualQueryAugmenterFactory {

    public static ContextualQueryAugmenter createInstance(){

        // 1. 定义提示词模板, 当检索不到用户提示词相关的文档, 输出该提示词
        PromptTemplate emptyContextPromptTemplate = new PromptTemplate("""
                你应该输出下面的内容：
                抱歉，我只能回答恋爱相关的问题，别的没办法帮到您哦，
                有问题可以联系客服 
                """);

        return ContextualQueryAugmenter.builder()
                // 不允许空上下文
                .allowEmptyContext(false)
                // 如果上下文为空了, 就设置我们自己的空提示词模板
                .emptyContextPromptTemplate(emptyContextPromptTemplate)
                .build();
    }
}
