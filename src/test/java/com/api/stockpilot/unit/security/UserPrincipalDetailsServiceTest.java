package com.api.stockpilot.unit.security;

import com.api.stockpilot.security.UserPrincipal;
import com.api.stockpilot.security.UserPrincipalDetailsService;
import com.api.stockpilot.user.User;
import com.api.stockpilot.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserPrincipalDetailsServiceTest {
    @Mock
    private UserRepository userRepo;

    @InjectMocks
    private UserPrincipalDetailsService userPrincipalDetailsService;

    private UserPrincipal userPrincipal;
    private User user;
    private static final UUID TEST_USER_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    @BeforeEach
    void setUp() {
        userPrincipal = new UserPrincipal(
                TEST_USER_ID,
                "user@example.com",
                "",
                Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")),
                true
        );

        user = new User();
        user.setId(TEST_USER_ID);
        user.setEmail("user@example.com");
        user.setEnabled(true);
    }

    @Test
    void shouldThrowExceptionWhenUsernameDoesNotExist() {
        String email = "non-existent user";

        when(userRepo.findByEmail(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userPrincipalDetailsService.loadUserByUsername(email))
                .isInstanceOf(UsernameNotFoundException.class);

        verify(userRepo, times(1)).findByEmail(email);
    }

    @Test
    void shouldReturnUserWhenUsernameExists() {
        String email = "user@example.com";

        when(userRepo.findByEmail(email)).thenReturn(Optional.of(user));

        UserPrincipal currentUserPrincipal = userPrincipalDetailsService.loadUserByUsername(email);

        assertThat(currentUserPrincipal.getUserId())
                .isEqualTo(userPrincipal.getUserId());
        assertThat(currentUserPrincipal.getUsername())
                .isEqualTo(userPrincipal.getEmail());
        verify(userRepo, times(1)).findByEmail(email);
    }
}
