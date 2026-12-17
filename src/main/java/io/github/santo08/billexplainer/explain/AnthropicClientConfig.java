package io.github.santo08.billexplainer.explain;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;

@Configuration
public class AnthropicClientConfig {

    /** Picks up credentials from the environment: an `ant auth login` profile or ANTHROPIC_API_KEY. */
    @Bean(destroyMethod = "close")
    AnthropicClient anthropicClient() {
        return AnthropicOkHttpClient.fromEnv();
    }
}
