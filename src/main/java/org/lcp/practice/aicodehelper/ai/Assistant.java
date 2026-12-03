package org.lcp.practice.aicodehelper.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

public interface Assistant {
//    @SystemMessage(fromResource = "system-prompt.txt")
    TokenStream chat(@UserMessage String message);

    Flux<String> fluxChat(@UserMessage String message);
}
