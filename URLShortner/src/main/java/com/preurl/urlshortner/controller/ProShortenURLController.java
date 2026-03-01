package com.preurl.urlshortner.controller;

import com.preurl.urlshortner.dto.prourl.ProUrlRequest;
import com.preurl.urlshortner.dto.prourl.ProUrlResponse;
import com.preurl.urlshortner.dto.prourl.ProUrlUpdateKeyRequest;
import com.preurl.urlshortner.dto.prourl.ProUrlUpdateRequest;
import com.preurl.urlshortner.services.ProUrlService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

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

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteUrl(@PathVariable String id){
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("msg", service.deleteUrl(id)));
    }

    @PutMapping("/update")
    public ResponseEntity<?>updateUrl(@RequestBody ProUrlUpdateRequest proUrlUpdateRequest){

        return  ResponseEntity.status(HttpStatus.ACCEPTED).body(service.updateUrlData(proUrlUpdateRequest));
    }

    @PutMapping("/update/key")
    public ResponseEntity<?>updateUrlKey(@RequestBody ProUrlUpdateKeyRequest proUrlUpdateKeyRequest){

        return  ResponseEntity.status(HttpStatus.ACCEPTED).body(service.updateUrlDataKey(proUrlUpdateKeyRequest));
    }
}
