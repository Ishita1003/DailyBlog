package com.dailytech;

import com.dailytech.user.AppUserRepository;
import com.dailytech.plan.StudyPlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

        @Autowired
        private StudyPlanRepository studyPlans;

        @Autowired
        private JdbcTemplate jdbcTemplate;

                @BeforeEach
                void clearAccountsBetweenTests() {
                        users.deleteAll();
                }

        @Test
        void csrfEndpointInitializesBrowserCookieAndReturnsToken() throws Exception {
                mockMvc.perform(get("/api/auth/csrf"))
                                .andExpect(status().isOk())
                                .andExpect(cookie().exists("XSRF-TOKEN"));
        }

    @Test
    void registrationHashesPasswordAndRejectsDuplicateEmail() throws Exception {
        String body = """
                {"email":"Learner@Example.com","password":"a-long-enough-password","displayName":"Learner"}
                """;

        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("learner@example.com"));

        var user = users.findByEmail("learner@example.com").orElseThrow();
        assertThat(user.getPasswordHash()).isNotEqualTo("a-long-enough-password");
        assertThat(passwordEncoder.matches("a-long-enough-password", user.getPasswordHash())).isTrue();

        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void loginCreatesSessionAndAllowsProtectedRequests() throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"session@example.com\",\"password\":\"a-long-enough-password\",\"displayName\":\"Sam\"}"))
                .andExpect(status().isOk());

        MvcResult login = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"session@example.com\",\"password\":\"a-long-enough-password\"}"))
                .andExpect(status().isOk())
                .andReturn();

        mockMvc.perform(get("/api/auth/me").session((org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Sam"));

        mockMvc.perform(get("/api/tracks").session((org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("software-engineering"));
    }

    @Test
    void protectedEndpointRejectsAnonymousRequest() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

        @Test
        void loginWithWrongPasswordReturnsUnauthorized() throws Exception {
                mockMvc.perform(post("/api/auth/register").with(csrf())
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content("{\"email\":\"wrong-password@example.com\",\"password\":\"a-long-enough-password\",\"displayName\":\"Learner\"}"))
                                .andExpect(status().isOk());

                mockMvc.perform(post("/api/auth/login").with(csrf())
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content("{\"email\":\"wrong-password@example.com\",\"password\":\"not-the-password\"}"))
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.detail").value("Email or password is incorrect."));
        }

                    @Test
                    void previewKeepsCurriculumOrderAndSavePersistsThePlan() throws Exception {
                        var session = createSignedInSession("planner@example.com");
                        String planRequest = planRequest(30, 2, "America/Los_Angeles");

                        mockMvc.perform(post("/api/study-plan/preview").session(session).with(csrf())
                                        .contentType(MediaType.APPLICATION_JSON).content(planRequest))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.trackSlug").value("software-engineering"))
                                .andExpect(jsonPath("$.scheduleComplete").value(true))
                                .andExpect(jsonPath("$.hasFitWarnings").value(false))
                                .andExpect(jsonPath("$.scheduledActivities").value(3))
                                .andExpect(jsonPath("$.days[0].activities[0].title").value("Foundations of programming"))
                                .andExpect(jsonPath("$.days[1].activities[0].title").value("Practice: first small program"));

                        assertThat(studyPlans.count()).isZero();

                        mockMvc.perform(post("/api/study-plan").session(session).with(csrf())
                                        .contentType(MediaType.APPLICATION_JSON).content(planRequest))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").isNumber())
                                .andExpect(jsonPath("$.timeZone").value("America/Los_Angeles"));

                        assertThat(studyPlans.count()).isEqualTo(1);
                        mockMvc.perform(get("/api/study-plan").session(session))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.days.length()").value(3));

                        mockMvc.perform(post("/api/study-plan").session(session).with(csrf())
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(planRequest(60, 2, "America/Los_Angeles")))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.dailyStudyMinutes").value(60));
                        assertThat(studyPlans.count()).isEqualTo(1);
                    }

                    @Test
                    void previewWarnsWhenDailyStudyTimeIsTooShort() throws Exception {
                        var session = createSignedInSession("short-time@example.com");

                        mockMvc.perform(post("/api/study-plan/preview").session(session).with(csrf())
                                        .contentType(MediaType.APPLICATION_JSON).content(planRequest(10, 1, "UTC")))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.scheduleComplete").value(true))
                                .andExpect(jsonPath("$.hasFitWarnings").value(true))
                                .andExpect(jsonPath("$.days[0].fitsAvailableTime").value(false))
                                .andExpect(jsonPath("$.warnings[0]").isNotEmpty());

                        assertThat(studyPlans.count()).isZero();
                    }

                    @Test
                    void previewWarnsWhenDurationCannotFitTheWholeCurriculum() throws Exception {
                        var session = createSignedInSession("short-plan@example.com");
                        for (int sequence = 4; sequence <= 35; sequence++) {
                                jdbcTemplate.update("""
                                                INSERT INTO curriculum_item (track_id, sequence_number, title, summary, estimated_minutes, activity_type)
                                                SELECT id, ?, ?, 'Extra topic for the short-duration test.', 5, 'STUDY'
                                                FROM track WHERE slug = 'software-engineering'
                                                """, sequence, "Extra test topic " + sequence);
                        }
                        try {
                                mockMvc.perform(post("/api/study-plan/preview").session(session).with(csrf())
                                                                .contentType(MediaType.APPLICATION_JSON).content(planRequest(5, 1, "UTC")))
                                                .andExpect(status().isOk())
                                                .andExpect(jsonPath("$.scheduleComplete").value(false))
                                                .andExpect(jsonPath("$.scheduledActivities").value(31))
                                                    .andExpect(jsonPath("$.warnings.length()").value(2));
                        } finally {
                                jdbcTemplate.update("DELETE FROM curriculum_item WHERE sequence_number > 3");
                        }
                    }

                    @Test
                    void invalidTimeZoneIsRejected() throws Exception {
                        var session = createSignedInSession("timezone@example.com");

                        mockMvc.perform(post("/api/study-plan/preview").session(session).with(csrf())
                                        .contentType(MediaType.APPLICATION_JSON).content(planRequest(30, 2, "Mars/Olympus")))
                                .andExpect(status().isBadRequest());
                    }

                    @Test
                    void learnerCanReadAndCompleteOnlyLessonsInTheirSavedPlan() throws Exception {
                        var session = createSignedInSession("lesson-reader@example.com");
                        mockMvc.perform(get("/api/learning").session(session)).andExpect(status().isNotFound());

                        mockMvc.perform(post("/api/study-plan").session(session).with(csrf())
                                        .contentType(MediaType.APPLICATION_JSON).content(planRequest(30, 2, "UTC")))
                                .andExpect(status().isOk());

                        Long firstItemId = jdbcTemplate.queryForObject(
                                "SELECT id FROM curriculum_item WHERE sequence_number = 1", Long.class);
                        mockMvc.perform(get("/api/learning").session(session))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.completedLessons").value(0))
                                .andExpect(jsonPath("$.totalLessons").value(3))
                                .andExpect(jsonPath("$.nextLesson.title").value("Foundations of programming"))
                                .andExpect(jsonPath("$.nextLesson.content").value("Test lesson content for Foundations of programming"));

                        mockMvc.perform(post("/api/learning/" + firstItemId + "/complete").session(session).with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.completedLessons").value(1))
                                .andExpect(jsonPath("$.nextLesson.title").value("Practice: first small program"));

                        mockMvc.perform(post("/api/learning/" + firstItemId + "/complete").session(session).with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.completedLessons").value(1));

                        var otherSession = createSignedInSession("other-learner@example.com");
                        mockMvc.perform(post("/api/learning/" + firstItemId + "/complete").session(otherSession).with(csrf()))
                                .andExpect(status().isNotFound());
                    }

                    private org.springframework.mock.web.MockHttpSession createSignedInSession(String email) throws Exception {
                        mockMvc.perform(post("/api/auth/register").with(csrf())
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("{\"email\":\"" + email + "\",\"password\":\"a-long-enough-password\",\"displayName\":\"Planner\"}"))
                                .andExpect(status().isOk());
                        MvcResult login = mockMvc.perform(post("/api/auth/login").with(csrf())
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("{\"email\":\"" + email + "\",\"password\":\"a-long-enough-password\"}"))
                                .andExpect(status().isOk())
                                .andReturn();
                        return (org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false);
                    }

                    private String planRequest(int dailyMinutes, int durationMonths, String timeZone) {
                        ZoneId zone = ZoneId.getAvailableZoneIds().contains(timeZone) ? ZoneId.of(timeZone) : ZoneId.of("UTC");
                        return "{\"trackSlug\":\"software-engineering\",\"durationMonths\":" + durationMonths
                                + ",\"dailyStudyMinutes\":" + dailyMinutes + ",\"timeZone\":\"" + timeZone
                                + "\",\"startDate\":\"" + LocalDate.now(zone) + "\"}";
                    }
}
