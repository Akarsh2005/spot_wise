package com.spotwise.provider.config;

import com.spotwise.provider.entity.Provider;
import com.spotwise.provider.repository.ProviderRepository;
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
    private ProviderRepository providerRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Provider provider = providerRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Provider not found with email: " + email));

        return new CustomUserDetails(
                provider.getId(),
                provider.getEmail(),
                provider.getPassword(),
                provider.getRole(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + provider.getRole().toUpperCase()))
        );
    }
}
