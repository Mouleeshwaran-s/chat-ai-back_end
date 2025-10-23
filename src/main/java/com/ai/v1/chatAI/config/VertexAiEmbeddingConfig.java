package com.ai.v1.chatAI.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.api.gax.core.FixedCredentialsProvider;
//import com.google.cloud.vertexai.v1.PredictionServiceSettings;
import com.google.cloud.aiplatform.v1.PredictionServiceSettings;
import org.springframework.ai.vertexai.embedding.text.VertexAiTextEmbeddingModel;
import org.springframework.ai.vertexai.embedding.text.VertexAiTextEmbeddingOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
//import org.springframework.ai.vertexai.embedding.VertexAiTextEmbeddingModel;
//import org.springframework.ai.vertexai.embedding.VertexAiTextEmbeddingOptions;
import org.springframework.ai.vertexai.embedding.VertexAiEmbeddingConnectionDetails;
import org.springframework.context.annotation.Primary;

import java.io.FileInputStream;
import java.io.IOException;

@Configuration
public class VertexAiEmbeddingConfig {

    @Bean(name = "vertexAiEmbeddingModel")  // You can use @Qualifier("vertexAiEmbeddingModel")
    @Primary
    public VertexAiTextEmbeddingModel vertexAiTextEmbeddingModel() throws IOException {

        // Load credentials from JSON key file
        GoogleCredentials credentials = GoogleCredentials
                .fromStream(new FileInputStream("src/main/resources/credentials.json"))
                .createScoped("https://www.googleapis.com/auth/cloud-platform");

        credentials.refreshIfExpired();

        // Build connection details
        VertexAiEmbeddingConnectionDetails connectionDetails = VertexAiEmbeddingConnectionDetails.builder()
                .projectId("gen-lang-client-0508878061")
                .location("us-central1")
                .apiEndpoint("us-central1-aiplatform.googleapis.com:443")
                .predictionServiceSettings(
                        PredictionServiceSettings.newBuilder()
                                .setEndpoint("us-central1-aiplatform.googleapis.com:443")
                                .setCredentialsProvider(FixedCredentialsProvider.create(credentials))
                                .build()
                )
                .build();

        // Build options
        VertexAiTextEmbeddingOptions options = VertexAiTextEmbeddingOptions.builder()
                .model("gemini-embedding-001")  // or use the default constant
                .build();

        // Return model bean
        return new VertexAiTextEmbeddingModel(connectionDetails, options);
    }
}
