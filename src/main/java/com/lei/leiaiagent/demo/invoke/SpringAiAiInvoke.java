package com.lei.leiaiagent.demo.invoke;


import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// 取消注释即可在 SpringBoot 项目启动时执行
@Component
public class SpringAiAiInvoke implements CommandLineRunner {


    @Resource
    private ChatModel dashscopeChatModel;
    // 引入 springframework 的对话模型 bean
    // 注意, @Resource 注入优先考虑 bean 的名称、再其次是类型
    // 所以这个 bean 的名称一定要是 dashscopeChatModel, 表示引入的 bean 为灵积大模型

    @Override
    public void run(String... args) throws Exception {
        AssistantMessage output = dashscopeChatModel.call(new Prompt("你好，我是小雷，正在学习如何通过 spring ai 调用大模型!"))
                .getResult()
                .getOutput();
        System.out.println(output.getText());
    }
}