package com.Resume.ResumeAnalyzerApp.ai.prompt;

import org.springframework.stereotype.Component;

@Component
public class ResumePromptBuilder
{
    public String buildPrompt(String sectionName, String sectionContent)
    {
        return switch (sectionName)
        {
            case "Summary" -> summaryPrompt(sectionContent);
            
            case "Education" -> educationPrompt(sectionContent);

            case "Experience" -> experiencePrompt(sectionContent);

            case "Projects" -> projectPrompt(sectionContent);

            case "Skills" -> skillsPrompt(sectionContent);

            case "Soft Skills" -> softSkillsPrompt(sectionContent);

            case "Certifications" -> certificationPrompt(sectionContent);

            case "Links" -> linksPrompt(sectionContent);

            case "Coding Profiles" -> codingProfilePrompt(sectionContent);

            case "Achievements" -> achievementsPrompt(sectionContent);

            case "Extracurricular Activities" -> extracurricularPrompt(sectionContent);

            case "Publications" -> publicationsPrompt(sectionContent);

            case "Languages" -> languagesPrompt(sectionContent);

            case "Interests" -> interestsPrompt(sectionContent);
            
            default -> genericPrompt(sectionName, sectionContent);
        };
    }
    private String summaryPrompt(String text)
    {
        return """
            Extract the candidate's professional summary and any explicitly mentioned technical skills or tools.

            The summary may appear under headings such as:
            - Summary
            - Professional Summary
            - Career Summary
            - Profile
            - About Me
            - Objective
            - Career Objective

            Return ONLY valid JSON.

            Expected JSON:

            {
              "summary": "",
              "technologies": []
            }

            Rules:
            - "summary": Extract the full summary/objective text without deleting technology names from it.
            - "technologies": Extract any technical tools, programming languages, frameworks, databases, or cloud platforms explicitly mentioned in the summary text.
            - Preserve original wording.

            Resume Section:
            %s
            """.formatted(text);
    }

    private String educationPrompt(String text)
    {
        return """
          Extract all education details.

          Return ONLY valid JSON.

          Expected JSON:

          [
            {
              "institution":"",
              "degree":"",
              "fieldOfStudy":"",
              "cgpa":"",
              "startDate":"",
              "endDate":""
            }
          ]

          Resume Section:
          %s
          """.formatted(text);
              }

    private String experiencePrompt(String text)
    {
      return """
          Extract all work experiences.

          Return ONLY valid JSON.

          Expected JSON:

          [
            {
              "company":"",
              "role":"",
              "location":"",
              "startDate":"",
              "endDate":"",
              "description":"",
              "technologies":[]
            }
          ]

          Rules:
          - "technologies": Extract technical tools, programming languages, databases, frameworks, or cloud platforms used in this work experience.
          - Do not remove technology names from the description.

          Resume Section:
          %s
          """.formatted(text);
              }

    private String projectPrompt(String text)
      {
        return """
          Extract all projects from the resume section.

          Return ONLY valid JSON and use this exact schema structure:

          [
            {
              "name": "",
              "description": "",
              "technologies": [
                ""
              ],
              "features": [
                ""
              ],
              "keywords": [
                ""
              ]
            }
          ]

          Extraction Rules:
          1. **description**: Extract the full, complete description of the project, including all bullet points, details, metrics, and milestones. Do not summarize, shorten, or truncate the description. Preserve the original wording.
          2. **technologies**: Extract actual languages, frameworks, databases, tools, platforms, and libraries explicitly supported by the project text (e.g. Java, Spring Boot, MySQL, Redis, Kafka, Docker, JWT).
          3. **features**: Extract actual functionality implemented by the project (e.g. REST API, Authentication, Authorization, CRUD, Caching, Appointment Booking, File Upload, Search, Payment Processing).
          4. **keywords**: Extract important role-relevant concepts explicitly supported by the project description (e.g. Backend Development, Scalability, Real-Time Processing, Security).

          Do not hallucinate technologies, features, or keywords. If information is not supported by the project text, return an empty array.

          Resume Section:
          %s
          """.formatted(text);
      }

    private String skillsPrompt(String text)
    {
      return """
      Normalize all extracted technical skills to their canonical industry-standard names.

      Examples:

      JS, Java Script → JavaScript

      TS → TypeScript

      Springboot, Spring-Boot → Spring Boot

      ReactJS, React.js → React

      Node, NodeJS → Node.js

      Postgres → PostgreSQL

      MySql → MySQL

      MS SQL → Microsoft SQL Server

      OS → Operating System

      AI → Artificial Intelligence

      ML → Machine Learning

      DL → Deep Learning

      NLP → Natural Language Processing

      CV → Computer Vision

      RESTful APIs, REST Services → REST API

      AWS EC2 → Amazon EC2

      AWS S3 → Amazon S3

      K8s → Kubernetes

      Docker Container → Docker

      GitHub Actions → GitHub Actions

      CI/CD Pipeline → CI/CD

      OS → Operating Systems      

      OOP → Object Oriented Programming

      DBMS → Database Managment System

      Do not invent skills.

      Do not expand abbreviations unless they clearly represent a well-known technology.

      Always return the canonical form.
          Extract every technical skill including CS Fundamentals.

          Return ONLY valid JSON.

          Example:

          [
              "Java",
              "Spring Boot",
              "Docker",
              "AWS",
              "Kafka"
              "Data Strucutres"
              "Operating Systems(OS)"
              "Database Managment Systems(DBMS)"
          ]

          Resume Section:
          %s
          """.formatted(text);
              }

    private String certificationPrompt(String text)
    {
      return """
          Extract certifications and any technologies directly associated with them (e.g. AWS, Java, Azure, Kubernetes).

          Return ONLY valid JSON.

          Example:

          [
            {
              "name":"",
              "issuer":"",
              "date":"",
              "technologies":[]
            }
          ]

          Rules:
          - "technologies": Only extract technologies directly associated with or explicitly represented by the certification. Do not infer unrelated technologies.

          Resume Section:
          %s
          """.formatted(text);
              }

    private String linksPrompt(String text)
    {
      return """
          Extract all links.

          Return ONLY valid JSON.

          Example:

          [
            {
              "label":"GitHub",
              "url":"https://github.com/..."
            }
          ]

          Resume Section:
          %s
          """.formatted(text);
              }

    private String genericPrompt(String section, String text)
    {
        return """
          Extract structured information from the following resume section.

          Section Name:
          %s

          Return ONLY valid JSON.

          Resume Section:
          %s
          """.formatted(section, text);
    }

    private String codingProfilePrompt(String text)
    {
        return """
            Extract all coding profiles.

            Return ONLY valid JSON.

            Expected JSON:

            [
              {
                "platform":"",
                "username":"",
                "profileUrl":"",
                "rating":"",
                "maxRating":"",
                "rank":"",
                "solvedProblems":""
              }
            ]

            Rules:
            - Extract only coding platform profiles such as LeetCode, Codeforces, CodeChef, GeeksforGeeks, HackerRank, HackerEarth, AtCoder, TopCoder, Coding Ninjas, InterviewBit, SPOJ, CSES, etc.
            - If any field is not mentioned, return an empty string ("").
            - Do not infer or hallucinate values.
            - Return ONLY valid JSON.

            Resume Section:
            %s
            """.formatted(text);
    }

    private String softSkillsPrompt(String text)
    {
        return """
            Extract soft skills from the text.

            Return ONLY valid JSON.

            Expected JSON:
            ["Teamwork", "Leadership", "Communication"]

            Resume Section:
            %s
            """.formatted(text);
    }

    private String achievementsPrompt(String text)
    {
        return """
            Extract all achievements, honors, awards, scholarships, rankings, recognitions, or milestones.

            Return ONLY valid JSON.

            Expected JSON:

            [
              {
                "achievement":""
              }
            ]
            Resume Section:
            %s
            """.formatted(text);
    }

    private String extracurricularPrompt(String text)
    {
        return """
            Extract extracurricular activities, leadership roles, volunteer work, community service, and positions of responsibility.

            Return ONLY valid JSON.

            Expected JSON:
            ["Volunteer Coordinator", "Student Club Lead"]

            Resume Section:
            %s
            """.formatted(text);
    }

    private String publicationsPrompt(String text)
    {
        return """
            Extract publications, research papers, conference papers, journals, or patents.

            Return ONLY valid JSON.

            Expected JSON:
            ["Research Paper on X"]

            Resume Section:
            %s
            """.formatted(text);
    }

    private String languagesPrompt(String text)
    {
        return """
            Extract spoken or written languages and proficiency levels if mentioned.

            Return ONLY valid JSON.

            Expected JSON:
            ["English", "Hindi"]

            Resume Section:
            
            %s
            """.formatted(text);
    }

    private String interestsPrompt(String text)
    {
        return """
            Extract hobbies, interests, and personal interests.

            Return ONLY valid JSON.

            Expected JSON:
            ["Reading", "Photography"]

            Resume Section:
            %s
            """.formatted(text);
    }
}