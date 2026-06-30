package com.enterprisebank.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BankApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void loginReturnsJwtForValidCustomer() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "customer1",
                                  "password": "Password@123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andExpect(jsonPath("$.tokenType", is("Bearer")))
                .andExpect(jsonPath("$.username", is("customer1")))
                .andExpect(jsonPath("$.roles[0]", is("ROLE_CUSTOMER")));
    }

    @Test
    void loginRejectsInvalidCredentials() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "customer1",
                                  "password": "wrong-password"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", is("Invalid username or password")));
    }

    @Test
    void protectedEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/accounts"))
                .andExpect(status().isForbidden());
    }

    @Test
    void customerCanViewAccountsAndTransactions() throws Exception {
        String token = login("customer1", "Password@123");

        mockMvc.perform(get("/accounts").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].accountNumber", is("1000000001")))
                .andExpect(jsonPath("$[0].balance", is(12500.00)));

        mockMvc.perform(get("/accounts/1/transactions").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void customerCanDepositAndWithdrawMoney() throws Exception {
        String token = login("customer1", "Password@123");

        mockMvc.perform(post("/accounts/1/deposit")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "amount": 250.75,
                                  "description": "ATM cash deposit"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(12750.75)));

        mockMvc.perform(post("/accounts/1/withdraw")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "amount": 100.25,
                                  "description": "Bill payment"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(12650.50)));

        mockMvc.perform(get("/accounts/1/transactions").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type", is("WITHDRAWAL")))
                .andExpect(jsonPath("$[1].type", is("DEPOSIT")));
    }

    @Test
    void withdrawalRejectsInsufficientFunds() throws Exception {
        String token = login("customer1", "Password@123");

        mockMvc.perform(post("/accounts/1/withdraw")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "amount": 999999.99,
                                  "description": "Oversized transfer"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", is("Insufficient funds")));
    }

    @Test
    void moneyMovementValidatesPositiveAmount() throws Exception {
        String token = login("customer1", "Password@123");

        mockMvc.perform(post("/accounts/1/deposit")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "amount": 0,
                                  "description": "Invalid deposit"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Validation failed")))
                .andExpect(jsonPath("$.validationErrors.amount", notNullValue()));
    }

    @Test
    void customerCanApplyForLoanAndSupportCanReviewQueue() throws Exception {
        String customerToken = login("customer1", "Password@123");
        String supportToken = login("support1", "Password@123");

        mockMvc.perform(post("/loans")
                        .header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "amount": 15000.00,
                                  "termMonths": 48,
                                  "purpose": "Home renovation"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("SUBMITTED")))
                .andExpect(jsonPath("$.purpose", is("Home renovation")));

        mockMvc.perform(get("/loans").header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/loans/review-queue").header("Authorization", bearer(supportToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void customerCanApplyForCreditCard() throws Exception {
        String token = login("customer1", "Password@123");

        mockMvc.perform(post("/credit-cards")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "requestedProduct": "Platinum Rewards"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestedProduct", is("Platinum Rewards")))
                .andExpect(jsonPath("$.status", is("SUBMITTED")));

        mockMvc.perform(get("/credit-cards").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void customerCanCreateSupportTicketAndSupportCanViewQueue() throws Exception {
        String customerToken = login("customer1", "Password@123");
        String supportToken = login("support1", "Password@123");

        mockMvc.perform(post("/support/tickets")
                        .header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "subject": "Debit card issue",
                                  "message": "My debit card transaction was declined."
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject", is("Debit card issue")))
                .andExpect(jsonPath("$.status", is("OPEN")));

        mockMvc.perform(get("/support/tickets").header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/support/tickets/queue").header("Authorization", bearer(supportToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void supportUserCannotUseCustomerOnlyAccountEndpoints() throws Exception {
        String supportToken = login("support1", "Password@123");

        mockMvc.perform(get("/accounts").header("Authorization", bearer(supportToken)))
                .andExpect(status().isForbidden());
    }

    private String login(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode json = objectMapper.readTree(response);
        return json.get("accessToken").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
