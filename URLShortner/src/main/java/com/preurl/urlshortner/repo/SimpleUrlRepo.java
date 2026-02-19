package com.preurl.urlshortner.repo;

import com.preurl.urlshortner.model.SimpleURLModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleUrlRepo extends JpaRepository<SimpleURLModel,String> {

}
