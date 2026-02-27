package com.preurl.urlshortner.repo;

import com.preurl.urlshortner.model.ProURLModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProUrlRepo extends JpaRepository<ProURLModel , String> {

}
