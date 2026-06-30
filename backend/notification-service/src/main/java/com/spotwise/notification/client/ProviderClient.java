package com.spotwise.notification.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;
import java.util.UUID;

@FeignClient(name = "provider-service", url = "http://localhost:8083")
public interface ProviderClient {

    @GetMapping("/internal/providers/{id}")
    Map<String, Object> getProviderById(@PathVariable("id") UUID id);
}
