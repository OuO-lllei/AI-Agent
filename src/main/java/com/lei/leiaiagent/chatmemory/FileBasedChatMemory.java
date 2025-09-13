package com.lei.leiaiagent.chatmemory;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import org.objenesis.strategy.StdInstantiatorStrategy;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileBasedChatMemory implements ChatMemory {
    // 1. 实现 SpringAI 的 ChatMemory 接口, 重写四个方法

    // 2 . 定义存储路径
    private final String BASE_DIR;

    // 3. 定义一个 Kryo 常量
    private static final Kryo kryo = new Kryo();

    // 4. 用静态代码块, 在类初始化的时候, 指定 Kryo 的生成策略(实现动态注册要序列化的类)
    static {
        // 不需要手动注册
        kryo.setRegistrationRequired(false);

        // 设置实例化策略
        kryo.setInstantiatorStrategy(new StdInstantiatorStrategy());
        
        // cursor:设置引用处理，避免循环引用问题
        kryo.setReferences(true);
        
        // cursor: 设置自动重置，提高性能
        kryo.setAutoReset(true);
    }

    // 5. 构造函数, 在构造对象时, 指定保存目录
    public FileBasedChatMemory(String dir){
        this.BASE_DIR = dir;
        // 创建文件对象
        File baseDir = new File(dir);
        if(!baseDir.exists()){
            // 如果目录不存在，则创建该目录（包括多级目录 dirs 加 s）
            baseDir.mkdirs();
        }
    }

    /**
     * 6. 获取读取会话的文件, 方便后续实现增删查接口, 每个会话文件单独保存
     * @param conversationId
     * @return
     */
    private File getConversationFile(String conversationId) {
        return new File(BASE_DIR, conversationId + ".kryo");
    }

    /**
     * 7. 获取或创建会话列表, 将文件中的聊天会话数据, 反序列化成会话列表对象
     * @param conversationId
     * @return
     */
    private List<Message> getOrCreateConversation(String conversationId) {
        File file = getConversationFile(conversationId);
        List<Message> messages = new ArrayList<>();
        if (file.exists()) {
            try (Input input = new Input(new FileInputStream(file))) {
                messages = kryo.readObject(input, ArrayList.class);
            } catch (Exception e) {
                // cursor: 如果反序列化失败，删除损坏的文件并返回空列表
                System.err.println("Failed to deserialize conversation " + conversationId + ": " + e.getMessage());
                file.delete();
            }
        }
        return messages;
    }

    /**
     * 8. 将聊天会话数据序列化并保存到文件中
     * @param conversationId
     * @param messages
     */
    private void saveConversation(String conversationId, List<Message> messages) {
        // 根据 conversationId 生成对应的文件路径, 文件格式为：{BASE_DIR}/{conversationId}.kryo
        File file = getConversationFile(conversationId);

        try (Output output = new Output(new FileOutputStream(file))) {
            // 使用 try-with-resources 语法，确保资源自动关闭
            // 创建 FileOutputStream 写入文件

            kryo.writeObject(output, messages);
            // 用 Kryo 序列化库将 List<Message> 对象序列化为二进制数据
            // 将序列化后的数据写入文件
        } catch (Exception e) {
            System.err.println("Failed to serialize conversation " + conversationId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 9. 上述 6,7,8 三个代码可以使用 AI 生成, 可以复制 InMemoryChatMemory 的代码, 并告诉 AI 要生成基于 kryo 的文件读写
    // 我们只需要知道实现过程即可

    /**
     * 保存一条消息
     * @param conversationId
     * @param message
     */
    @Override
    public void add(String conversationId, Message message) {
        // 直接将这条消息转换为列表, 再存储到新创建的文件中
        saveConversation(conversationId, List.of(message));
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        // 读取文件中的对话, 并转换为消息列表
        List<Message> messageList = getOrCreateConversation(conversationId);

        // 向消息列表中新增加一个对话
        messageList.addAll(messages);

        // 将更新好的消息列表重新存储到文件中
        saveConversation(conversationId, messageList);
    }

    @Override
    public List<Message> get(String conversationId, int lastN) {
        // 重文件中读取对话消息列表
        List<Message> messageList = getOrCreateConversation(conversationId);

        // 从消息列表中读取倒数 N 条对话记录
        return messageList.stream()
                .skip(Math.max(0, messageList.size() - lastN)) // 跳过前面不需要读取的消息
                .toList();
    }

    @Override
    public void clear(String conversationId) {
        // 根据会话 ID 获取文件路径
        File file = getConversationFile(conversationId);
        // 将文件路径删除
        if(file.exists()){
            file.delete();
        }
    }
}
