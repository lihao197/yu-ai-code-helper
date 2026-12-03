package org.lcp.practice.aicodehelper.ai;

import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class AiCodeHelperTest {

    @Resource
    private AiCodeHelper aiCodeHelper;




    @Test
    void chat() {
        String userMessage = "你好, java程序员怎么转agent，有哪些最新的技术";
        String response = aiCodeHelper.chat(userMessage);
        System.out.println(response);
        Assertions.assertNotNull(response);
    }

    @Test
    void chatWithMessage() {
        UserMessage userMessage = UserMessage.from(
                // TextContent.from("文本信息"),
                ImageContent.from("https://www.mianshiya.com/_next/image?url=%2Flogo.png&w=64&q=75")
        );
        String response = aiCodeHelper.chatWithMessage(userMessage);
        System.out.println(response);
        Assertions.assertNotNull(response);
    }

    @Resource
    private AiCodeHelperService aiCodeHelperService;

    @Test
    void chatWithAiService(){
        String message = "你好, java程序员怎么转agent，有哪些最新的技术";
        String response = aiCodeHelperService.chat("1",message);
        System.out.println(response);
        Assertions.assertNotNull(response);

    }

    @Resource
    private AiCodeHelperService2 aiCodeHelperService2;

    @Test
    void chatWithAiService2() {
        String message = "你好, java程序员转agent，有哪些最新的技术";
        String response = aiCodeHelperService2.chat(message);
        System.out.println(response);
        Assertions.assertNotNull(response);
    }
}