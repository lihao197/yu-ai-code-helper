package org.lcp.practice.aicodehelper.controller;

import jakarta.annotation.Resource;
import org.lcp.practice.aicodehelper.ai.AiCodeHelperService;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping(value = "ai")
public class AiController {

    @Resource
    private AiCodeHelperService fluxStreamingAssistant;

    @GetMapping(value = "/streaming/flux/chat")
    public Flux<ServerSentEvent<String>> chat(int chatId, String message){

        Flux<ServerSentEvent<String>> map = fluxStreamingAssistant.chatStream(chatId, message)
                .map(chunk -> ServerSentEvent.<String>builder().data(chunk).build());
        return map;


    }

}
