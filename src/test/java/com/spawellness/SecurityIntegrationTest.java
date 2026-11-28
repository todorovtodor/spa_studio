package com.spawellness;

import com.jayway.jsonpath.JsonPath;
import com.spawellness.model.Admin;
import com.spawellness.model.Customer;
import com.spawellness.service.JwtService;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestData.class)
class SecurityIntegrationTest extends PostgresTest {

    @Autowired MockMvc mvc;
    @Autowired TestData data;
    @Autowired JwtService jwtService;
    @MockitoBean MailService mailService;

    Customer customer;
    Customer otherCustomer;
    Admin admin;

    @BeforeEach
    void setUp() {
        customer = data.customer();
        otherCustomer = data.customer();
        admin = data.admin();
    }

    private String loginBody(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    private String bearer(String email) throws Exception {
        String json = mvc.perform(post("/api/login/").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, TestData.PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(json, "$.token");
    }

    @Test
    void protectedEndpointsRejectAnonymousRequests() throws Exception {
        mvc.perform(get("/api/user/all")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/spa-studio/all")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/user/" + customer.getId())).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIs401() throws Exception {
        mvc.perform(post("/api/login/").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(customer.getEmail(), "WrongPass123!")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tamperedTokenIsRejected() throws Exception {
        mvc.perform(get("/api/spa-studio/all").header("Authorization", bearer(customer.getEmail()) + "x"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void passwordResetTokenCannotBeUsedAsLoginToken() throws Exception {
        mvc.perform(get("/api/user/" + customer.getId())
                        .header("Authorization", "Bearer " + jwtService.generateResetPasswordToken(customer)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userListIsAdminOnlyAndNeverContainsPasswords() throws Exception {
        mvc.perform(get("/api/user/all").header("Authorization", bearer(customer.getEmail())))
                .andExpect(status().isForbidden());

        String body = mvc.perform(get("/api/user/all").header("Authorization", bearer(admin.getEmail())))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertFalse(body.contains("password"), "password must not be serialized");
    }

    @Test
    void customerSeesOnlyOwnProfile() throws Exception {
        String token = bearer(customer.getEmail());
        mvc.perform(get("/api/user/" + customer.getId()).header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(get("/api/user/" + otherCustomer.getId()).header("Authorization", token))
                .andExpect(status().isForbidden());
    }

    @Test
    void customerCannotPromoteThemselvesToAdmin() throws Exception {
        String body = "{\"id\":\"" + customer.getId() + "\",\"name\":\"Client\",\"email\":\"" + customer.getEmail()
                + "\",\"phone\":\"0888000000\",\"role\":\"ADMIN\"}";
        mvc.perform(put("/api/user/" + customer.getId()).header("Authorization", bearer(customer.getEmail()))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void customerCannotManageStudiosOrDeleteUsers() throws Exception {
        String token = bearer(customer.getEmail());
        mvc.perform(delete("/api/spa-studio/1").header("Authorization", token)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/user/" + otherCustomer.getId()).header("Authorization", token))
                .andExpect(status().isForbidden());
    }

    @Test
    void forgotPasswordDoesNotRevealWhetherTheEmailExists() throws Exception {
        String unknown = "{\"email\":\"nobody-" + System.nanoTime() + "@test.bg\"}";
        String known = "{\"email\":\"" + customer.getEmail() + "\"}";
        mvc.perform(post("/api/login/forgot-password").contentType(MediaType.APPLICATION_JSON).content(unknown))
                .andExpect(status().isOk());
        mvc.perform(post("/api/login/forgot-password").contentType(MediaType.APPLICATION_JSON).content(known))
                .andExpect(status().isOk());
    }
}
