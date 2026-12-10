# SET-Green

4060 Capstone Project

![img](https://i.imgur.com/Jt9SGt6.jpg)


Set Green Soccer Scheduling System

	System Link: [http://setgscheduling.s3-website.us-east-2.amazonaws.com/]



The system manages game scheduling for School Representatives and Referee Assignors. 
By sending invites through the system, the scheduling process is streamlined. The system
was made with the user in mind and provides a user-friendly way to digitally keep up with 
the schedule.


- The system allows for a Scheduling representative to send a game invite directyly to an opponent.
- The request includes the preferred date, time, and location of the match.
- The opponent can then choose to accept or decline the match. 
- If declined, the two parties can work out a better arrangement.
- If approved, the game is sent to the Referee  Assignor for official apporval.
- If the assinor is in a position to provide Referees for the match, the game will be approved and
added to the master schedule.
- If not, the two teams must make an arrangement to find a better time. 

###### Project Participants:
1. [Sonam Gurung](https://www.linkedin.com/in/helloiamsonam/)  

2. Brendon Lebaron  

3. Marissa Mizell  

4. Nischal Dhakal  

5. Darius Washington  



## About the repo

| Folder | What it is |
| --- | --- |
| `SET-Green Capstone Project/` | Backend: Spring Boot 4.2 REST API on Java 21 (JPA, Spring Security with JWT, mail) |
| `front-end-with-react/` | Frontend: React 19 single-page app built with Vite, Ant Design 6 and FullCalendar |

### Requirements

- JDK 21 or newer
- Node.js 22.22 or newer
- MySQL 8 for production (the `dev` profile uses an in-memory H2 database instead)

### Run the backend locally (no database needed)

```bash
cd "SET-Green Capstone Project"
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

The `dev` profile starts on http://localhost:8080 with an in-memory database, imports the
North Louisiana team list and creates the admin `admin@setgreen.local` / `ChangeMe123!`.
Emails are written to the log instead of being sent. API docs are at
http://localhost:8080/swagger-ui.html.

### Run the frontend

```bash
cd front-end-with-react
npm install
npm run dev
```

Open http://localhost:5173. Set `VITE_API_BASE_URL` (see `.env.example`) if the API is not on
`http://localhost:8080`.

### Production configuration

Nothing secret lives in the repository. The backend reads these environment variables:

| Variable | Purpose |
| --- | --- |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | MySQL connection, e.g. `jdbc:mysql://localhost:3306/setgreen` |
| `DDL_AUTO` | Hibernate schema mode (default `update`) |
| `JWT_SECRET` | **Required.** At least 64 random bytes, e.g. `openssl rand -base64 64` |
| `JWT_EXPIRATION` | Token lifetime (default `24h`) |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` | SMTP for invites and password resets |
| `FRONTEND_URL` | Public URL of the frontend, used in email links |
| `CORS_ALLOWED_ORIGINS` | Comma-separated origins allowed to call the API |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | First admin account, created only if it does not exist |
| `TEAM_FILES` | Team CSVs to import at startup (default `classpath:data/North Louisiana.csv`) |
| `API_DOCS_ENABLED` | Expose Swagger UI (default `false`) |

### Tests

```bash
cd "SET-Green Capstone Project" && ./mvnw verify
cd front-end-with-react && npm run lint && npm test && npm run build
```

GitHub Actions runs the same checks on every push and pull request, and Dependabot keeps
Maven, npm and Actions dependencies current.
