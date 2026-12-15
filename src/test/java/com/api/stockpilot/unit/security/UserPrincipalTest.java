package com.api.stockpilot.unit.security;

import com.api.stockpilot.role.Role;
import com.api.stockpilot.role.RoleName;
import com.api.stockpilot.security.UserPrincipal;
import com.api.stockpilot.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserPrincipalTest {

    private User user;
    private static final UUID TEST_USER_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(TEST_USER_ID);
        user.setEmail("user@example.com");
        user.setEnabled(true);
    }

    @Test
    void shouldCorrectlyMapAllUserFields() {
        Role adminRole = new Role();
        adminRole.setName(RoleName.ROLE_ADMIN);

        Role userRole = new Role();
        userRole.setName(RoleName.ROLE_USER);

        user.setRoles(Set.of(adminRole, userRole));

        UserPrincipal principal = UserPrincipal.from(user);

        assertThat(principal.getUserId()).isEqualTo(TEST_USER_ID);
        assertThat(principal.getEmail()).isEqualTo("user@example.com");
        assertThat(principal.getPassword()).isEmpty();
        assertThat(principal.isEnabled()).isTrue();

        assertThat(principal.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_USER");
    }

    @Test
    void shouldReturnEmptyAuthoritiesWhenUserHasNoRoles() {
        user.setRoles(Collections.emptySet());

        UserPrincipal principal = UserPrincipal.from(user);

        assertThat(principal.getAuthorities()).isEmpty();
    }

    @Test
    void shouldPreserveDisabledStatus() {
        user.setEnabled(false);
        user.setRoles(Collections.emptySet());

        UserPrincipal principal = UserPrincipal.from(user);

        assertThat(principal.isEnabled()).isFalse();
    }

    @Test
    void shouldMapAllAssignedRolesToAuthorities() {
        Role adminRole = new Role();
        adminRole.setName(RoleName.ROLE_ADMIN);

        Role userRole = new Role();
        userRole.setName(RoleName.ROLE_USER);

        user.setRoles(Set.of(adminRole, userRole));

        UserPrincipal principal = UserPrincipal.from(user);

        assertThat(principal.getAuthorities())
                .hasSize(2)
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder(
                        "ROLE_ADMIN",
                        "ROLE_USER"
                );
    }

    @Test
    void shouldPreserveUserIdAndEmail() {
        user.setId(TEST_USER_ID);
        user.setEmail("another@example.com");
        user.setRoles(Collections.emptySet());

        UserPrincipal principal = UserPrincipal.from(user);

        assertThat(principal.getUserId()).isEqualTo(TEST_USER_ID);
        assertThat(principal.getEmail())
                .isEqualTo("another@example.com");
    }
}
