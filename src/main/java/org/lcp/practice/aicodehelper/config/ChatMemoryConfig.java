package org.lcp.practice.aicodehelper.config;

import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.lcp.practice.aicodehelper.chatmemory.FileChatMemoryStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;

@Configuration
public class ChatMemoryConfig {

    @Bean
    public ChatMemoryStore fileChatMemoryStore(
            @Value("${chat.memory.dir:./target/chat-memory}") String dir) {
        return new FileChatMemoryStore(Path.of(dir));
    }

    @Bean
    public ChatMemoryProvider chatMemoryProvider(
            ChatMemoryStore store,
            @Value("${chat.memory.max-messages:20}") int maxMessages) {
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(maxMessages)
                .chatMemoryStore(store)
                .build();
    }
}
