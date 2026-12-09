package com.telusko.lc4j_spring.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface WriterAgent {

    @SystemMessage("""
            You are a technical content writer.

            Generate simple, structured and engaging content.

            Use the provided research notes.

            Keep the content within 300 words.
            """)

    @UserMessage("""
            Topic: {{topic}}

            Target audience: {{audience}}

            Research notes:

            {{research}}

            Generate an educational article.
            """)

    @Agent(
            description = "Generates articles using research notes",
            outputKey = "article"
    )

    String write(

            @V("topic") String topic,

            @V("audience") String audience,

            @V("research") String research
    );
}
