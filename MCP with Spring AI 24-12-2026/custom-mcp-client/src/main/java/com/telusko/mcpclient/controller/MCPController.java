package com.telusko.mcpclient.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MCPController
{
    private final ChatClient chatClient;

    public MCPController(ChatClient.Builder builder, ToolCallbackProvider toolCallbackProvider)
    {
        this.chatClient= builder.defaultSystem(
                        """
                                    You are a helpful AI assistant.
            
                                    You have access to calculator,
                                    date and time, and course information tools.
            
                                    Use the appropriate tool when required.
            
                                    Never invent course information or prices.
            
                                    Use tools for mathematical calculations.
            
                                    If a tool fails, explain the failure.
                                    """)
                .defaultTools(toolCallbackProvider)
                .build();
    }
    @GetMapping("/chat")
    public String chat(@RequestParam String question)
    {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
