package com.preurl.urlshortner.services;

import com.preurl.urlshortner.dto.prourl.*;
import com.preurl.urlshortner.exception.InvalidFieldException;
import com.preurl.urlshortner.model.ProURLModel;
import com.preurl.urlshortner.repo.ProUrlRepo;
import com.preurl.urlshortner.util.UrlShortnerEncoder;
import com.preurl.urlshortner.util.validator.AlphaNumericValidator;
import jakarta.transaction.Transactional;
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
                data.setShortUrl(url);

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

    @Transactional
    public String deleteUrl(String id) {

        ProURLModel model = urlRepo.findById(id).orElseThrow(()->new InvalidFieldException(backendUrl+"/"+id+" URL not Found"));
        urlRepo.deleteById(id);
        return "Successfully Deleted :"+model.getDestinationUrl();
    }


@Transactional
    public ProUrlViewToUser updateUrlData(ProUrlUpdateRequest req) {

        ProURLModel model = urlRepo.findById(req.getShortUrl()).orElseThrow(()->new InvalidFieldException("Record not found .. either deleted or malacious activity detected"));

        if (!model.getUserId().equals(req.getUserId())) {
            throw new InvalidFieldException("Unauthorized");
        }

        if(req.getIsActive() != null){
            model.setActive(req.getIsActive().equalsIgnoreCase("true"));
        }


        if(req.getDestinationUrl()!=null){
            try{
                URI uri = new URI(req.getDestinationUrl());
                if (!uri.isAbsolute()) {
                    throw new IllegalArgumentException("URL must include scheme (http/https)");
                }
                model.setDestinationUrl(uri.toString());
            }catch (Exception e){
                throw new RuntimeException(e.getMessage() + req.getDestinationUrl());
            }
        }
        if(req.getTimeExpiry()!=null){
            if(req.getTimeExpiry().isBefore(LocalDate.now())){
                throw new InvalidFieldException("Expiry must be future");
            }
            model.setTimeExpiry(req.getTimeExpiry());
        }

        if(req.getRemainingClicks() != (-2) && req.getRemainingClicks()>0)
        {
            model.setRemainingClicks(req.getRemainingClicks()+model.getRemainingClicks());
        }
//        password hashing remaining here
        if (req.getPassword() != null) {
            model.setPassHash(req.getPassword());
        }
//        last modified
        model.setLastModified(LocalDate.now());



        return ProUrlViewToUser.convertToViewDTO(model,backendUrl);
        }

    @Transactional
    public ProUrlViewToUser updateUrlDataKey(ProUrlUpdateKeyRequest req) {

        if (req.getNewShortUrl() == null || req.getNewShortUrl().isBlank()) {
            throw new InvalidFieldException("New URL key is required");
        }

        if (req.getNewShortUrl().equals(req.getShortUrl())) {
            throw new InvalidFieldException("Updating to same Shortlink");
        }


        ProURLModel model = urlRepo.findById(req.getShortUrl()).orElseThrow(() -> new InvalidFieldException("Record Not Found"));

        if (!model.getUserId().equals(req.getUserId())) {
            throw new IllegalArgumentException("Unauthorized to modify Link");
        }

        String newUrl = "s" + req.getNewShortUrl();
        if (!AlphaNumericValidator.validate(newUrl)) {
            throw new InvalidFieldException("Only a-Z, _ and - allowed");
        }

        if (urlRepo.existsById(newUrl)) {
            throw new InvalidFieldException("URL Already exist try something different or use :" + backendUrl + "/" + req.getShortUrl());
        }

        ProURLModel newModel = new ProURLModel();
        newModel.setShortUrl(newUrl);
        newModel.setUserId(model.getUserId());
        newModel.setActive(model.isActive());
        newModel.setDestinationUrl(model.getDestinationUrl());
        newModel.setTimeExpiry(model.getTimeExpiry());
        newModel.setRemainingClicks(model.getRemainingClicks());
        newModel.setPassHash(model.getPassHash());
        newModel.setClickCount(model.getClickCount());
        newModel.setLastModified(model.getLastModified());
        newModel.setCreatedAt(model.getCreatedAt());

        urlRepo.save(newModel);
        urlRepo.delete(model);

        return ProUrlViewToUser.convertToViewDTO(newModel,backendUrl);


    }


}


