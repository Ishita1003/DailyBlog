package com.dailytech;

import com.dailytech.user.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired AppUserRepository users;
    @Autowired PasswordEncoder passwordEncoder;

    @Test
    void registrationHashesPasswordAndNormalizesEmail() throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"Learner@Example.com\",\"password\":\"a-long-enough-password\",\"displayName\":\"Learner\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("learner@example.com"));
        var user = users.findByEmail("learner@example.com").orElseThrow();
        assertThat(user.getPasswordHash()).isNotEqualTo("a-long-enough-password");
        assertThat(passwordEncoder.matches("a-long-enough-password", user.getPasswordHash())).isTrue();
    }

    @Test
    void registrationRejectsDuplicateEmail() throws Exception {
        String body = "{\"email\":\"same@example.com\",\"password\":\"a-long-enough-password\",\"displayName\":\"Learner\"}";
        mockMvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
    }

    @Test
    void loginAllowsAccessToProtectedEndpoints() throws Exception {
        register("session@example.com");
        MvcResult login = mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"session@example.com\",\"password\":\"a-long-enough-password\"}"))
                .andExpect(status().isOk()).andReturn();
        var session = (org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false);
        mockMvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.displayName").value("Learner"));
        mockMvc.perform(get("/api/tracks").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$[0].slug").value("software-engineering"));
    }

    @Test
    void anonymousRequestsCannotReadCurrentUserOrTracks() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/tracks")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        register("wrong@example.com");
        mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"wrong@example.com\",\"password\":\"not-the-password\"}"))
                .andExpect(status().isUnauthorized());
    }

    private void register(String email) throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"a-long-enough-password\",\"displayName\":\"Learner\"}"))
                .andExpect(status().isOk());
    }
}
