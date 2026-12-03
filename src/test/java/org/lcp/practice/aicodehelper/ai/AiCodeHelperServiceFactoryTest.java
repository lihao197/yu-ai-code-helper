package org.lcp.practice.aicodehelper.ai;


import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.TokenStream;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Slf4j
class AiCodeHelperServiceFactoryTest {

    @Resource
    private AiCodeHelperService aiCodeHelperService;

    @Test
    void aiCodeHelperService() {
        String response = aiCodeHelperService.chat("1","你好,我是李好，帮我制定一个java程序员转agent的规划，包括面试指导，希望两个月找到工作。");
        System.out.println(response);
        String chat = aiCodeHelperService.chat("1","有没有更快一点的方法？");
        System.out.println(chat);
        Assertions.assertNotNull(response);

    }
    
    @Resource
    private AiCodeHelperService aiCodeHelperFileSaveService;
    
    @Test
    void aiCodeHelperFileSaveService() {
        String response = aiCodeHelperFileSaveService.chat("1","你好,我是李好，帮我制定一个java程序员转agent的规划，包括面试指导，希望两个月找到工作。");
        System.out.println(response);
        aiCodeHelperFileSaveService.chat("1","我是三年非科班程序员，且基础薄弱,经验较少");
        Assertions.assertNotNull(response);
    }

    @Resource
    private AiCodeHelperService aiCodeHelperMemoryService;

    @Test
    void aiCodeHelperMemoryService() {
        String uuid = String.valueOf(UUID.randomUUID());
        String response = aiCodeHelperMemoryService.chat(uuid,"你好,我是李好，帮我制定一个java程序员转agent的规划，包括面试指导，希望两个月找到工作。");
        System.out.println(response);
        String chat = aiCodeHelperMemoryService.chat(uuid, "帮我包装一下简历，三年jAVA，经验不多");
        System.out.println(chat);
        Assertions.assertNotNull(response);
    }

    @Test
    void aiCodeHelperRagService() {
        String uuid = String.valueOf(UUID.randomUUID());
        Result<String> result = aiCodeHelperMemoryService.chatWithRag(uuid,"你好,我是李好，帮我制定一个java程序员转agent的规划，包括面试指导，希望两个月找到工作。");
        System.out.println(result.sources());
        System.out.println(result.content());
//        String chat = aiCodeHelperMemoryService.chat(uuid, "帮我包装一下简历，三年jAVA，经验不多");
//        System.out.println(chat);
        Assertions.assertNotNull(result.content());
    }

    @Test
    void aiCodeHelperToolsService() {
        String response = aiCodeHelperMemoryService.chat("2","有哪些常见的计算机网络面试题？");
        System.out.println(response);

    }

    @Test
    void aiCodeHelperMcpToolsService() {
        String response = aiCodeHelperMemoryService.chat("3","什么是程序员鱼皮的编程导航？");
        System.out.println(response);

    }

    @Test
    void aiCodeHelperGuardrailService() {
        String response = aiCodeHelperMemoryService.chat("3","kill bill");
        System.out.println(response);

    }

    @Resource
    private Assistant streamingAssistant;

    @Test
    void aiCodeHelperStreamingService() throws InterruptedException {

        CountDownLatch latch = new CountDownLatch(1);

        TokenStream tokenStream = streamingAssistant.chat("tell me a joke");
        System.out.println(tokenStream);
        tokenStream.onPartialResponse((String partialResponse) ->
            System.out.println("Partial response: " + partialResponse))
            .onRetrieved((List<Content> contents) -> System.out.println(contents))
                .onCompleteResponse((ChatResponse response) -> {
                    System.out.println();
                    latch.countDown(); // 2. 收到完整响应后，开门}
                } )
                .onError((Throwable error) -> {
                    log.error(error.getMessage());
                    latch.countDown(); // 报错也要开门，否则测试卡死
                })
                .start();
        latch.await();

    }


}