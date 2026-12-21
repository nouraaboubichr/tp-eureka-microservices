package com.example.client.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class Client {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 private Long id;
 @NotBlank private String nom;
 @NotNull @Min(0) @Max(130) private Float age;
}
