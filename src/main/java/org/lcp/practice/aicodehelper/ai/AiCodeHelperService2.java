package org.lcp.practice.aicodehelper.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.spring.AiService;

/**
 * 引入 langchain4j-spring-boot-starter
 * 在Service上打上注解 @AiService
 * 就可以直接使用@Resource来注入bean，省去了AiServices.create() 来创建
 */
// 这里是自动装配，存在两个相同类型的bean时会conflict。这里是在添加自定义chatModel时报错的，改名字也没用。
//@AiService
public interface AiCodeHelperService2 {

    @SystemMessage(fromResource = "system-prompt.txt")
    String chat(String userMessage);
}
