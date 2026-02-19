package com.preurl.urlshortner.repo;

import com.preurl.urlshortner.model.Counter;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CounterRepo extends JpaRepository<Counter,Integer> {

//    @Modifying
//    @Transactional
//    @Query("UPDATE Counter c SET c.val = 10000 where c.id = :id")
//    void setInitialCounterValue(@Param("id")Long id);

    @Modifying
    @Transactional
    @Query("UPDATE Counter c SET c.val = c.val+1 where c.id = :id")
    int incrementCounter(@Param("id")Long id);

    @Query("SELECT c.val FROM Counter c WHERE c.id = :id")
    Long getNewValue(@Param("id") Long id);
}
