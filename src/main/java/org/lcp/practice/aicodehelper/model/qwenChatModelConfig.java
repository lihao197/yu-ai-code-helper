package org.lcp.practice.aicodehelper.model;

import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.QwenStreamingChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "langchain4j.community.dashscope.chat-model")
@Data
public class qwenChatModelConfig {

    @Value(value = "qwen-plus")
    private String name;

    private String apiKey;

    @Resource
    private ChatModelListener chatModelListener;

    @Bean
    public ChatModel myQwenChatModel(){
        QwenChatModel qwenChatModel = QwenChatModel.builder().modelName(name).apiKey(apiKey)
                .listeners(List.of(chatModelListener))
                .build();

        return qwenChatModel;

    }

    @Bean
    public StreamingChatModel streamingChatModel(){
        StreamingChatModel model = QwenStreamingChatModel.builder()
                .modelName(name)
                .apiKey(apiKey)
                .listeners(List.of(chatModelListener)).build();
        return model;
    }


}
