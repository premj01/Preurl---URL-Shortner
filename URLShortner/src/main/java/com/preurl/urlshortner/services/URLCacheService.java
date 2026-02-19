package com.preurl.urlshortner.services;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class URLCacheService {

    private  final Map <String , String>urlcache = new ConcurrentHashMap<>();
    public void put(String shorten, String originURL){
        urlcache.put(shorten, originURL);
    }
    public String get(String shorten){
        return urlcache.get(shorten);
    }
    public Map<String,String>getAll(){
        return urlcache;
    }
}
