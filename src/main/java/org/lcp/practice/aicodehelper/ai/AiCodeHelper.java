package org.lcp.practice.aicodehelper.ai;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.lcp.practice.aicodehelper.chatmemory.FileChatMemoryStore;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

@Service
@Slf4j

public class AiCodeHelper {

    @Resource
    private ChatModel qwenChatModel;

    public static final String SYSTEM_MESSAGE = """
            你是编程领域的小助手，帮助用户解答学习和求职面试相关的问题，并给出建议。重点关注4个方向：
            1. 规划清晰的编程学习路线
            2. 提供项目学习建议
            3. 给出程序员求职全流程指南（比如简历优化、投递技巧）
            4. 分享高频面试题和面试技巧
            请用简洁易懂的语言回答，助力用户高效学习与求职。
            
            """;

    /**
     * 聊天方法，接收用户消息并返回AI的回复
     * @param message 用户输入的消息内容
     * @return AI返回的消息文本内容
     */
    public String chat(String message){
        SystemMessage systemMessage = SystemMessage.from(SYSTEM_MESSAGE);
        UserMessage userMessage = UserMessage.from(message);
        ChatResponse chatResponse = qwenChatModel.chat(systemMessage,userMessage);
        AiMessage aiMessage = chatResponse.aiMessage();
        log.info("AI 输出:{}",aiMessage.toString());
        return aiMessage.text();
    }

    public String chatWithMessage(UserMessage userMessage){
        ChatResponse chatResponse = qwenChatModel.chat(userMessage);
        AiMessage aiMessage = chatResponse.aiMessage();
        log.info("AI 输出:{}",aiMessage.toString());
        return aiMessage.text();
    }

    public String chatWithPrompt(String userMessage){
        UserMessage userMessage1 = UserMessage.from(userMessage);
        ChatResponse chatResponse = qwenChatModel.chat(userMessage1);
        AiMessage aiMessage = chatResponse.aiMessage();
        log.info("AI 输出:{}",aiMessage.toString());
        return aiMessage.text();

    }

    @Resource
    private AiCodeHelperService aiCodeHelperService;

    public String chatWithMemory(String userMessage){




        UserMessage userMessage1 = UserMessage.from(userMessage);

        ChatResponse chatResponse = qwenChatModel.chat(userMessage1);
        AiMessage aiMessage = chatResponse.aiMessage();
        log.info("AI 输出:{}",aiMessage.toString());
        return aiMessage.text();

    }



}
