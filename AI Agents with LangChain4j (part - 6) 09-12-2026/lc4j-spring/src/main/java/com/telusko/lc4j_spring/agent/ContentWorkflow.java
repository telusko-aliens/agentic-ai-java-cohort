package com.telusko.lc4j_spring.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.V;

public interface ContentWorkflow {

    // This interface represents the complete workflow,
    // not an individual LLM-powered agent.
    //
    // Calling generate() will execute all the
    // configured sub-agents in sequence.

    @Agent(
            description = "Generates reviewed technical content",
            outputKey = "finalContent"
    )

    String generate(

            @V("topic") String topic,

            @V("audience") String audience
    );
}
