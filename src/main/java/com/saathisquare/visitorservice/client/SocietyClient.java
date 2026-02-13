package com.saathisquare.visitorservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.saathisquare.visitorservice.dto.response.SocietyResponse;
import com.saathisquare.visitorservice.util.Response;

@FeignClient(name = "society-service", url = "${society-service.base-url}")
public interface SocietyClient {

    @GetMapping("/api/societies/{societyId}/{username}")
    ResponseEntity<Response<SocietyResponse>> getSocietyById(
            @PathVariable("societyId") String societyId,
            @PathVariable("username") String username);
}

