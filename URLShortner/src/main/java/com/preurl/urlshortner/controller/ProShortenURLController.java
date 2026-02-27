package com.preurl.urlshortner.controller;

import com.preurl.urlshortner.dto.prourl.ProUrlRequest;
import com.preurl.urlshortner.dto.prourl.ProUrlResponse;
import com.preurl.urlshortner.services.ProUrlService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProShortenURLController {

    ProUrlService service;

    public ProShortenURLController(ProUrlService proUrlService)
    {
        this.service = proUrlService;
    }

    @PostMapping("/pro/url")
    public ResponseEntity<ProUrlResponse> createShortUrl (@RequestBody ProUrlRequest proUrlRequest){

        ProUrlResponse res = service.shortenUrl(proUrlRequest);
        return new ResponseEntity<>(res , HttpStatus.CREATED);
    }
}
