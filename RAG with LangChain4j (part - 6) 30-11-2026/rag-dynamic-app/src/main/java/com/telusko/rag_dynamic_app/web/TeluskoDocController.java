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
import com.telusko.rag_dynamic_app.service.HybridSearchService;
import com.telusko.rag_dynamic_app.service.QueryRewriteService;
import com.telusko.rag_dynamic_app.service.RagSecurity;
import com.telusko.rag_dynamic_app.service.RerankingService;

@RestController
@RequestMapping("/api/documents")
public class TeluskoDocController
{
	private final DocumentService service;
	private final AgenticRagAssistant agenticRagAssistant;
	private final HybridSearchService hybridSearchService;

	private final QueryRewriteService queryRewriteService;
	private final RerankingService rerankingService;
	private final RagSecurity ragSecurityService;
	
	public TeluskoDocController(
	        DocumentService service,
	        AgenticRagAssistant agenticRagAssistant,
	        QueryRewriteService queryRewriteService,
	        HybridSearchService hybridSearchService,
	        RerankingService rerankingService,
	        RagSecurity ragSecurityService)
	{
		this.service=service;
		this.agenticRagAssistant=agenticRagAssistant;	    
	    this.queryRewriteService = queryRewriteService;
	    this.hybridSearchService = hybridSearchService;
	    this.rerankingService = rerankingService;
	    this.ragSecurityService = ragSecurityService;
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
    
    public record AdvancedSearchResponse(
            String originalQuestion,
            String rewrittenQuery,
            int candidatesFound,
            List<HybridSearchService.SearchHit> results
    ) {}
 
    @PostMapping("/advanced-search")
    public AdvancedSearchResponse advancedSearch(
            @RequestBody AskRequest request) {

        // STEP 1: Validate original question.
        String question =
                ragSecurityService.validateQuestion(
                        request.question());

        // STEP 2: Rewrite for better retrieval.
        String rewritten =
                queryRewriteService.rewrite(question);

        // STEP 3: Hybrid search + RRF.
        List<HybridSearchService.SearchHit> candidates =
                hybridSearchService.search(rewritten);

        // STEP 4: Rerank against original question.
        List<HybridSearchService.SearchHit> best =
                rerankingService.rerank(
                        question,
                        candidates,
                        5
                );

        // STEP 5: Return results for inspection.
        return new AdvancedSearchResponse(
                question,
                rewritten,
                candidates.size(),
                best
        );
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
