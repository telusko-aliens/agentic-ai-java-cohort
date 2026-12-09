package com.telusko.lc4j_spring.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.telusko.lc4j_spring.agent.ContentWorkflow;
import com.telusko.lc4j_spring.agent.ResearchAgent;
import com.telusko.lc4j_spring.agent.ReviewerAgent;
import com.telusko.lc4j_spring.agent.WriterAgent;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

@Configuration
public class AgentConfig
{
    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.model.name}")
    private String modelName;

    @Value("${openai.temperature}")
    private double temperature;

    @Value("${openai.timeout.seconds}")
    private long timeoutSeconds;

    @Bean
    public ChatModel chatModel()
    {
        return OpenAiChatModel.builder()

                .apiKey(apiKey)

                .modelName(modelName)

                .temperature(temperature)

                .timeout(
                        Duration.ofSeconds(timeoutSeconds)
                )

                .maxRetries(2)

                .build();
    }

    @Bean
    public ResearchAgent researchAgent(ChatModel chatModel)
    {
        return AgenticServices

                .agentBuilder(ResearchAgent.class)

                .chatModel(chatModel)

                .build();
    }

    @Bean
    public WriterAgent writerAgent(ChatModel chatModel)
    {
        return AgenticServices

                .agentBuilder(WriterAgent.class)

                .chatModel(chatModel)

                .build();
    }

    @Bean
    public ReviewerAgent reviewerAgent(ChatModel chatModel)
    {
        return AgenticServices

                .agentBuilder(ReviewerAgent.class)

                .chatModel(chatModel)

                .build();
    }

    @Bean
    public ContentWorkflow contentWorkflow(ResearchAgent researchAgent,
                                           WriterAgent writerAgent,
                                           ReviewerAgent reviewerAgent)
    {
        return AgenticServices.sequenceBuilder(ContentWorkflow.class)
                .subAgents(
                        researchAgent,
                        writerAgent,
                        reviewerAgent)
                .outputKey("finalContent")
                .build();
    }
}
