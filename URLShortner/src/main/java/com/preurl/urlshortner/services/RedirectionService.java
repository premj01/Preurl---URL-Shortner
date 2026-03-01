package com.preurl.urlshortner.services;

import com.preurl.urlshortner.exception.RedirectionLinkNotFoundException;
import com.preurl.urlshortner.model.ProURLModel;
import com.preurl.urlshortner.model.SimpleURLModel;
import com.preurl.urlshortner.repo.ProUrlRepo;
import com.preurl.urlshortner.repo.SimpleUrlRepo;
import jakarta.transaction.Transactional;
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
    private final ProUrlRepo proUrlRepo;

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
//      handles correct url
        try {
            URI uri = new URI(data.getDestinationUrl());
            if(uri.getScheme() == null ){
                throw new RedirectionLinkNotFoundException("Warming: Opening this link can be dangerous");
            }else{
            if(uri.getScheme().equals("http") || uri.getScheme().equals("https")){
                System.out.println("try");
                return  uri;
            }else {
                return  UriComponentsBuilder.fromUriString(frontendUrl+"/error")
                        .queryParam("type" , "Invalid URL Data")
                        .queryParam("code" , shortenKey)
                        .build()
                        .toUri();
            }
            }
        } catch (Exception e) {
            throw new RedirectionLinkNotFoundException("URL is Invalid");
        }


    }


    @Transactional
    public URI getProDestinationUrl(String shortenKey) {

        ProURLModel model =  proUrlRepo.findById(shortenKey).orElseThrow(()-> new RedirectionLinkNotFoundException("Short URL not Found!!!"));
        System.out.println(model.getClickCount());
        if(!model.isActive()){
            throw new RedirectionLinkNotFoundException("Link is disabled..");
        }

        if(model.getTimeExpiry()==null || model.getTimeExpiry().isBefore(LocalDate.now())){
            throw new RedirectionLinkNotFoundException("Link has been expired.. ");
        }

        if(model.getDestinationUrl()==null || model.getDestinationUrl().isBlank()){
            throw new RedirectionLinkNotFoundException("Try after sometime...No destination found");
        }

        if((model.getRemainingClicks()-model.getClickCount())==0){
            throw new RedirectionLinkNotFoundException("Link has hit it's limit");
        }

//        if(model.getPassHash())
        model.setClickCount(model.getClickCount()+1);

        try{
            return new URI(model.getDestinationUrl());
        }catch (Exception e){
            throw new RedirectionLinkNotFoundException(e.getMessage());
        }

    }
}