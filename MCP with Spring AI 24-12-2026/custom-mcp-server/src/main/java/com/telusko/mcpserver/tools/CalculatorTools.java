package com.telusko.mcpserver.tools;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class CalculatorTools
{
    @McpTool(
            name= "add",
            description = "Add two numbers"
    )
    public double add(@McpToolParam(description = "First Number") double a,
                      @McpToolParam(description = "Second Number") double b)
    {
        System.out.println("MCP tool adding two numbers ");
        return a + b;
    }
    @McpTool(
            name= "multiply",
            description = "Multiply two numbers"
    )
    public double multiply(@McpToolParam(description = "First Number") double a,
                      @McpToolParam(description = "Second Number") double b)
    {
        System.out.println("MCP tool multiply two numbers ");
        return a * b;
    }
}
