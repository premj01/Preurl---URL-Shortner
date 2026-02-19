package com.preurl.urlshortner.services;

import com.preurl.urlshortner.model.SimpleURLModel;
import com.preurl.urlshortner.repo.SimpleUrlRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class RedirectionService {

    private final SimpleUrlRepo urlrepo;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    public URI getDestinationUrl(String shortenKey)   {
        SimpleURLModel data = urlrepo.findById(shortenKey).orElse(null);

        if(data == null){
            return  UriComponentsBuilder.fromUriString(frontendUrl+"/error")
                    .queryParam("type" , "Not Found")
                    .queryParam("code" , shortenKey)
                    .build()
                    .toUri();
        }

        if(data.getExpiry().isBefore(LocalDate.now())){
            return  UriComponentsBuilder.fromUriString(frontendUrl+"/error")
                    .queryParam("type" , "Link Expired")
                    .queryParam("code" , shortenKey)
                    .queryParam("Destination", data.getDestinationUrl())
                    .build()
                    .toUri();
        }
        return  UriComponentsBuilder.fromUriString(data.getDestinationUrl())
                .queryParam("from" , frontendUrl)
                .build()
                .toUri();
    }
}