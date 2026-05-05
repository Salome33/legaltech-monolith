package com.legaltech.auditapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void pingEndpointReturns200() throws Exception {
        mockMvc.perform(get("/api/audits/ping"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void registerLoginAndAuditFlowWorks() throws Exception {
        String uniqueEmail = "test+" + UUID.randomUUID() + "@legaltech.com";
        String registerBody = """
                {"email":"%s","password":"123456"}
                """.formatted(uniqueEmail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists());

        String loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn().getResponse().getContentAsString();

        JsonNode loginJson = objectMapper.readTree(loginResponse);
        String token = loginJson.get("token").asText();

        String auditBody = """
                {"contractName":"Vault","solidityCode":"contract Vault { function withdraw() public { (bool s,)=msg.sender.call{value:1}(\\"\\"); require(s); } }"}
                """;

        mockMvc.perform(post("/api/audits/analyze")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(auditBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contractName").value("Vault"));

        mockMvc.perform(post("/api/audits/score")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(auditBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").exists());
    }

    @Test
    void protectedEndpointsRequireAuthWithoutToken() throws Exception {
        String auditBody = """
                {"contractName":"Vault","solidityCode":"contract Vault { function withdraw() public { (bool s,)=msg.sender.call{value:1}(\\"\\"); require(s); } }"}
                """;

        mockMvc.perform(post("/api/audits/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(auditBody))
                .andExpect(status().is(anyOf(is(401), is(403))));
    }
}
