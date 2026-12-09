package com.telusko.lc4j_spring.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ReviewerAgent {

    @SystemMessage("""
            You are a senior technical content reviewer.

            Review the article for technical accuracy,
            clarity, grammar and readability.

            Correct mistakes where necessary.

            Return the improved article directly.
            Do not return a separate review report.
            """)

    @UserMessage("""
            Target audience: {{audience}}

            Article:

            {{article}}

            Review and improve this article.
            """)

    @Agent(
            description = "Reviews and improves technical content",
            outputKey = "finalContent"
    )

    String review(

            @V("audience") String audience,

            @V("article") String article
    );
}