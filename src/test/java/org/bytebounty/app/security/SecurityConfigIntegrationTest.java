package org.bytebounty.app.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.File;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;   

import org.bytebounty.app.controller.AccountController;
import org.bytebounty.app.model.Account;
import org.bytebounty.app.model.Password;
import org.bytebounty.app.repository.AccountRepository;
import org.bytebounty.app.repository.PrivilegeRepository;
import org.bytebounty.app.service.AccountService;
import org.bytebounty.app.service.CategoryService;
import org.bytebounty.app.service.CommentService;
import org.bytebounty.app.service.ContactFormService;
import org.bytebounty.app.service.EmailService;
import org.bytebounty.app.service.PasswordService;
import org.bytebounty.app.service.PostService;
import org.bytebounty.app.service.RoleService;
import org.bytebounty.app.service.TagService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;

import java.util.Optional;


@Testcontainers
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class SecurityConfigIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0.39")
                .withDatabaseName("testdb")
                .withUsername("name")
                .withPassword("pwd");  

    @MockBean
    private AccountRepository accountRepository;

    @MockBean
    private AccountService accountService;

    @MockBean
    private PasswordService passwordService;

    @MockBean
    private EmailService emailService;

    @MockBean
    private RoleService roleService;

    @MockBean
    private SecurityService securityService;

    @MockBean
    private PostService postService;

    @MockBean
    private CommentService commentService;

    @MockBean
    private CategoryService categoryService;

    @MockBean
    private TagService tagService;

    @MockBean
    private PrivilegeRepository privilegeRepository;

    @MockBean
    private ContactFormService contactFormService;

    @MockBean
    private AuthenticationSuccessHandler authenticationSuccessHandler;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    public UserDetailsService userDetailsService;
    
    @BeforeEach
    void setup() throws Exception {

        doAnswer(invocation -> {

            HttpServletResponse response = invocation.getArgument(1);

            response.sendRedirect("/");

            return null;

        }).when(authenticationSuccessHandler)
        .onAuthenticationSuccess(
            any(HttpServletRequest.class),
            any(HttpServletResponse.class),
            any(Authentication.class)
        );
    }

    @Test
    void connectionEstablished() {
        assertThat(mysql.isCreated()).isTrue();
        assertThat(mysql.isRunning()).isTrue();
    }
    // Ensure static resources and /, /login, /register are accessible.
    @Test
    void whenRequestPublicPagesThenOk() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
        mockMvc.perform(get("/css/style.css")).andExpect(status().isOk());
        mockMvc.perform(get("/js/main.js")).andExpect(status().isOk());
        mockMvc.perform(get("/img/profile.jpg")).andExpect(status().isOk());
        mockMvc.perform(get("/scss/style.scss")).andExpect(status().isOk());
    }

    // Ensure /profile/** requires authentication.
    @Test
    @WithMockUser(username = "user@example.com", roles = { "SUBSCRIBER" }) // Simulates an authenticated user
    void whenUserIsAuthententicatedThenCanAccessProfile() throws Exception {
        Account account = new Account();
        account.setAccountId(1L);
        account.setEmail("user@example.com");

        when(accountService.findOneByEmail("user@example.com"))
            .thenReturn(Optional.of(account));

        mockMvc.perform(get("/profile"))
                .andDo(print()) // Prints request/response details to System.out
                .andExpect(status().isOk());
    }
    // Simulates access try without authentication
    @Test
    void whenUserIsAnonymousThenCannotAccessProfile() throws Exception {
        mockMvc.perform(get("/profile")
                .accept(MediaType.TEXT_HTML))                
                .andExpect(status().is3xxRedirection()) // Redirects to login
                .andExpect(redirectedUrlPattern("**/login"));
    }

    // Test Form Login Flow
    // Validate login success behavior.
    @Test
    void whenValidLoginThenRedirectsToHome() throws Exception {

        String email = "admin@example.com";
        String rawPassword = "123";

        UserDetails userDetails = User.builder()
                .username(email)
                .password(passwordEncoder.encode(rawPassword))
                .roles("ADMIN")
                .build();

    when(userDetailsService.loadUserByUsername(email))
            .thenReturn(userDetails);

        mockMvc.perform(post("/login")
                .param("email", email)
                .param("password", rawPassword)
                .with(csrf()))
            .andDo(print())
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
            
        verify(userDetailsService).loadUserByUsername("admin@example.com");
        verify(authenticationSuccessHandler)
            .onAuthenticationSuccess(
                any(HttpServletRequest.class),
                any(HttpServletResponse.class),
                any(Authentication.class)
            );
    }

    // Validate login failure behavior.
    @Test
    void whenInvalidLogin_thenReturnsError() throws Exception {
        mockMvc.perform(post("/login")
                .param("email", "invalid@example.com")
                .param("password", "wrong")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?error"));
    }

}