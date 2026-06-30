package com.spotwise.user.config;

import com.spotwise.user.entity.Seeker;
import com.spotwise.user.repository.SeekerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private SeekerRepository seekerRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Seeker seeker = seekerRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new CustomUserDetails(
                seeker.getId(),
                seeker.getEmail(),
                seeker.getPassword(),
                seeker.getRole(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + seeker.getRole().toUpperCase()))
        );
    }
}
