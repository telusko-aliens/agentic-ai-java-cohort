package com.telusko.mcpserver.tools;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class CourseTools
{
    // Sample prices for this demo, not real Telusko course fees.
    private final Map<String, Integer> courses = Map.of(
            "Java", 3999,
            "Spring Boot", 5999,
            "Agentic AI", 14999,
            "DevOps", 9999
    );

    // Tool without parameters.

    @McpTool(
            name = "listCourses",
            description = "List all available courses"
    )
    public List<String> listCourses() {

        System.out.println("MCP TOOL: listCourses");

        // Return available course names.
        return courses.keySet()
                .stream()
                .sorted()
                .toList();
    }

    // Tool with a parameter.

    @McpTool(
            name = "getCoursePrice",
            description = "Get the price of a course in Indian rupees"
    )
    public String getCoursePrice(

            @McpToolParam(
                    description = "Name of the course"
            )
            String courseName) {

        System.out.println("MCP TOOL: getCoursePrice " + courseName);

        // Search for the course.
        // Ignore uppercase and lowercase differences.

        for (var entry : courses.entrySet()) {

            if (entry.getKey().equalsIgnoreCase(courseName)) {

                return entry.getKey()
                        + " costs INR "
                        + entry.getValue();
            }
        }

        // Return meaningful information if not found.

        return "Course not found: " + courseName;
    }

}
