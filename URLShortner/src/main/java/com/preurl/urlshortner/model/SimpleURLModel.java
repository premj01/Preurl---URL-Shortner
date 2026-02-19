package com.preurl.urlshortner.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;


@Entity
@Data
public class SimpleURLModel {

    @Id
    @Column(length = 20 , nullable = false)
    private String shortURL;

    @Column(nullable = true)
    private String destinationUrl;

    private Date createdAt;

    private LocalDate expiry;

    /*
    * shortURL
    * destinationUrl
    * createdAt
    * expiry
    *
    * */

    public SimpleURLModel(){}

    public SimpleURLModel(String shortURL , String destinationUrl, LocalDate expiry ) {
        this.shortURL = shortURL;
        this.destinationUrl = destinationUrl;
        this.expiry = expiry;
        this.createdAt = new Date();
    }

}