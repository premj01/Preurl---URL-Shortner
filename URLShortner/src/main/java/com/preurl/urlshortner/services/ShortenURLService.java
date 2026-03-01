package com.preurl.urlshortner.services;


import com.preurl.urlshortner.exception.InvalidFieldException;
import com.preurl.urlshortner.model.SimpleURLModel;
import com.preurl.urlshortner.dto.URLResponceData;
import com.preurl.urlshortner.repo.SimpleUrlRepo;
import com.preurl.urlshortner.util.UrlShortnerEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ShortenURLService {

    private final CounterService counterrepo;
    private final SimpleUrlRepo urlrepo;

    @Value("${app.backend.url}")
    private String backendUrl;

    public URLResponceData shortenurl(String destinationUrl)  {

        if(destinationUrl==null || destinationUrl.isBlank()){
            throw new InvalidFieldException("Link should not be blank");
        }


        try{
            URI uri = new URI(destinationUrl);
            long id = counterrepo.getNextValue();
            String url = UrlShortnerEncoder.encodeurl(id);
            SimpleURLModel data = new SimpleURLModel(url , destinationUrl , LocalDate.now().plusMonths(2));
            urlrepo.save(data);
            return  new URLResponceData( backendUrl+"/"+url);
        }catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }
}
