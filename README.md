# Description

This is the solution for a take-home assignment.

This project uses Java 21 with Spring Boot 4.

The LLM prompts I used are documented in the `prompts` folder. I used GPT Codex 5.3 and Claude Sonnet 4.6 models. In some cases I used LLMs for 
business logic, but I mostly used it to generate tests.

Of course after generation I read through all the code and fixed/modified it as needed.

# Task Solutions

## Task 1

I decided to load the CSV data into H2 in-memory database, 
which on one hand lets me use the capability of JPA/Hibernate for an easier development, on the other hand it will be easier 
to migrate the CSV data to a proper database in the long-term.

For this part I used AI to generate the entities with bean validation in mind. I fixed some inaccuracies after the generated entity models 
and later added bidirectional associations to a Member and Survey classes. Also optimized the entities during a later refactor.

I used a CommandLineRunner class to read in the CSV data.

## Task 2

I used Web MVC and defined a REST API endpoint for each task.

In the Controller classes I added a comment to each endpoint to indicate the task it solves. E.g.: `// Task 1a`

The endpoints use offset pagination (using slices) in order to handle larger quantities of data. 

Example endpoint paths when running the application on localhost:
* First page, default page size: `GET http://localhost:8080/api/v1/survey/10/completed-by`
* With pagination parameters: `GET http://localhost:8080/api/v1/survey/10/completed-by?size=10&page=0`

I made some assumptions while solving the tasks, that in a workplace situation should be discussed with the Product Owner:
1. I assumed that a survey can be filled out once by a member, so I considered survey_id, member_id columns in Participation to be a composite key.
2. In Task 2d I assumed that "not participated" also involves members who have no related participation entries.
3. In Task 2e in the case of no lengths (null everywhere) associated with the given participations related to a survey then the average length of time is returned as null.

## Additional Work

At the end I added integration tests for both controllers and refactored the codebase and 
also improved performance with Lazy loading in the Participation entity.