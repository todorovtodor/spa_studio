package com.spawellness;

import com.jayway.jsonpath.JsonPath;
import com.spawellness.model.Admin;
import com.spawellness.model.Receptionist;
import com.spawellness.model.Specialist;
import com.spawellness.service.MailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** A receptionist works inside their own studio only; plus the error format of the central exception handler. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestData.class)
class StudioScopeIntegrationTest extends PostgresTest {

    @Autowired MockMvc mvc;
    @Autowired TestData data;
    @MockitoBean MailService mailService;

    Specialist ownSpecialist;   // same studio as the receptionist
    Specialist otherSpecialist; // another studio
    Receptionist receptionist;
    String token;

    @BeforeEach
    void setUp() throws Exception {
        ownSpecialist = data.specialist();
        otherSpecialist = data.specialist();
        receptionist = data.receptionistOf(ownSpecialist.getSpaStudio());
        token = bearer(receptionist.getEmail());
    }

    private String bearer(String email) throws Exception {
        String json = mvc.perform(post("/api/login/").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + TestData.PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(json, "$.token");
    }

    private String scheduleBody() {
        return "[{\"date\":\"" + LocalDate.now().plusDays(3) + "\",\"startTime\":\"10:00\",\"endTime\":\"12:00\"}]";
    }

    private String treatmentBody(Specialist specialist) {
        return "{\"name\":\"" + TestData.unique("Facial") + "\",\"description\":\"d\",\"duration\":30,\"price\":\"20\","
                + "\"specialists\":[{\"id\":\"" + specialist.getId() + "\"}]}";
    }

    @Test
    void seesOnlySpecialistsOfOwnStudio() throws Exception {
        mvc.perform(get("/api/user/" + ownSpecialist.getId()).header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(get("/api/user/" + otherSpecialist.getId()).header("Authorization", token))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/appointment/specialist/" + otherSpecialist.getId()).header("Authorization", token))
                .andExpect(status().isForbidden());
    }

    @Test
    void managesSchedulesOnlyInOwnStudio() throws Exception {
        mvc.perform(post("/api/schedule/" + ownSpecialist.getId()).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(scheduleBody()))
                .andExpect(status().isOk());
        mvc.perform(post("/api/schedule/" + otherSpecialist.getId()).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(scheduleBody()))
                .andExpect(status().isForbidden());
    }

    @Test
    void managesTreatmentsOnlyWithOwnSpecialists() throws Exception {
        mvc.perform(post("/api/treatment/create").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(treatmentBody(ownSpecialist)))
                .andExpect(status().isOk());
        mvc.perform(post("/api/treatment/create").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(treatmentBody(otherSpecialist)))
                .andExpect(status().isForbidden());
    }

    @Test
    void cannotTouchAnotherStudioOrItsStaff() throws Exception {
        Long otherStudio = otherSpecialist.getSpaStudio().getId();
        mvc.perform(put("/api/spa-studio/" + otherStudio).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"x\",\"address\":\"y\",\"managerEmail\":\"z@test.bg\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/user/" + otherSpecialist.getId()).header("Authorization", token))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/user/specialist").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"n\",\"email\":\"" + TestData.unique("s") + "@test.bg\",\"password\":\"Secret123!\","
                                + "\"phone\":\"0888\",\"spaStudioId\":" + otherStudio + ",\"profession\":\"1\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void canDeleteOwnSpecialist() throws Exception {
        Specialist leaving = data.specialistIn(ownSpecialist.getSpaStudio());
        mvc.perform(delete("/api/user/" + leaving.getId()).header("Authorization", token)).andExpect(status().isOk());
    }

    @Test
    void errorsHaveProperStatusAndAMessage() throws Exception {
        Admin admin = data.admin();
        String adminToken = bearer(admin.getEmail());

        mvc.perform(delete("/api/schedule/999999").header("Authorization", adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
        mvc.perform(post("/api/schedule/" + ownSpecialist.getId()).header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content("not json"))
                .andExpect(status().isBadRequest());
        // a profession still used by a specialist cannot be deleted
        mvc.perform(delete("/api/profession/" + ownSpecialist.getProfession().getId()).header("Authorization", adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }
}
