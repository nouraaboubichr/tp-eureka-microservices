package com.example.car.entities;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class Car {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String brand;
 private String model;
 private String matricule;
 @Column(name="client_id",nullable=false) @JsonProperty("client_id") private Long clientId;
}
