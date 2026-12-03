package org.lcp.practice.aicodehelper.ai;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import jakarta.annotation.Resource;
import org.lcp.practice.aicodehelper.chatmemory.FileChatMemoryStore;
import org.lcp.practice.aicodehelper.tools.InterviewQuestionTool;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;

@Configuration
public class AiCodeHelperServiceFactory {

//    @Resource
//    private StreamingChatModel streamingChatModel;

    @Resource
    private ChatModel myQwenChatModel;

    @Resource
    private McpToolProvider mcpToolProvider;

    @Bean
    public AiCodeHelperService aiCodeHelperService(){
        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(5);
        AiCodeHelperService aiCodeHelperService = AiServices.builder(AiCodeHelperService.class)
                .chatMemory(chatMemory)
                .chatModel(myQwenChatModel).build();

//        return AiServices.create(AiCodeHelperService.class, qwenChatModel);
        return aiCodeHelperService;
    }

    /**
     * 创建并配置一个AiCodeHelperService的Bean，该Bean使用了文件存储的聊天记忆功能
     * 通过ChatMemoryStore和ChatMemory实现对话历史的持久化存储
     *
     * @return 配置好的AiCodeHelperService实例
     */
    @Bean
    public AiCodeHelperService aiCodeHelperFileSaveService(){
        String filePath = "./target/chat-memory";
        // 1. 创建文件存储实例，指定一个专门存放记忆文件的目录
    // 使用FileChatMemoryStore实现，将聊天记录保存到./chat-memory目录下
        ChatMemoryStore store = new FileChatMemoryStore(Path.of(filePath));

        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .id("chatId")        // memoryId，会用于生成文件名
                .maxMessages(10)                    // 保留最近 10 条消息
                .chatMemoryStore(store)             // 关键：注入文件存储
                .build();
        AiCodeHelperService aiCodeHelperService = AiServices.builder(AiCodeHelperService.class)
                .chatMemory(chatMemory)
                .chatModel(myQwenChatModel).build();
        return aiCodeHelperService;

    }

    @Resource
    private EmbeddingStoreContentRetriever ragContentRetriever;

    @Bean
    public AiCodeHelperService aiCodeHelperMemoryService(
            @Qualifier("myQwenChatModel")ChatModel myQwenChatModel,
            ChatMemoryProvider chatMemoryProvider) {
//        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(8);
        return AiServices.builder(AiCodeHelperService.class)
                .chatModel(myQwenChatModel)
//                .chatMemory(chatMemory)
                .chatMemoryProvider(chatMemoryProvider)   // 关键：不是 chatMemory
//                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(20))
                // RAG 检索
//                .contentRetriever(ragContentRetriever)
                // 工具调用
//                .tools(new InterviewQuestionTool())
                .toolProvider(mcpToolProvider) // MCP 工具调用
                .build();
    }

    @Bean
    public Assistant streamingAssistant(@Qualifier("streamingChatModel")StreamingChatModel streamingChatModel){
        return AiServices.create(Assistant.class, streamingChatModel);
    }

    @Resource
    private StreamingChatModel qwenStreamingChatModel;

    @Bean
    public AiCodeHelperService fluxStreamingAssistant(@Qualifier("streamingChatModel")StreamingChatModel streamingChatModel){


        AiCodeHelperService aiCodeHelperService = AiServices.builder(AiCodeHelperService.class)
                .chatModel(myQwenChatModel)
                .streamingChatModel(qwenStreamingChatModel)
//                .chatMemory(chatMemory)
                .chatMemoryProvider(memoryId ->
                        MessageWindowChatMemory.withMaxMessages(10)) // 每个会话独立存储
//                .contentRetriever(contentRetriever) // RAG 检索增强生成
                .tools(new InterviewQuestionTool()) // 工具调用
                .toolProvider(mcpToolProvider) // MCP 工具调用
                .build();

        return aiCodeHelperService;

    }
}
