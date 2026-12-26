package com.telusko.mcpserver.tools;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Component
public class DateTimeTools
{
    @McpTool(
            name = "getCurrentTime",
            description = "Get the current date and time in a timezone"
    )
    public String getCurrentTime(@McpToolParam(description = "IANA timezone such as Asia/Kolkata")
            String timezone) {

        System.out.println("MCP TOOL: Timezone = " + timezone);

        try {
            return ZonedDateTime
                    .now(ZoneId.of(timezone))
                    .toString();

        } catch (DateTimeException e)
        {
            // Handle invalid model-generated arguments.
            return "Invalid timezone: " + timezone;
        }
    }
}
