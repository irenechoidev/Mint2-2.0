package org.minttwo.configurations;

import com.google.genai.Client;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LlmClientConfig {
    @Bean
    public Client geminiClient() {
        return new Client.Builder().apiKey(System.getenv("GEMINI_API_KEY")).build();
    }
}