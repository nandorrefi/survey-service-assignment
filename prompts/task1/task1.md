I mostly used Sonnet Claude 4.6 and GPT 5.3 Codex.

First I generated the JPA entities with validation.  

![img_2.png](img_2.png)

Then generated @DataJpaTest for each entity. The LLM added the repositories and the tests for the entities. Originally the AI named the files like "MemberDataJpaTest", I renamed them to "MemberIT", "ParticipationIT" and so on then added surefire and failsafe to improve on the Maven build cycle.

![img_1.png](img_1.png)

For better readability I like to use the builder pattern so I added the @Builder annotation to the entity classes and refactored the test cases. Then I added some additional asserts manually and some additional test cases.

![img.png](img.png)

My plan was to read the CSV data into the in-memory H2 database so I prepared a CommandLineRunner implementation that I named BootstrapData, I prepared the repositories and left the "run" method implementation empty. To read in the CSV files I used the Apache Commons CSV library for its ease of use. Then wrote a prompt to generate the CSV loading logic.

![img_3.png](img_3.png)

Then I prompted to create integration tests. I manually copy-pasted the data to the test resources package to separate the production and test data, added bootstrap profile config to reduce hibernate logging for time efficiency, also added @TestInstance(TestInstance.Lifecycle.PER_CLASS) to load the data only once and run all the tests on the loaded data. 

![img_4.png](img_4.png)