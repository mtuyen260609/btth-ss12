package com.example.demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.client.McpClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final ChatClient chatClient;
    private final McpClient mcpClient;

    public ChatController(ChatClient.Builder chatClientBuilder, McpClient mcpClient) {
        this.chatClient = chatClientBuilder.build();
        this.mcpClient = mcpClient;
    }

    @GetMapping("/ai/chat")
    public String chat(@RequestParam(defaultValue = "Trong kho có bao nhiêu cuốn sách? Hãy gọi Tool xuất file báo cáo (Markdown) luôn nhé.") String message) {
        
        // Fetch resource content to provide context to the AI
        String resourceData = "";
        try {
            var resourceResult = mcpClient.readResource("books://list");
            if (resourceResult != null && !resourceResult.contents().isEmpty()) {
                resourceData = ((org.springframework.ai.mcp.server.McpServerFeatures.TextResourceContents) resourceResult.contents().get(0)).text();
            }
        } catch (Exception e) {
            resourceData = "Không thể lấy dữ liệu từ Resource: " + e.getMessage();
        }

        // Call the AI with the resource context and allow it to use the Tool
        String systemPrompt = "Bạn là trợ lý ảo của cửa hàng sách. Dưới đây là dữ liệu sách từ hệ thống (JSON): " + resourceData +
                              ". Bạn có công cụ tên là 'exportReport' để xuất báo cáo. Hãy trả lời câu hỏi và sử dụng công cụ nếu cần thiết.";

        return chatClient.prompt()
                .system(systemPrompt)
                .user(message)
                // In Spring AI MCP, you can register tools from the client.
                // Assuming tool 'exportReport' is exposed via McpClient, we pass its name or use function calling features
                .functions("exportReport") // If function calling is wired to MCP tools
                .call()
                .content();
    }
}
