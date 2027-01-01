# How to run my project:
- You must have JDK 25 or >=25
- MYSQL server
- Git to clone the repostiory

do git clone https://github.com/selimenver/Pazzar.git
cd pazzar

start your mysql server like this with xampp:
CREATE DATABASE pazzar;

application.properties must have:
spring.datasource.url=jdbc:mysql://localhost:3306/pazzar
spring.datasource.username=root
spring.datasource.password=

on windows just do .\mvnw.cmd spring-boot:run
once it starts, visit your localhost: http://localhost:8080/


## Inspiration
I basically inspired from a Turkish marketplace website called trendyol, i like the basic interface where you can access everything.
## What it does
You can register and login, put any item, buy the item, update and delete the items that you have created
## How we built it
I built it using Java, Spring Boot, Spring security, Spring JPA, MySQL, HTML, CSS, and javascript.

I built the backend with spring boot with controllers that handle HTTP method requests, services which contain the logic, repositories which communicate with MYSQL, and entities which are my database tables. 

In frontend, i used HTML to create the skeleton of the website, CSS to give it anatomy and javascript to give it the brain. Basically to handle user interactions and connect my backend logic to the frontend.
## Challenges we ran into
The biggest challange i ran into was probably the frontend and authorization (spring security). there was just way too many things to work and add at the same time, if i add something in backend i have to manage and add it in frontend, which i really dislike working with.
## Accomplishments that we're proud of
I'm honestly proud of learning spring boot further with this project, alongside seeing my CRUD work properly.
## What we learned
I learned to build:
RESTFUL apis with spring boot, Structure applications using controllers, services, repositories, and DTO, using spring JPA, implementing authorization with spring security, connecting frontend to backend, and how fullstack applications work under the hood.
## What's next for PAZZAR
I think i could add an actual checkout system, though i have no idea how to do that at the moment.

