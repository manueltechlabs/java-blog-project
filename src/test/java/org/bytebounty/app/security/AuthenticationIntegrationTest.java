package org.bytebounty.app.security;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import org.springframework.security.crypto.password.PasswordEncoder;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.bytebounty.app.model.Account;
import org.bytebounty.app.model.Password;
import org.bytebounty.app.model.Role;
import org.bytebounty.app.repository.AccountRepository;
import org.bytebounty.app.repository.RoleRepository;
import org.bytebounty.app.service.AccountService;
import org.bytebounty.app.service.PasswordService;
import org.bytebounty.app.service.RoleService;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;




@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
@ActiveProfiles("test")
@Transactional 
class AuthenticationIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql =
        new MySQLContainer<>("mysql:8.0.39")
            .withDatabaseName("testdb")
            .withUsername("name")
            .withPassword("pwd");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private PasswordService passwordService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String EMAIL = "user@example.com";
    private static final String RAW_PASSWORD = "password123";

    private Account testAccount;

    @BeforeEach
    void setUp() {

        // Retrieve the existing subscriber role
        Role subscriberRole =
            roleService.findByName("ROLE_SUBSCRIBER");

        // Create the role if it does not exist
        if (subscriberRole == null) {
            subscriberRole =
                new Role("ROLE_SUBSCRIBER", new HashSet<>());

            roleService.save(subscriberRole);
        }

        // Create an encoded password
        Password password = new Password(
            passwordEncoder.encode(RAW_PASSWORD).toCharArray()
        );

        // Persist the password using your application's persistence layer
        passwordService.save(password);

        // Create the account
        testAccount = new Account();
        testAccount.setFirstName("Test");
        testAccount.setLastName("User");
        testAccount.setEmail(EMAIL);
        testAccount.setPassword(password);
        testAccount.setRoles(
            new HashSet<>(Set.of(subscriberRole))
        );
        testAccount.setRegisteredAt(LocalDateTime.now());
        testAccount.setDisabled(false);

        accountService.save(testAccount);
    }

    @Test
    void whenValidCredentialsThenAuthenticationSucceeds()
            throws Exception {

        mockMvc.perform(post("/login")
                .with(csrf())
                .param("email", EMAIL)
                .param("password", RAW_PASSWORD))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));

        Account account =
            accountService.findOneByEmail(EMAIL).orElseThrow();

        assertThat(account.getLastLogin()).isNotNull();
    }

    @Test
    void whenInvalidPasswordThenAuthenticationFails()
            throws Exception {

        mockMvc.perform(post("/login")
                .with(csrf())
                .param("email", EMAIL)
                .param("password", "wrongPassword"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?error"));

        Account account =
            accountService.findOneByEmail(EMAIL).orElseThrow();

        assertThat(account.getLastLogin()).isNull();
    }

    @Test
    void whenUnknownEmailThenAuthenticationFails()
            throws Exception {

        mockMvc.perform(post("/login")
                .with(csrf())
                .param("email", "unknown@example.com")
                .param("password", RAW_PASSWORD))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void whenAccountIsDisabledThenAuthenticationFails()
            throws Exception {

        testAccount.setDisabled(true);
        accountService.save(testAccount);

        mockMvc.perform(post("/login")
                .with(csrf())
                .param("email", EMAIL)
                .param("password", RAW_PASSWORD))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?error"));

        Account account =
            accountService.findOneByEmail(EMAIL).orElseThrow();

        assertThat(account.getLastLogin()).isNull();
    }

    @Test
    void whenAnonymousUserAccessesProfileThenRedirectToLogin()
            throws Exception {

        mockMvc.perform(get("/profile"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void whenAuthenticatedUserAccessesProfileThenAccessIsGranted()
            throws Exception {

        MvcResult loginResult =
            mockMvc.perform(post("/login")
                    .with(csrf())
                    .param("email", EMAIL)
                    .param("password", RAW_PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        MockHttpSession session =
            (MockHttpSession) loginResult.getRequest()
                .getSession(false);

        assertThat(session).isNotNull();

        mockMvc.perform(get("/profile").session(session))
            .andExpect(status().isOk());
    }
}