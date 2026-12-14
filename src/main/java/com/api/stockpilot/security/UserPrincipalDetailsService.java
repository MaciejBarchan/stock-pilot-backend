package com.api.stockpilot.security;

import com.api.stockpilot.user.User;
import com.api.stockpilot.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@NullMarked
@RequiredArgsConstructor
@Service
public class UserPrincipalDetailsService implements UserDetailsService {
    private final UserRepository userRepo;

    @Override
    public UserPrincipal loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepo.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return UserPrincipal.from(user);
    }
}
