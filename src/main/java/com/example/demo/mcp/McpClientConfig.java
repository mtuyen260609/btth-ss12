package com.example.demo.mcp;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.ai.mcp.client.McpClient;
import org.springframework.ai.mcp.client.transport.ServerParameters;
import org.springframework.ai.mcp.client.transport.StdioClientTransport;
import org.springframework.ai.mcp.spec.ClientMcpTransport;

@Configuration
@ConditionalOnProperty(name = "mcp.client.enabled", havingValue = "true", matchIfMissing = true)
public class McpClientConfig {

    @Bean
    public McpClient mcpClient() {
        // Cấu hình StdioClientTransport để gọi tới file JAR của chính project này
        // Lưu ý: Project cần được build ra file .jar trước khi chạy client này
        ServerParameters params = ServerParameters.builder("java")
                .args("-jar", "build/libs/demo-0.0.1-SNAPSHOT.jar", "--mcp.server.stdio.enabled=true", "--spring.main.web-application-type=none", "--logging.pattern.console=")
                .build();
        
        ClientMcpTransport transport = new StdioClientTransport(params);
        
        McpClient client = McpClient.sync(transport).build();
        client.initialize();
        
        return client;
    }
}
