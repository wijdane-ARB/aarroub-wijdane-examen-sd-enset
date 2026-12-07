package ma.enset.beneficiaryservice.mcp;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;

@Configuration
public class BeneficiaryMcpConfig {

    @Bean
    public ToolCallbackProvider beneficiaryToolProvider(
            BeneficiaryTools tools) {

        return MethodToolCallbackProvider.builder()
            .toolObjects(tools)
            .build();
    }
}