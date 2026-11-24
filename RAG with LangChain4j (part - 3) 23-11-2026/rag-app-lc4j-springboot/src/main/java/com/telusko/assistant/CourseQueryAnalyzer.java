package com.telusko.assistant;

import com.telusko.service.CourseSelections;

import dev.langchain4j.service.UserMessage;

public interface CourseQueryAnalyzer
{ @UserMessage("""
        You are a course selection assistant.

        Identify which courses the user wants information about.

        Available courses:
        java, python, devops

        Rules:
        - Return lowercase course names.
        - If Java is mentioned, include java.
        - If Python is mentioned, include python.
        - If DevOps is mentioned, include devops.
        - If the user asks about all courses,
          return all three.
        - If the user asks about courses without
          specifying which one, return all three.
        - If the question is unrelated to courses,
          return an empty list.

        User question: {{it}}
        """)
	CourseSelections analyze(String question);

}
