package ma.enset.transferservice.mcp;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;

@Configuration
public class TransferMcpConfig {

    @Bean
    public ToolCallbackProvider transferToolProvider(
            TransferTools tools) {

        return MethodToolCallbackProvider.builder()
            .toolObjects(tools)
            .build();
    }
}