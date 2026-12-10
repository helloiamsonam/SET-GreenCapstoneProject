package com.setgreen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.StreamSupport;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;
import com.setgreen.model.Role;
import com.setgreen.model.RoleName;
import com.setgreen.model.Teams;
import com.setgreen.model.User;
import com.setgreen.repositories.TeamsRepo;
import com.setgreen.repositories.UserRepo;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SetgreenApplicationTests {

    private static final String PASSWORD = "SchedulerPass123!";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private TeamsRepo teamsRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private Teams team1;
    private Teams team2;

    @BeforeEach
    void setUp() {
        List<Teams> teams = StreamSupport.stream(teamsRepo.findAll().spliterator(), false).toList();
        team1 = teams.stream().filter(t -> t.getTmName().equals("TEAM TEST 1")).findFirst().orElseThrow();
        team2 = teams.stream().filter(t -> t.getTmName().equals("TEAM TEST 2")).findFirst().orElseThrow();
        scheduler("coach1@test.local", team1);
        scheduler("coach2@test.local", team2);
    }

    @Test
    void importsTeamsAndCreatesAdminOnStartup() {
        assertThat(team1.getSchool().getDistrict().getDistrictName()).isEqualTo("North Louisiana");
        assertThat(userRepo.findByEmail("admin@test.local").hasVerifiedEmail()).isTrue();
    }

    @Test
    void protectedEndpointsNeedAToken() throws Exception {
        mvc.perform(post("/api/game/get/all")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/find/email").contentType(MediaType.APPLICATION_JSON)
                .content("{\"data\":\"admin@test.local\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void removedDebugEndpointsAreGone() throws Exception {
        String admin = login("admin@test.local", "AdminPass123!");
        mvc.perform(get("/api/test/showUser").header("Authorization", admin)).andExpect(status().isNotFound());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin@test.local\",\"password\":\"nope\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void passwordHashesAreNeverReturned() throws Exception {
        String admin = login("admin@test.local", "AdminPass123!");
        mvc.perform(get("/api/admin/users").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]", not(hasKey("password"))))
                .andExpect(jsonPath("$[0]", not(hasKey("resetTokenHash"))));
    }

    @Test
    void schedulersCannotListUsersOrLookUpOthers() throws Exception {
        String coach1 = login("coach1@test.local", PASSWORD);
        mvc.perform(get("/api/admin/users").header("Authorization", coach1)).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/find/email").header("Authorization", coach1)
                .contentType(MediaType.APPLICATION_JSON).content("{\"data\":\"coach2@test.local\"}"))
                .andExpect(jsonPath("$.httpStatusCode").value(403));
        mvc.perform(post("/api/auth/find/email").header("Authorization", coach1)
                .contentType(MediaType.APPLICATION_JSON).content("{\"data\":\"coach1@test.local\"}"))
                .andExpect(jsonPath("$.httpStatusCode").value(202))
                .andExpect(jsonPath("$.result.roles[0].school.id").value(team1.getSchool().getId()));
    }

    @Test
    void onlyTheAwaySchoolCanAcceptAGameRequest() throws Exception {
        String coach1 = login("coach1@test.local", PASSWORD);
        String coach2 = login("coach2@test.local", PASSWORD);
        String when = LocalDateTime.now().plusDays(7).withHour(18).withMinute(0)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String game = """
                {"hometeamId": %d, "awayteamId": %d, "hometeam": "%s", "awayteam": "%s",
                 "location": "Field 1", "time": "%s", "duration": 90}
                """.formatted(team1.getId(), team2.getId(), team1.getTmName(), team2.getTmName(), when);

        // Coach 2 cannot request a game as the home team of another school.
        mvc.perform(post("/api/game/save").header("Authorization", coach2)
                .contentType(MediaType.APPLICATION_JSON).content(game))
                .andExpect(jsonPath("$.httpStatusCode").value(403));

        String saved = mvc.perform(post("/api/game/save").header("Authorization", coach1)
                        .contentType(MediaType.APPLICATION_JSON).content(game))
                .andExpect(jsonPath("$.httpStatusCode").value(202))
                .andExpect(jsonPath("$.result.urequester").value("coach1@test.local"))
                .andExpect(jsonPath("$.result", not(hasKey("URequester"))))
                .andExpect(jsonPath("$.result", not(hasKey("uRequester"))))
                .andExpect(jsonPath("$.result.time").value(when))
                .andExpect(jsonPath("$.result.awayAccepted").value(false))
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(saved, "$.result.id");

        // The requesting (home) school cannot accept its own request.
        mvc.perform(post("/api/game/accept").header("Authorization", coach1)
                .contentType(MediaType.APPLICATION_JSON).content("{\"id\":" + id + "}"))
                .andExpect(jsonPath("$.httpStatusCode").value(403));
        mvc.perform(post("/api/game/accept").header("Authorization", coach2)
                .contentType(MediaType.APPLICATION_JSON).content("{\"id\":" + id + "}"))
                .andExpect(jsonPath("$.httpStatusCode").value(202));

        // An assignor/admin then approves it for the master schedule.
        String admin = login("admin@test.local", "AdminPass123!");
        mvc.perform(post("/api/admin/game/verify").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"id\":" + id + "}"))
                .andExpect(jsonPath("$.httpStatusCode").value(202));
        mvc.perform(post("/api/game/get/all/arbiter").header("Authorization", admin))
                .andExpect(jsonPath("$.result.data").value(org.hamcrest.Matchers.containsString("ARBITER NAME TEST 1")));
    }

    @Test
    void passwordResetNeedsAValidToken() throws Exception {
        mvc.perform(post("/api/auth/forgotPassword").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"nobody@test.local\"}"))
                .andExpect(jsonPath("$.httpStatusCode").value(202));
        mvc.perform(post("/api/auth/resetPassword").contentType(MediaType.APPLICATION_JSON)
                .content("{\"accessKey\":\"guess\",\"newPassword\":\"Whatever123!\"}"))
                .andExpect(jsonPath("$.httpStatusCode").value(400));
    }

    private void scheduler(String email, Teams team) {
        if (userRepo.existsByEmail(email)) {
            return;
        }
        User u = new User();
        u.setEmail(email);
        u.setFirstname("Coach");
        u.setLastname(email);
        u.setPassword(passwordEncoder.encode(PASSWORD));
        u.setVerified(true);
        Role role = new Role(RoleName.USER);
        role.setSchool(team.getSchool());
        u.setRoles(new HashSet<>(Set.of(role)));
        userRepo.save(u);
    }

    private String login(String user, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(user, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }
}
