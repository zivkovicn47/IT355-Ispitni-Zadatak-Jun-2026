package com.metropolitan.it355.ispit;

import com.metropolitan.it355.ispit.model.Role;
import com.metropolitan.it355.ispit.model.User;
import com.metropolitan.it355.ispit.repository.CourtRepository;
import com.metropolitan.it355.ispit.repository.ReservationRepository;
import com.metropolitan.it355.ispit.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class IntegrationAuthTests {

    private MockMvc mvc;

    @Autowired
    private WebApplicationContext wac;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourtRepository courtRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        this.mvc = MockMvcBuilders.webAppContextSetup(this.wac).apply(springSecurity()).build();
        reservationRepository.deleteAll();
        courtRepository.deleteAll();
        userRepository.deleteAll();

        User manager = new User();
        manager.setUsername("manager");
        manager.setPassword(passwordEncoder.encode("pass"));
        manager.setRole(Role.MANAGER);
        userRepository.save(manager);

        User player = new User();
        player.setUsername("player");
        player.setPassword(passwordEncoder.encode("pass"));
        player.setRole(Role.PLAYER);
        userRepository.save(player);
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("username", username, "password", password));
        String content = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Map<String, String> resp = objectMapper.readValue(content, new TypeReference<Map<String, String>>() {});
        return resp.get("token");
    }

    @Test
    void playerCannotCreateCourt_butManagerCan() throws Exception {
        String playerToken = loginAndGetToken("player", "pass");
        String managerToken = loginAndGetToken("manager", "pass");

        String courtJson = objectMapper.writeValueAsString(Map.of(
                "number", "C1",
                "courtType", "SLJAKA",
                "hasLights", true,
                "description", "Test court"
        ));

        mvc.perform(post("/api/courts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courtJson)
                        .header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/courts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courtJson)
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk());
    }

    @Test
    void playerCanCreateReservation_andManagerCanApproveIt() throws Exception {
        String playerToken = loginAndGetToken("player", "pass");
        String managerToken = loginAndGetToken("manager", "pass");

        String courtJson = objectMapper.writeValueAsString(Map.of(
                "number", "C2",
                "courtType", "SLJAKA",
                "hasLights", true,
                "description", "Manager court"
        ));

        String courtResponse = mvc.perform(post("/api/courts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courtJson)
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Map<String, Object> createdCourt = objectMapper.readValue(courtResponse, new TypeReference<Map<String, Object>>() {});
        Integer courtId = (Integer) createdCourt.get("id");
        assertThat(courtId).isNotNull();

        String reservationJson = objectMapper.writeValueAsString(Map.of(
                "courtId", courtId.longValue(),
                "date", LocalDate.now().plusDays(1).toString(),
                "start", "10:00",
                "end", "11:00"
        ));

        String reservationResponse = mvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationJson)
                        .header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Map<String, Object> reservation = objectMapper.readValue(reservationResponse, new TypeReference<Map<String, Object>>() {});
        Integer reservationId = (Integer) reservation.get("id");
        assertThat(reservationId).isNotNull();
        assertThat(reservation.get("status")).isEqualTo("PENDING");

        String statusUpdateResponse = mvc.perform(put("/api/reservations/" + reservationId + "/status")
                        .param("status", "APPROVED")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Map<String, Object> approvedReservation = objectMapper.readValue(statusUpdateResponse, new TypeReference<Map<String, Object>>() {});
        assertThat(approvedReservation.get("status")).isEqualTo("APPROVED");
    }
}

