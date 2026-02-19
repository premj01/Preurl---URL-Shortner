package com.preurl.urlshortner.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "globle_counter")
public class Counter {
    @Id
    private long id;
    @Column(nullable = false)
    private long val;
}
