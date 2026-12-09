package com.telusko.lc4j_spring.service;

import org.springframework.stereotype.Service;

import com.telusko.lc4j_spring.agent.ContentWorkflow;
import com.telusko.lc4j_spring.dto.ContentRecord;
import com.telusko.lc4j_spring.dto.ContentResponse;

@Service
public class ContentService
{
    private final ContentWorkflow contentWorkflow;

    public ContentService(ContentWorkflow contentWorkflow)
    {
        this.contentWorkflow = contentWorkflow;
    }

    public ContentResponse generateContent(ContentRecord request)
    {
        long startTime = System.nanoTime();

        String finalContent = contentWorkflow.generate(

                request.topic(),

                request.audience()
        );
        System.out.println("content by agent : " + finalContent);

        long executionTimeMs =

                (System.nanoTime() - startTime)
                        / 1_000_000;

        return new ContentResponse(

                request.topic(),

                request.audience(),

                finalContent,

                executionTimeMs
        );
    }
}
