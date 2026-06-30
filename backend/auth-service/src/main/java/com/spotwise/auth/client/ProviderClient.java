package com.spotwise.auth.client;

import com.spotwise.auth.dto.AuthResponse;
import com.spotwise.auth.dto.ProviderCredential;
import com.spotwise.auth.dto.ProviderRegisterRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "provider-service", url = "http://localhost:8083")
public interface ProviderClient {

    @PostMapping("/internal/providers")
    AuthResponse.ProviderResponse createProvider(@RequestBody ProviderRegisterRequest request);

    @GetMapping("/internal/providers/by-email")
    ProviderCredential getProviderByEmail(@RequestParam("email") String email);
}
