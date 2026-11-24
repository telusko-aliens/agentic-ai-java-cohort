package com.telusko.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.telusko.service.RagService;
import com.telusko.service.SearchResult;

@RestController
@RequestMapping("/api-rag")
public class RagController 
{
    private RagService service;

    public RagController(RagService service)
    {
        this.service = service;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String question)
    {
        return service.ask(question);
    
    }
//    @GetMapping("/search")
//    public List<SearchResult> search(@RequestParam String question)
//    {
//    	return service.search(question);
//    }
    @GetMapping("/search-by-course")
    public List<SearchResult> search(@RequestParam String question,
    		@RequestParam String course)
    {
    	return service.search(question, course);
    }
    
    @GetMapping("/intelligent-search")
    public List<SearchResult> search(
            @RequestParam String question) {

        return service.intelligentSearch(question);
    }

       

}
