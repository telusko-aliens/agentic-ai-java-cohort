package com.telusko.lc4j_spring.web;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.telusko.lc4j_spring.dto.ContentRecord;
import com.telusko.lc4j_spring.dto.ContentResponse;
import com.telusko.lc4j_spring.service.ContentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/content")
public class ContentController
{
    private final ContentService contentService;

    public ContentController(ContentService contentService)
    {
        this.contentService = contentService;
    }

    @PostMapping("/generate")
    public ContentResponse generate(

            // @RequestBody converts incoming JSON
            // into a ContentRecord object.
            //
            // @Valid validates the request
            // before the service is invoked.

            @Valid @RequestBody ContentRecord request
    ) {
        return contentService.generateContent(request);
    }
}
