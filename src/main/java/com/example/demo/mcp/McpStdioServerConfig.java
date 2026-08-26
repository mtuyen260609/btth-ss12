package com.example.demo.mcp;

import com.example.demo.repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.ai.mcp.server.McpServer;
import org.springframework.ai.mcp.server.McpServerFeatures;
import org.springframework.ai.mcp.server.transport.StdioServerTransport;
import org.springframework.ai.mcp.spec.ServerMcpTransport;
import org.springframework.ai.mcp.spec.McpSchema;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;

@Configuration
@ConditionalOnProperty(name = "mcp.server.stdio.enabled", havingValue = "true")
public class McpStdioServerConfig {

    @Bean
    public McpServer mcpStdioServer(BookRepository bookRepository, ObjectMapper objectMapper) {
        ServerMcpTransport transport = new StdioServerTransport();
        
        return McpServer.sync(transport)
                .serverInfo("book-store-server", "1.0.0")
                // Phần 2: Khai báo 1 Resource đọc dữ liệu từ MySQL
                .resource(
                        new McpSchema.Resource("books://list", "Danh sách sách", "application/json", "Provides the list of books in the store"),
                        (request) -> {
                            try {
                                String json = objectMapper.writeValueAsString(bookRepository.findAll());
                                return new McpServerFeatures.ReadResourceResult(
                                        List.of(new McpServerFeatures.TextResourceContents("books://list", "application/json", json))
                                );
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }
                )
                // Phần 4: Khai báo Tool xuất file báo cáo đơn giản (Markdown)
                .tool(
                        new McpSchema.Tool("exportReport", "Xuất file báo cáo danh sách sách ra định dạng Markdown (report.md)", "{}"),
                        (request) -> {
                            try (PrintWriter writer = new PrintWriter(new FileWriter("report.md"))) {
                                writer.println("# Báo Cáo Danh Sách Sách");
                                bookRepository.findAll().forEach(b -> 
                                    writer.println("- " + b.getTitle() + " (Tác giả: " + b.getAuthor() + ") - Giá: $" + b.getPrice())
                                );
                                return new McpServerFeatures.CallToolResult(
                                        List.of(new McpServerFeatures.TextContent("Đã xuất báo cáo thành công ra file report.md")), false
                                );
                            } catch (Exception e) {
                                return new McpServerFeatures.CallToolResult(
                                        List.of(new McpServerFeatures.TextContent("Lỗi xuất file: " + e.getMessage())), true
                                );
                            }
                        }
                )
                .build();
    }
}
