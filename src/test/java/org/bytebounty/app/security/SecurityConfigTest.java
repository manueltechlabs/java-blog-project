package org.bytebounty.app.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.core.authority.AuthorityUtils;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import static org.junit.jupiter.api.Assertions.assertTrue;

@WebMvcTest
@Import(SecurityConfig.class)
class SecurityConfigUnitTest {

    @Autowired
    private MockMvc mockMvc;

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
    
    @Test
    void rootAndCssShouldBePermitted() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
    }

}