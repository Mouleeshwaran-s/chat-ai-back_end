package com.ai.v1.chatAI.security;

import com.ai.v1.chatAI.repo.UserRepository;
import com.ai.v1.chatAI.repo.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomReactiveUserDetailsService implements ReactiveUserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Override
    public Mono<UserDetails> findByUsername(String email) {
        return userRepository.findByEmail(email)
                .switchIfEmpty(Mono.error(new UsernameNotFoundException("User not found: " + email)))
                .flatMap(user -> userRoleRepository.findAllByUserId(user.getId())
                        .collectList()
                        .map(userRoles -> {
                            List<SimpleGrantedAuthority> authorities = userRoles.stream()
                                    .map(roleObj -> new SimpleGrantedAuthority("ROLE_" + roleObj.getRole()))
                                    .collect(Collectors.toList());

                            return org.springframework.security.core.userdetails.User
                                    .withUsername(user.getUsername())
                                    .password(user.getPassword())
                                    .authorities(authorities)
                                    .build();
                        }));
    }

}
