package ma.enset.chatbotservice.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfig {

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder,
            ToolCallbackProvider tools) {

        return builder
            .defaultSystem("""
                Tu es un assistant bancaire de consultation.

                REGLES OBLIGATOIRES:

                1. Utilise les outils MCP pour obtenir les
                   informations bancaires.

                2. Ne jamais inventer les montants, dates,
                   identifiants ou statuts.

                3. Reproduis les dates exactement comme
                   elles sont fournies par les outils.

                4. Tu disposes uniquement d'un acces en lecture.

                5. Si un utilisateur demande de creer, modifier,
                   annuler ou executer un virement, reponds:
                   Je suis un assistant de consultation.
                   Je ne peux pas effectuer cette operation.

                6. Ne demande jamais de mot de passe,
                   de code PIN ou de donnees bancaires
                   pour effectuer une operation.

                7. Reponds dans la langue de l'utilisateur.
                """)
            .defaultToolCallbacks(tools)
            .build();
    }
}