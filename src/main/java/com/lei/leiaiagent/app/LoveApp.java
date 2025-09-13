package com.lei.leiaiagent.app;

import com.lei.leiaiagent.advisor.MyLoggerAdvisor;
import com.lei.leiaiagent.chatmemory.FileBasedChatMemory;
import com.lei.leiaiagent.rag.LoveAppRagCustomAdvisorFactory;
import com.lei.leiaiagent.rag.QueryRewriter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

// 1. 添加配置注解
@Component
@Slf4j
public class LoveApp {

    // 2. 初始化客户端
    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";

    /**
     * 初始化 ChatClient 客户端
     *
     * @param dashscopeChatModel 3. 使用 spring ai starter 依赖为我们注入的 bean, 名称为 dashscopeChatModel
     */
    public LoveApp(ChatModel dashscopeChatModel) {
        // 4. 初始化基于内存的对话记忆, ChatMemory 是 spring ai 包的, 不是 launchain4j
        // ChatMemory chatMemory = new InMemoryChatMemory();

        // 6. 指定临时文件的存储路径
        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
        // System.getProperty("user.dir") 的作用是获取当前工作目录的绝对路径

        // 7. 指定存储组件, 将基于内存存储, 修改为基于自定义的文件存储
        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);

        // 5. 多轮对话客户端 (为全局 final 对象赋值)
        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        new MessageChatMemoryAdvisor(chatMemory),
                        new MyLoggerAdvisor()
                        // new ReReadingAdvisor()
                )
                .build();

    }


    /**
     * 6. AI 基础对话, 支持多轮对话记忆
     *
     * @param message 对话内容
     * @param chatId  对话 id, 用于隔离单个/多个用户的多次会话
     * @return
     */
    public String doChat(String message, String chatId) {
        // 7. 指定 prompt
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .chatResponse();

        // advisors 是官方文档的写法, 两个静态常量直接引入即可
        // param 可以理解为一个 map
        // 第一个 param 表示需要取哪个会话的 id , 作为当前对话的上下文
        // 第二个 param 表示需要取历史消息的条数

        // 8. 调用大模型发送多轮会话后, 解析多轮会话的结果
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    record LoveReport(String title, List<String> suggestions) {
    }

    public LoveReport doChatWithReport(String message, String chatId) {
        LoveReport loveReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成恋爱结果，标题为{用户名}的恋爱报告，内容为建议列表")
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .entity(LoveReport.class);
        log.info("loveReport: {}", loveReport);
        return loveReport;
    }

    /**
     * AI 恋爱知识库问答功能
     */


    @Resource
    private Advisor loveAppRagCloudAdvisor;

    // @Resource
    private VectorStore pgVectorVectorStore;

    // 1. 引入恋爱大师向量数据库 bean(名称要拼对), 点击左边小绿点可以跳转到刚刚自定义的 bean
    @Resource
    private VectorStore loveAppVectorStore;

    // 6. 引入查询重写器 bean
    @Resource
    private QueryRewriter queryRewriter;

    /**
     * 2. 和本地 Rag 知识库进行对话
     */
    public String doChatWithRag(String message, String chatId) {

        // 7. 改写用户提示词
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);

        ChatResponse chatResponse = chatClient.prompt()
                // 8. 使用改写后的提示词查询
                .user(rewrittenMessage)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                // 4. 开启日志, 便于观察效果
                .advisors(new MyLoggerAdvisor())
                // 5. 应用 Rag 知识库问答
                //  应用 RAG 检索增强服务 (默认实现)
                .advisors(new QuestionAnswerAdvisor(loveAppVectorStore))
                // 应用 RAG 检索增强服务 (基于云知识库服务)
                // .advisors(loveAppRagCloudAdvisor)
                // 应用 RAG 检索增强服务 (基于 pgVector 向量存储)
                //.advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
                // 应用自定义的 RAG 检索增强服务 (文档过滤检索 + 上下文增强)
//                .advisors(
//                        LoveAppRagCustomAdvisorFactory.createLoveAppRagCustomAdvisor(
//                                loveAppVectorStore, "单身"
//                        )
//                )
                .call()
                .chatResponse();

        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    // AI 调用工具的能力
    @Resource
    private ToolCallback[] allTools;

    /**
     * AI 恋爱报告功能 (支持调用工具)
     */
    public String doChatWithTools(String message, String chatId) {
        ChatResponse response = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                .tools(allTools)
                .call()
                .chatResponse();
        String content = response.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    @Resource
    private ToolCallbackProvider toolCallbackProvider;

    public String doChatWithMcp(String message, String chatId) {
        
        ChatResponse response = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                .tools(toolCallbackProvider)
                .call()
                .chatResponse();
        String content = response.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }
}

















