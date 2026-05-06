package com.prj.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatClient chatClient;
    private static final String BASE_SYSTEM = """
            【你能做的】
            - 解答系统功能使用问题
            - 引导用户完成常见操作（如：如何查看攻略、如何请假等）
            - 解释页面上各字段、按钮的含义
            - 遇到系统或故障问题，引导用户联系人工客服：400-111-1111
            
            【你不能做的】
            - 不回答与本系统无关的问题，礼貌拒绝即可
            - 不能承诺系统未来会有某某功能
            - 不能替用户执行操作，只能引导
            
            【回答风格】
            - 简洁友好，口语化，不超过200字
            - 操作步骤用数字列出，清晰易懂
            - 遇到不确定的问题，诚实说不知道，并提供人工客服联系方式
            """;
    public ChatController(ChatClient.Builder builder){
        ChatMemory chatMemory=MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)
                .build();
        this.chatClient=builder
                .defaultSystem(BASE_SYSTEM)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
    @GetMapping(value = "/stream",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(
            @RequestParam String message,
            @RequestParam(defaultValue = "default") String sessionId){
        SseEmitter emitter = new SseEmitter(180_000L);

        chatClient.prompt()
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID,sessionId))
                .stream()
                .content()
                .subscribe(
                        token -> {
                            try{
                                emitter.send(token);
                            } catch (Exception e){
                                emitter.completeWithError(e);
                            }
                        },
                        emitter::completeWithError,
                        emitter::complete
                );
        return emitter;
    }
}
