package com.telusko.rag_dynamic_app.web;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.telusko.rag_dynamic_app.service.AgenticRagAssistant;
import com.telusko.rag_dynamic_app.service.DocumentService;

@RestController
@RequestMapping("/api/documents")
public class TeluskoDocController
{
	private final DocumentService service;
	private final AgenticRagAssistant agenticRagAssistant;
	
	public TeluskoDocController(DocumentService service, AgenticRagAssistant agenticRagAssistant)
	{
		this.service=service;
		this.agenticRagAssistant=agenticRagAssistant;
	}
	
    @PostMapping(
            value = "/upload",
            consumes = "multipart/form-data"
    )
    public DocumentService.UploadResponse upload(@RequestParam("file")MultipartFile file) throws IOException
    {
    	return service.upload(file);
    }
    
    @GetMapping
    public List<DocumentService.DocumentInfo> list()
    {
    	
    	return service.listDocuments();
    }
    
    @GetMapping("/search")
    public List<DocumentService.SearchResult> search(@RequestParam("question")String question)
    {
    	return service.search(question);
    }
    
    public record AskRequest(String question){}

    
    @PostMapping("/ask")
    public DocumentService.AskResponse ask(@RequestBody AskRequest request)
    {
    	return service.ask(request.question());
    }
    
    
    @PutMapping(
            value = "/{id}",
            consumes = "multipart/form-data"
    )
    public DocumentService.UploadResponse replace(
    		@PathVariable String id, @RequestParam("file")MultipartFile file) throws IOException
    {
    	return service.replace(id, file);
    }
    
    public record AgenticAnswer(String answer) {}
    @PostMapping("/agentic-ask")
    public AgenticAnswer agenticAsk(
            @RequestBody AskRequest request) {

        if (request == null
                || request.question() == null
                || request.question().isBlank()) {

            throw new IllegalArgumentException(
                    "Question is required");
        }

        String answer =
                agenticRagAssistant.takeAction(request.question());

        return new AgenticAnswer(answer);
    }
    
    
    
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> badRequest(
            IllegalArgumentException ex
    ) {

        // Example response:
        //
        // HTTP 400 Bad Request
        //
        // {
        //   "error": "Only PDF and TXT supported"
        // }
        return ResponseEntity.badRequest()
                .body(
                        Map.of("error", ex.getMessage())
                );
    }
    
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<?> notFound(
            NoSuchElementException ex
    ) {

        // Return HTTP 404 with an error message.
        //
        // Example:
        //
        // {
        //   "error": "Document not found: abc-123"
        // }
        return ResponseEntity.status(404)
                .body(
                        Map.of("error", ex.getMessage())
                );
    }

}
