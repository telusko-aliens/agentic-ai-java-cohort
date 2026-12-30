package com.telusko.postgresmcp.web;

import com.telusko.postgresmcp.service.SalesService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SalesController
{
    private final SalesService salesService;

    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam("question") String question) {

        return salesService.ask(question);
    }

    // Display discovered MCP tools
    @GetMapping("/tools")
    public List<String> tools() {

        return salesService.tools();
    }
}
