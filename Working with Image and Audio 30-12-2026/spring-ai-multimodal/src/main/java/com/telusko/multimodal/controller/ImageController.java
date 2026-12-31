package com.telusko.multimodal.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.http.MediaType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;

@RestController
@RequestMapping("/api/image")
public class ImageController
{
    private final ImageModel imageModel;
    private final ChatClient chatClient;

    public ImageController(ImageModel imageModel, ChatClient.Builder builder)
    {
        this.imageModel = imageModel;
        this.chatClient = builder.build();
    }
    @PostMapping(
            value = "/generate",
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public byte[] generateImage(@RequestParam("prompt") String prompt)
    {
        ImagePrompt imagePrompt = new ImagePrompt(prompt);
        ImageResponse response = imageModel.call(imagePrompt);
        String base64 = response
                .getResult()
                .getOutput()
                .getB64Json();
        // Base64 represents binary data using text characters (an image contains binary data)
        // Modern image models return Base64-encoded image data
        return Base64.getDecoder().decode(base64);
    }

    @PostMapping(
            value = "/describe",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.TEXT_PLAIN_VALUE
    )
    public String describeImage(@RequestParam("file") MultipartFile file, @RequestParam("question") String question)
    {
        return chatClient.prompt()
                .user(u -> u.text(question)
                        .media(MimeTypeUtils.parseMimeType(file.getContentType()), file.getResource()))
                .call()
                .content();
    }
}
