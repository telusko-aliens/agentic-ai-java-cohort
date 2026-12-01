package com.telusko.rag_dynamic_app.service;

import java.util.List;

import org.springframework.stereotype.Component;

import com.telusko.rag_dynamic_app.service.HybridSearchService.SearchHit;

import dev.langchain4j.agent.tool.Tool;

@Component
public class KnowledgeSearchTool
{
	
    private final HybridSearchService hybridSearchService;
    private final QueryRewriteService queryRewriteService;
    private final RerankingService rerankingService;
    private final RagSecurity ragSecurityService;





    public KnowledgeSearchTool(
            HybridSearchService hybridSearchService,
            QueryRewriteService queryRewriteService,
            RerankingService rerankingService,
            RagSecurity ragSecurityService) {

        this.hybridSearchService = hybridSearchService;
        this.queryRewriteService = queryRewriteService;
        this.rerankingService = rerankingService;
        this.ragSecurityService = ragSecurityService;
    }
    
    @Tool("""
            Search uploaded knowledge-base documents.

            Use this tool for questions about courses,
            fees, refunds, schedules, policies, or
            other information in uploaded documents.

            The tool performs query rewriting,
            hybrid retrieval, RRF and model reranking.
            """)
    public String searchKnowledgeBase(String question) 
    {
    	String validatedQuestion=ragSecurityService.validateQuestion(question);
    	
    	
    	String rewrittenQuery=queryRewriteService.rewrite(validatedQuestion);
    	
    	List<SearchHit> candidates = hybridSearchService.search(rewrittenQuery);
    	if(candidates.isEmpty())
    	{
    		return "No relevant documents found";
    	}
    	
        List<SearchHit> bestChunks =
                rerankingService.rerank(
                        validatedQuestion,
                        candidates,
                        5
                );	
        
      
    	
        String context =
                ragSecurityService.prepareContext(bestChunks);
    	
    	
    	return context;
    
    }

}
