# Quiz Management System (with Admin Authentication)

- Admin credentials (in-memory):
  - username: **admin**
  - password: **adminpass**

## Run
1. Java 8 + Maven
2. mvn spring-boot:run
3. Public: http://localhost:8080/
4. Admin: http://localhost:8080/login  (use admin/adminpass)
5. H2 console: http://localhost:8080/h2-console (JDBC URL: jdbc:h2:mem:quizdb)
