package ir.omid.wallet.controller;

import ir.omid.wallet.common.AbstractIntegrationTest;
import ir.omid.wallet.entity.User;
import ir.omid.wallet.repo.UserRepository;
import org.assertj.core.api.Assertions;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static ir.omid.wallet.util.AuthUtil.auth;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    UserRepository userRepository;

    @Test
    void getSelf_createsUserIfMissing() throws Exception {
        String kc = "kc-user-1";
        mockMvc.perform(get("/user/self").with(auth(kc)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", Matchers.nullValue()))
                .andExpect(jsonPath("$.walletId").doesNotExist());
        Assertions.assertThat(userRepository.findByKeycloakId(kc)).isPresent();
    }

    @Test
    void getSelf_whenUserExists_returns200() throws Exception {
        String kc = "kc-user-2";
        User u = new User();
        u.setKeycloakId(kc);
        u.setName("before");
        userRepository.save(u);
        mockMvc.perform(get("/user/self").with(auth(kc)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("before")));
        Assertions.assertThat(userRepository.findAll()).hasSize(1);
    }

    @Test
    void getSelf_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/user/self"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void patchUser_updatesName_returns200() throws Exception {
        String kc = "kc-user-3";
        User u = new User();
        u.setKeycloakId(kc);
        u.setName("old");
        userRepository.save(u);

        mockMvc.perform(patch("/user")
                        .with(auth(kc))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"new-name"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("new-name")));
        Assertions.assertThat(userRepository.findByKeycloakId(kc).get().getName()).isEqualTo("new-name");
    }

    @Test
    void patchUser_whenUserMissing_returns404ProblemDetail() throws Exception {
        String kc = "kc-user-missing";
        mockMvc.perform(patch("/user")
                        .with(auth(kc))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"x"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title", containsString("Business")))
                .andExpect(jsonPath("$.detail", containsString("user with id")));
    }

    @Test
    void patchUser_withoutAuth_returns401() throws Exception {
        mockMvc.perform(patch("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"x"}"""))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_returns204() throws Exception {
        String kc = "kc-logout-1";
        mockMvc.perform(post("/user/logout").with(auth(kc)))
                .andExpect(status().isNoContent());
    }

    @Test
    void logout_withoutAuth_returns401() throws Exception {
        mockMvc.perform(post("/user/logout"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_protectedUrlMustReturn401() throws Exception {
        String kc = "kc-logout-1";
        mockMvc.perform(post("/user/logout").with(auth(kc, "jti")))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/wallet/transfer").with(auth(kc, "jti")))
                .andExpect(status().isUnauthorized());
    }

}
