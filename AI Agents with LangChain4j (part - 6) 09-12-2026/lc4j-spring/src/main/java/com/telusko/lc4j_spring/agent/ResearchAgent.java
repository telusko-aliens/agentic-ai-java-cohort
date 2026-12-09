package com.telusko.lc4j_spring.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ResearchAgent {

    @SystemMessage("""
            You are a technical research assistant.

            Identify important concepts, practical
            examples and relevant technical information.

            Use your existing knowledge.
            Do not invent statistics or sources.
            """)

    @UserMessage("""
            Topic: {{topic}}

            Target audience: {{audience}}

            Prepare concise research notes.
            """)

    @Agent(
            description = "Prepares technical research notes",
            outputKey = "research"
    )

    String research(

            @V("topic") String topic,

            @V("audience") String audience
    );
}