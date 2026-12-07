package ma.enset.chatbotservice.controllers;

import ma.enset.chatbotservice.dto.*;
import ma.enset.chatbotservice.services.ChatService;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final ToolCallbackProvider tools;

    public ChatController(
            ChatService chatService,
            ToolCallbackProvider tools) {
        this.chatService = chatService;
        this.tools = tools;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return new ChatResponse(
            chatService.chat(request.message())
        );
    }

    @GetMapping("/tools")
    public List<String> getTools() {
        return Arrays.stream(tools.getToolCallbacks())
            .map(tool -> tool.getToolDefinition().name())
            .toList();
    }
}