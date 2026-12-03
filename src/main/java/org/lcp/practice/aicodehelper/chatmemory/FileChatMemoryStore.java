package org.lcp.practice.aicodehelper.chatmemory;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class FileChatMemoryStore implements ChatMemoryStore {

    private final Path memoryDirectory;

    public FileChatMemoryStore(Path memoryDirectory) {
        this.memoryDirectory = memoryDirectory;
        try {
            Files.createDirectories(memoryDirectory);
        } catch (IOException e) {
            throw new RuntimeException("无法创建记忆存储目录: " + memoryDirectory, e);
        }
    }

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        Path file = resolveFile(memoryId);
        if (!Files.exists(file)) {
            return List.of(); // 无历史，返回空列表
        }
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            // LangChain4j 工具类直接反序列化为 List<ChatMessage>
            return ChatMessageDeserializer.messagesFromJson(json);
        } catch (IOException e) {
            throw new RuntimeException("读取记忆文件失败: " + file, e);
        }
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        Path file = resolveFile(memoryId);
        try {
            String json = ChatMessageSerializer.messagesToJson(messages);
            // 先写临时文件，再原子替换，避免写入中途崩溃导致文件损坏
            Path tempFile = Files.createTempFile(memoryDirectory, "memory-", ".tmp");
            Files.writeString(tempFile, json, StandardCharsets.UTF_8);
            Files.move(tempFile, file, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new RuntimeException("写入记忆文件失败: " + file, e);
        }
    }

    @Override
    public void deleteMessages(Object memoryId) {
        try {
            Files.deleteIfExists(resolveFile(memoryId));
        } catch (IOException e) {
            throw new RuntimeException("删除记忆文件失败", e);
        }
    }

    private Path resolveFile(Object memoryId) {
        // 对 memoryId 做安全处理，避免路径穿越或非法字符
        String safeName = String.valueOf(memoryId).replaceAll("[^a-zA-Z0-9._-]", "_");
        return memoryDirectory.resolve(safeName + ".json");
    }
}
