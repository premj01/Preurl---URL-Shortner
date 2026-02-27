package com.preurl.urlshortner.services;

import com.preurl.urlshortner.dto.prourl.ProUrlRequest;
import com.preurl.urlshortner.dto.prourl.ProUrlResponse;
import com.preurl.urlshortner.model.ProURLModel;
import com.preurl.urlshortner.repo.ProUrlRepo;
import com.preurl.urlshortner.repo.SimpleUrlRepo;
import com.preurl.urlshortner.util.UrlShortnerEncoder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ProUrlService {

    private final CounterService counterrepo;
    private final ProUrlRepo urlRepo;

    @Value("${app.backend.url}")
    private String backendUrl;


    public ProUrlResponse shortenUrl(ProUrlRequest proUrlRequest) {

        try{
            long id = counterrepo.getNextValue();
            String url = "s".concat(UrlShortnerEncoder.encodeurl(id));

//          Data of the model to be stored
            ProURLModel data = new ProURLModel();

            data.setActive(proUrlRequest.isActive());

//           Destination URL
            if(proUrlRequest.getUrl() != null && !proUrlRequest.getUrl().isBlank()){
                URI uri = new URI(proUrlRequest.getUrl());
                String scheme = uri.getScheme();

                if( (scheme.equals("http") ||(scheme.equals("https")))){
                    data.setDestinationUrl(proUrlRequest.getUrl());
                }
            }
//           shortUrl
            if(url != null){
                data.setShortUrl(url);
            }else {
                throw new RuntimeException("Something is wrong in counter component");
            }

//          clickcount  if not then -1 value
            data.setRemainingClicks(proUrlRequest.isRemainingClicksEnabled() && proUrlRequest.getRemainingClicks()>0 ? proUrlRequest.getRemainingClicks():-1);


//          Expiry date
            LocalDate expiry = proUrlRequest.getTimeExpiry();
            if (expiry == null) {
                expiry = LocalDate.now().plusYears(1);
            }
            if (!expiry.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("Expiry must be future date");
            }
            data.setTimeExpiry(expiry);


//          set userId
            String userId = proUrlRequest.getUserId();
            if (userId == null || userId.isBlank()) {
                throw new IllegalArgumentException("UserId required");
            }
            data.setUserId(userId);

//            password protected
            if(proUrlRequest.isPasswordEnabled() && !proUrlRequest.getPassHash().isEmpty()){
                data.setPassHash(proUrlRequest.getPassHash());
            }

            urlRepo.save(data);
            return  new ProUrlResponse(backendUrl+"/"+url, proUrlRequest.getUrl() , proUrlRequest.getTimeExpiry() , "Successfully created short url with id: " + url );

        }catch (Exception e){
            throw new RuntimeException( "failed to create short url" + e.getMessage());
        }

    }
}
