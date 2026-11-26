package org.bytebounty.app.security;

import java.util.Collection;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

public class SecurityConfigUnitTest {

    private final SecurityConfig securityConfig = new SecurityConfig();

    // Test Role Hierarchy
    // Verify that the RoleHierarchy correctly inherits authorities. 
    @Test
    public void whenUserHasAdminRoleThenHasAllLowerRoles() {
        // Arrange
        RoleHierarchy roleHierarchy = securityConfig.roleHierarchy(); // using the same bean as in SecurityConfig.
        Collection<? extends GrantedAuthority> authorities = AuthorityUtils.createAuthorityList("ROLE_ADMIN");
        // Act
        Collection <? extends GrantedAuthority> reachable = roleHierarchy.getReachableGrantedAuthorities(authorities);
        // Assert
        assertThat(reachable).extracting("authority")
            .contains("ROLE_ADMIN", "ROLE_EDITOR", "ROLE_AUTHOR", "ROLE_SUBSCRIBER");
    }

    // Test Password Encoder
    // Ensure password hashing and matching work.
    @Test
    public void whenEncodePasswordThenEncodedMatches() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        String rawPassword = "password123";
        String encoded = encoder.encode(rawPassword);
        assertThat(encoder.matches(rawPassword, encoded)).isTrue();
    }
}
