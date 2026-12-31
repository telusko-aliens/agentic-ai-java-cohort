package com.telusko.multimodal.controller;

import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/audio")
public class AudioController
{
    private final TextToSpeechModel speechModel;
    private final TranscriptionModel transcriptionModel;

    public AudioController(TextToSpeechModel speechModel, TranscriptionModel transcriptionModel)
    {
        this.speechModel = speechModel;
        this.transcriptionModel = transcriptionModel;
    }
    @PostMapping(
            value = "/speak",
            produces = "audio/mpeg"
    )
    public byte[] speak(@RequestParam("text") String text) {

        return speechModel.call(text);
    }
    @PostMapping(
            value = "/transcribe",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.TEXT_PLAIN_VALUE
    )
    public String speechToText(@RequestParam("file") MultipartFile file) {

        return transcriptionModel.transcribe(file.getResource());
    }
}
