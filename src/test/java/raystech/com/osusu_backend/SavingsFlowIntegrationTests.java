package raystech.com.osusu_backend;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class SavingsFlowIntegrationTests {
    @Autowired
    private WebApplicationContext context;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        // Real security filters, services, repositories, validation, and database.
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void registrationThroughFirstPayoutAndSecurityBoundaries() throws Exception {
        mvc.perform(get("/api/groups")).andExpect(status().isUnauthorized());
        long ownerId = register("Owner", "owner@flow.test", "+23277000001");
        long firstUserId = register("First Member", "first@flow.test", "+23277000002");
        register("Second Member", "second@flow.test", "+23277000003");
        Client owner = login("owner@flow.test");
        Client first = login("first@flow.test");
        Client second = login("second@flow.test");

        long groupId = id(owner.postJson("/api/groups", """
                {"name":"Integration Savings","contributionAmount":100.00,
                 "frequency":"DAILY","maxMembers":2}
                """, 201), "$.id");
        String groupPath = "/api/groups/" + groupId;
        first.getJson(groupPath, 404);
        mvc.perform(put(groupPath + "/details").session(first.session).header("X-CSRF-TOKEN", first.token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Unauthorized edit\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(put(groupPath + "/details").session(owner.session).header("X-CSRF-TOKEN", owner.token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" Updated Savings \",\"description\":\"Family group\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Savings"))
                .andExpect(jsonPath("$.contributionAmount").value(100.00))
                .andExpect(jsonPath("$.maxMembers").value(2));
        String firstCode = value(owner.postJson(groupPath + "/invitations",
                "{\"phoneNumber\":\"+23277000002\"}", 201), "$.code");
        String secondCode = value(owner.postJson(groupPath + "/invitations",
                "{\"phoneNumber\":\"+23277000003\"}", 201), "$.code");
        // Possessing the code alone does not let a different account accept it.
        second.postJson("/api/invitations/accept", codeJson(firstCode), 403);
        long firstMembership = id(first.postJson("/api/invitations/accept", codeJson(firstCode), 200), "$.id");
        first.postJson("/api/invitations/accept", codeJson(firstCode), 409);
        long secondMembership = id(second.postJson("/api/invitations/accept", codeJson(secondCode), 200), "$.id");
        assertEquals(groupId, id(first.getJson("/api/me/groups", 200), "$.content[0].id"));
        first.getJson(groupPath + "/members", 404);

        long cycleId = id(owner.postJson(groupPath + "/cycles", "{\"startDate\":\"" + LocalDate.now()
                + "\",\"memberIdsInPayoutOrder\":[" + firstMembership + "," + secondMembership + "]}", 201), "$.id");
        String cyclePath = groupPath + "/cycles/" + cycleId;
        owner.postJson(cyclePath + "/start", "{}", 200);
        owner.postJson(cyclePath + "/start", "{}", 409);
        assertEquals(cycleId, id(first.getJson("/api/me/cycles", 200), "$.content[0].id"));
        String memberSchedule = first.getJson("/api/me/cycles/" + cycleId + "/periods", 200);
        assertEquals(2, ((Number) JsonPath.read(memberSchedule, "$.totalElements")).intValue());
        assertEquals(firstUserId, id(memberSchedule, "$.content[0].recipientUserId"));
        // The owner manages the cycle but is not one of its participants.
        owner.getJson("/api/me/cycles/" + cycleId + "/periods", 404);
        first.getJson("/api/me/cycles/9223372036854775807/periods", 404);
        String schedule = owner.getJson(cyclePath + "/periods", 200);
        long periodId = id(schedule, "$.content[0].id");
        long nextPeriodId = id(schedule, "$.content[1].id");
        String participantList = owner.getJson(cyclePath + "/members", 200);
        long firstParticipant = id(participantList, "$.content[0].id");
        long secondParticipant = id(participantList, "$.content[1].id");
        String periodPath = groupPath + "/periods/" + periodId;
        owner.postJson(periodPath + "/payout", payoutJson(), 409);
        owner.postJson(periodPath + "/contributions", paymentJson(firstParticipant), 201);
        owner.postJson(periodPath + "/contributions", paymentJson(firstParticipant), 409);
        String partial = owner.getJson(periodPath + "/contributions/summary", 200);
        assertFalse((Boolean) JsonPath.read(partial, "$.readyForPayout"));
        assertEquals(1, ((Number) JsonPath.read(partial, "$.unpaidCount")).intValue());
        owner.postJson(periodPath + "/contributions", paymentJson(secondParticipant), 201);
        assertTrue((Boolean) JsonPath.read(owner.getJson(periodPath + "/contributions/summary", 200), "$.readyForPayout"));
        String payout = owner.postJson(periodPath + "/payout", payoutJson(), 201);
        assertEquals(firstUserId, id(payout, "$.recipientUserId"));
        assertEquals(ownerId, id(payout, "$.recordedById"));
        assertEquals(200.0, ((Number) JsonPath.read(payout, "$.amount")).doubleValue());
        String firstHistory = first.getJson("/api/me/contributions", 200);
        assertEquals(1, ((Number) JsonPath.read(firstHistory, "$.totalElements")).intValue());
        assertEquals(firstUserId, id(firstHistory, "$.content[0].userId"));
        assertEquals(firstUserId, id(first.getJson("/api/me/payouts", 200), "$.content[0].recipientUserId"));
        assertEquals(0, ((Number) JsonPath.read(second.getJson("/api/me/payouts", 200), "$.totalElements")).intValue());
        assertEquals(0, ((Number) JsonPath.read(owner.getJson("/api/me/contributions", 200), "$.totalElements")).intValue());
        owner.postJson(periodPath + "/payout", payoutJson(), 409);
        // The next daily period starts tomorrow; do not weaken date rules for testing.
        String auditHistory = owner.getJson(groupPath + "/audit-logs", 200);
        assertEquals(3, ((Number) JsonPath.read(auditHistory, "$.totalElements")).intValue());
        assertEquals("PAYOUT_RECORDED", value(auditHistory, "$.content[0].action"));
        first.getJson(groupPath + "/audit-logs", 404);
        owner.postJson(groupPath + "/periods/" + nextPeriodId + "/contributions", paymentJson(firstParticipant), 400);
        assertEquals("ACTIVE", value(owner.getJson(cyclePath, 200), "$.status"));

        owner.postJson("/api/auth/logout", "{}", 204);
        owner.getJson("/api/auth/me", 401);
    }

    private long register(String name, String email, String phone) throws Exception {
        var result = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"" + name + "\",\"email\":\"" + email
                        + "\",\"phoneNumber\":\"" + phone + "\",\"password\":\"TestingOsusu123!\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.passwordHash").doesNotExist()).andReturn();
        return id(result.getResponse().getContentAsString(), "$.id");
    }

    private Client login(String email) throws Exception {
        Client client = new Client();
        client.refreshCsrf();
        mvc.perform(post("/api/auth/login").session(client.session)
                        .header("X-CSRF-TOKEN", client.token).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", email).param("password", "TestingOsusu123!"))
                .andExpect(status().isNoContent());
        client.refreshCsrf();
        return client;
    }

    private static long id(String json, String path) {
        return ((Number) JsonPath.read(json, path)).longValue();
    }

    private static String value(String json, String path) {
        return JsonPath.read(json, path);
    }

    private String codeJson(String code) {
        return "{\"code\":\"" + code + "\"}";
    }

    private String paymentJson(long participant) {
        return "{\"cycleMemberId\":" + participant
                + ",\"amount\":100.00,\"paymentMethod\":\"CASH\",\"paidOn\":\"" + LocalDate.now() + "\"}";
    }

    private String payoutJson() {
        return "{\"paymentMethod\":\"CASH\",\"paidOn\":\"" + LocalDate.now() + "\"}";
    }

    private class Client {
        private MockHttpSession session = new MockHttpSession();
        private String token;

        void refreshCsrf() throws Exception {
            var result = mvc.perform(get("/api/auth/csrf").session(session))
                    .andExpect(status().isOk()).andReturn();
            token = value(result.getResponse().getContentAsString(), "$.token");
        }

        String getJson(String path, int expectedStatus) throws Exception {
            return mvc.perform(get(path).session(session)).andExpect(status().is(expectedStatus))
                    .andReturn().getResponse().getContentAsString();
        }

        String postJson(String path, String body, int expectedStatus) throws Exception {
            MvcResult result = mvc.perform(post(path).session(session).header("X-CSRF-TOKEN", token)
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().is(expectedStatus)).andReturn();
            // Logout invalidates the old session; subsequent requests must use a fresh one.
            if (path.equals("/api/auth/logout") && expectedStatus == 204) {
                session = new MockHttpSession();
            }
            return result.getResponse().getContentAsString();
        }
    }
}
