package com.preurl.urlshortner.controller;


import com.preurl.urlshortner.services.RedirectionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;


@RestController
public class RedirectController {

    public final RedirectionService service;
    public RedirectController(RedirectionService service){
        this.service = service;
    }

    @GetMapping("/{shortenKey}")
    public ResponseEntity<?> redirect (@PathVariable String shortenKey) {

            if(shortenKey.charAt(0) == 's') {
                return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY)
                        .location(service.getProDestinationUrl(shortenKey))
                        .build();
            }else{
                return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY)
                    .location(service.getDestinationUrl(shortenKey))
                    .build();
            }


    }
}
