package com.telusko.service;

import static dev.langchain4j.store.embedding.filter.MetadataFilterBuilder.metadataKey;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import com.telusko.assistant.Assistant;
import com.telusko.assistant.CourseQueryAnalyzer;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.filter.Filter;
import jakarta.annotation.PostConstruct;





@Service
public class RagService 
{
	
    private final EmbeddingStoreIngestor ingestor;
    
    private final Assistant assistant;
    private final CourseQueryAnalyzer analyzer;

    private final EmbeddingModel embeddingModel;

    private final EmbeddingStore<TextSegment> embeddingStore;
    
    public RagService(
            EmbeddingStoreIngestor ingestor,
            Assistant assistant,
            EmbeddingModel embeddingModel,
            EmbeddingStore<TextSegment> embeddingStore,
            CourseQueryAnalyzer analyzer) {

        this.ingestor = ingestor;
        this.assistant = assistant;
        this.embeddingModel=embeddingModel;
        this.embeddingStore=embeddingStore;
        this.analyzer=analyzer;
    }
    
    
    @PostConstruct
    public void seedKnowledgeBase() throws Exception
    {
    	// WHAT: Spring utility for finding resource files.
        // WHY: It helps us read files from the classpath.
        var resolver =
                new PathMatchingResourcePatternResolver();

        // Find all .txt files inside resources/docs.
        //
        // classpath:docs/*.txt
        //
        // Only matching text files are loaded.
        Resource[] files =
                resolver.getResources("classpath:docs/*.txt");

        // Count how many documents we process.
        int count = 0;

        // Process each document one by one.
        for (Resource file : files) {

            // WHAT: Read the file content as text.
            // WHY: Our embedding model needs text input.
            //
            // UTF-8 helps read normal text and
            // supported special characters correctly.
            String text = new String(
                    file.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            // WHAT: Convert Java String into
            // a LangChain4j Document.
            //
            // WHY: The ingestor works with Document objects.
            Document doc = Document.from(text);

            // WHAT: Add the original filename as metadata.
            //
            // WHY: Metadata helps identify where
            // a document came from.
            //
            // Example:
            // source = "java.txt"
            //
            // Metadata can be useful for showing
            // document sources or filtering later.
            
			String filename = file.getFilename();
			

            // MOST IMPORTANT STEP: INGESTION
            //
            // This calls our configured ingestor.
            //
            // Internally:
            //
            // Document
            //    |
            //    v
            // Split into smaller chunks
            //    |
            //    v
            // Convert chunks into embeddings
            //    |
            //    v
            // Save embeddings and text in vector store
            //
            // After this, the document content
            // becomes searchable through RAG.
            String course="general";
            if(filename.startsWith("java-"))
            {
            	course= "java";
            }
            else if(filename.startsWith("python-"))
            {
            	course="python";
            }
            else if(filename.startsWith("devops-"))
            {
            	course="devops";
            }
            doc.metadata().put( "source",filename);
            doc.metadata().put("course", course);
            doc.metadata().put("category", "syllabus");
            
            
            ingestor.ingest(doc);

            count++;
        }

        // Print how many documents were processed.
        System.out.println(
                "[RAG] Ingested "
                        + count
                        + " document(s) into the vector store."
        );
    }

    public String ask(String question) {

        // AiServices handles the RAG flow
        // using our configured ContentRetriever.
        return assistant.answer(question);
    }
    
    public List<SearchResult> search(String question, String course) 
    {
        var questionEmbedding =
                embeddingModel.embed(question).content();
        
      Filter  courseFilter=metadataKey("course").isEqualTo(course);
//        Filter  courseFilter=metadataKey("course").isIn("java", "python", "devops");
        
    
        
       var request = EmbeddingSearchRequest.builder()
        .queryEmbedding(questionEmbedding)
        .filter(courseFilter)
        .maxResults(9)
//        .minScore(0.5)
        .build();
       
       
      var res= embeddingStore.search(request);
      
      return res.matches().stream()
      .map(match -> new SearchResult(
              match.embedded().text(),
              match.score(),
              match.embedded()
                      .metadata()
                      .getString("source")
      ))
      .toList();
       
    
    }

public List<SearchResult> intelligentSearch(String question) {

    // 1. Validate the question
    if (question == null || question.isBlank()) {
        throw new IllegalArgumentException(
                "Question cannot be empty");
    }

    // 2. LLM identifies the courses
    CourseSelections selection = analyzer.analyze(question);

    System.out.println("LLM selection: " + selection);

    // 3. Validate the LLM output
    Set<String> allowedCourses =
            Set.of("java", "python", "devops");

    List<String> courses =
            selection == null || selection.courses() == null
                    ? List.of()
                    : selection.courses().stream()
                        .filter(Objects::nonNull)
                        .map(s -> s.trim().toLowerCase(Locale.ROOT))
                        .filter(allowedCourses::contains)
                        .distinct()
                        .toList();

    // 4. No recognized course
    if (courses.isEmpty()) {
        return List.of();
    }

    // 5. Generate the question embedding once
    var questionEmbedding =
            embeddingModel.embed(question).content();

    List<SearchResult> results = new ArrayList<>();

    // 6. Retrieve chunks for each course separately
    for (String course : courses) {

        Filter filter = metadataKey("course")
                .isEqualTo(course);

        var request = EmbeddingSearchRequest.builder()
                .queryEmbedding(questionEmbedding)
                .filter(filter)
                .maxResults(3)
                .minScore(0.5)
                .build();

        var response = embeddingStore.search(request);

        // 7. Convert matches into search results
        for (var match : response.matches()) {

            results.add(new SearchResult(
                    match.embedded().text(),
                    match.score(),
                    match.embedded()
                            .metadata()
                            .getString("source")
            ));
        }
    }

    return results;
}




}
