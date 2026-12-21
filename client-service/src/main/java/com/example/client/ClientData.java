package com.example.client;

import com.example.client.entities.Client;
import com.example.client.repositories.ClientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import java.util.List;
@Configuration
public class ClientData {
 @Bean @ConditionalOnProperty(name="lab.seed",havingValue="true")
 CommandLineRunner seedClients(ClientRepository r) {
  return args -> { if (r.count()==0) r.saveAll(List.of(new Client(null,"Amine SAFI",23f),new Client(null,"Amal ALAOUI",22f),new Client(null,"Samir RAMI",22f))); };
 }
}
