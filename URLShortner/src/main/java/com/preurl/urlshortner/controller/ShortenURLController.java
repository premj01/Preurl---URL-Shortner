package com.preurl.urlshortner.controller;

import com.preurl.urlshortner.dto.URLBodyData;
import com.preurl.urlshortner.dto.URLResponceData;
import com.preurl.urlshortner.services.ShortenURLService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ShortenURLController {

    @Autowired
    ShortenURLService service ;

    @PostMapping("/shorturl")
    public ResponseEntity<?> shortenUrl(@RequestBody URLBodyData urlBodyData){

            URLResponceData rs = service.shortenurl(urlBodyData.getUrl());
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(rs);
    }
}