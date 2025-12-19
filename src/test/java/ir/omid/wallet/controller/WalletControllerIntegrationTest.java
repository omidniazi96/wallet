package ir.omid.wallet.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.omid.wallet.common.AbstractIntegrationTest;
import ir.omid.wallet.entity.User;
import ir.omid.wallet.repo.UserRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.util.UUID;

import static ir.omid.wallet.util.AuthUtil.auth;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class WalletControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    UserRepository userRepository;

    ObjectMapper objectMapper = new ObjectMapper();

    private void creatUser(String keycloakId) {
        userRepository.findByKeycloakId(keycloakId).orElseGet(() -> {
            User u = new User();
            u.setKeycloakId(keycloakId);
            u.setName(null);
            return userRepository.save(u);
        });
    }

    private UUID createWallet(String keycloakId, String idemKey, BigDecimal initialAmount) throws Exception {
        creatUser(keycloakId);

        var res = mockMvc.perform(post("/wallet")
                        .with(auth(keycloakId))
                        .header("Idempotency-Key", idemKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
                            put("name", "w-" + keycloakId);
                            put("initialAmount", initialAmount);
                        }})))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicId", notNullValue()))
                .andReturn();

        JsonNode body = objectMapper.readTree(res.getResponse().getContentAsString());
        return UUID.fromString(body.get("publicId").asText());
    }

    @Test
    void createWallet_success_returnsWallet() throws Exception {
        String kc = "kc-wallet-1";
        creatUser(kc);
        mockMvc.perform(post("/wallet")
                        .with(auth(kc))
                        .header("Idempotency-Key", "idem-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"main","initialAmount":100}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicId", notNullValue()))
                .andExpect(jsonPath("$.name", is("main")))
                .andExpect(jsonPath("$.balance", is(100)))
                .andExpect(jsonPath("$.owner", is(kc)));
    }

    @Test
    void createWallet_duplicate_returns409ProblemDetail() throws Exception {
        String kc = "kc-wallet-dup";
        creatUser(kc);
        mockMvc.perform(post("/wallet")
                        .with(auth(kc))
                        .header("Idempotency-Key", "idem-a")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"wallet","initialAmount":0}"""))
                .andExpect(status().isOk());

        mockMvc.perform(post("/wallet")
                        .with(auth(kc))
                        .header("Idempotency-Key", "idem-b")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"new-wallet","initialAmount":0}"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("already has a wallet")));
    }

    @Test
    void createWallet_missingIdempotencyHeader_returns400() throws Exception {
        String kc = "kc-wallet-no-idem";
        creatUser(kc);

        mockMvc.perform(post("/wallet")
                        .with(auth(kc))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"x","initialAmount":0}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void transfer_success_returnsTransactionCode() throws Exception {
        String from = "kc-from";
        String to = "kc-to";

        UUID toWalletId = createWallet(to, "idem-to", BigDecimal.ZERO);
        createWallet(from, "idem-from", new BigDecimal("200"));

        mockMvc.perform(post("/wallet/transfer")
                        .with(auth(from))
                        .header("Idempotency-Key", "idem-transfer-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "toWalletId": "%s",
                                  "amount": 50
                                }
                                """.formatted(toWalletId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionCode", notNullValue()));
    }

    @Test
    void transfer_insufficientBalance_returns409() throws Exception {
        String from = "kc-from-low";
        String to = "kc-to-low";

        UUID toWalletId = createWallet(to, "idem-to2", BigDecimal.ZERO);
        createWallet(from, "idem-from2", new BigDecimal("10"));

        mockMvc.perform(post("/wallet/transfer")
                        .with(auth(from))
                        .header("Idempotency-Key", "idem-transfer-2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "toWalletId": "%s",
                                  "amount": 999
                                }
                                """.formatted(toWalletId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("not sufficient balance")));
    }

    @Test
    void transfer_missingIdempotencyHeader_returns400() throws Exception {
        String from = "kc-from-no-idem";
        String to = "kc-to-no-idem";

        UUID toWalletId = createWallet(to, "idem-to3", BigDecimal.ZERO);
        createWallet(from, "idem-from3", new BigDecimal("100"));

        mockMvc.perform(post("/wallet/transfer")
                        .with(auth(from))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"toWalletId":"%s","amount":10}
                                """.formatted(toWalletId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void topUp_success_returnsTransactionCode() throws Exception {
        String kc = "kc-topup-1";
        createWallet(kc, "idem-w", BigDecimal.ZERO);

        mockMvc.perform(post("/wallet/top-up")
                        .with(auth(kc))
                        .header("Idempotency-Key", "idem-topup-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 25}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionCode", notNullValue()));
    }

    @Test
    void topUp_duplicateIdempotency_returnsSameTransactionCode() throws Exception {
        String kc = "kc-topup-dup";
        createWallet(kc, "idem-w2", BigDecimal.ZERO);

        var r1 = mockMvc.perform(post("/wallet/top-up")
                        .with(auth(kc))
                        .header("Idempotency-Key", "idem-topup-dup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 10}"""))
                .andExpect(status().isOk())
                .andReturn();

        var r2 = mockMvc.perform(post("/wallet/top-up")
                        .with(auth(kc))
                        .header("Idempotency-Key", "idem-topup-dup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 10}"""))
                .andExpect(status().isOk())
                .andReturn();

        String tx1 = objectMapper.readTree(r1.getResponse().getContentAsString()).get("transactionCode").asText();
        String tx2 = objectMapper.readTree(r2.getResponse().getContentAsString()).get("transactionCode").asText();

        Assertions.assertThat(tx2).isEqualTo(tx1);
    }

    @Test
    void topUp_negativeAmount_returns400ValidationProblemDetail() throws Exception {
        String kc = "kc-topup-bad";
        createWallet(kc, "idem-w3", BigDecimal.ZERO);
        mockMvc.perform(post("/wallet/top-up")
                        .with(auth(kc))
                        .header("Idempotency-Key", "idem-topup-bad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": -1}"""))
                .andExpect(status().isBadRequest());
    }
}

