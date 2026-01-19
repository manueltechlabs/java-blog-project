// package org.bytebounty.app.security;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.mockito.Mock;
// import org.mockito.Mockito;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
// import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
// import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
// import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
// import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
// import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
// import org.springframework.boot.autoconfigure.thymeleaf.ThymeleafAutoConfiguration;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
// import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
// import org.springframework.boot.test.context.TestConfiguration;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.ComponentScan;
// import org.springframework.context.annotation.Import;
// import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
// import org.springframework.security.test.context.support.WithMockUser;
// import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
// import org.springframework.test.context.TestPropertySource;
// import org.springframework.test.web.servlet.MockMvc;
// import org.thymeleaf.extras.springsecurity6.dialect.SpringSecurityDialect;

// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// import javax.sql.DataSource;

// import org.bytebounty.app.config.DatabaseConfig;
// import org.bytebounty.app.repository.AccountRepository;
// import org.bytebounty.app.repository.PrivilegeRepository;
// import org.bytebounty.app.service.AccountService;
// import org.bytebounty.app.service.CommentService;
// import org.bytebounty.app.service.ContactFormService;
// import org.bytebounty.app.service.EmailService;
// import org.bytebounty.app.service.PasswordService;
// import org.bytebounty.app.service.PostService;
// import org.bytebounty.app.service.RoleService;
// import org.bytebounty.app.service.TagService;
// import org.bytebounty.app.service.CategoryService;

// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
// import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.Mockito.when;
// import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;   

// @WebMvcTest(
//     excludeAutoConfiguration = {
//         DataSourceAutoConfiguration.class,
//         HibernateJpaAutoConfiguration.class,
//         JpaRepositoriesAutoConfiguration.class,
//         DataSourceTransactionManagerAutoConfiguration.class
//     }
// )
// @Import({SecurityConfig.class, SecurityConfigTest.TestConfig.class})
// // @TestPropertySource(properties = {
// //     "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration," +
// //     "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration"
// // })
// @MockBean(JpaMetamodelMappingContext.class) // Prevents JPA metamodel errors
// public class SecurityConfigTest {

//     @MockBean
//     DataSource dataSource;         // satisfy DatabaseConfig

//     @MockBean
//     JpaMetamodelMappingContext jpaMetamodelMappingContext;   

//     @Autowired
//     private MockMvc mockMvc;

//     @MockBean
//     private AccountRepository accountRepository;

//     @MockBean
//     private AccountService accountService;    

//     @MockBean
//     private PasswordService passwordService;

//     @MockBean
//     private EmailService emailService;

//     @MockBean
//     private RoleService roleService;

//     @MockBean
//     private SecurityService securityService;

//     @MockBean
//     private PostService postService;

//     @MockBean
//     private CommentService commentService;

//     @MockBean
//     private CategoryService CategoryService;

//     @MockBean
//     private TagService tagService;

//     @MockBean
//     private PrivilegeRepository privilegeRepository;

//     @MockBean
//     private AuthenticationSuccessHandler myAuthenticationSuccessHandler;

//     @MockBean
//     private ContactFormService contactFormService;

//     @BeforeEach
//     void setUp() {
//         when(securityService.hasPrivilege(anyString()))
//             .thenReturn(true); // or based on test
//     }

//     @TestConfiguration
//     static class TestConfig {
//         @Bean
//         public SpringSecurityDialect springSecurityDialect() {
//             return new SpringSecurityDialect();
//         }
//     }



//     @Test
//     @WithMockUser
//     void publicEndpointsShouldBeAccessible() throws Exception {
//         mockMvc
//             .perform(get("/"))
//             .andExpect(status().isOk());
//         mockMvc
//             .perform(get("/login"))
//             .andExpect(status().isOk());
//         mockMvc
//             .perform(get("/css/style.css"))
//             .andExpect(status().isOk());
//     }
// }
