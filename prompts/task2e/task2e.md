At first I wanted to go with simple constants to name Statuses, but then decided to refactor the code using an enum class with id and name properties.

Since this is a lots small change with an easy pattern I prompted the LLM to do it.

![img.png](img.png)
![img_1.png](img_1.png)

And additional tests. Also added a test manually to test for empty participant list in SurveyService.
![img_2.png](img_2.png)