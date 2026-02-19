package com.preurl.urlshortner.services;

import com.preurl.urlshortner.model.Counter;
import com.preurl.urlshortner.repo.CounterRepo;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class CounterService {

    private final CounterRepo counter;

    public CounterService(CounterRepo counter){
        this.counter = counter;
    }

    @PostConstruct
    @Transactional
    public void init(){
//        counter.setInitialCounterValue(1L);
        if(!counter.existsById(1)){

        Counter counter1 = new Counter();
        counter1.setId(1);
        counter1.setVal(1000000);
        counter.save(counter1);
        }

    }

    @Transactional
    public synchronized long getNextValue(){
        counter.incrementCounter(1L);
        return counter.getNewValue(1L);
    }

}
