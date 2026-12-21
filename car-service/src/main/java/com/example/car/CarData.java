package com.example.car;

import com.example.car.entities.Car;
import com.example.car.repositories.CarRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import java.util.List;
@Configuration
public class CarData {
 @Bean @ConditionalOnProperty(name="lab.seed",havingValue="true")
 CommandLineRunner seedCars(CarRepository r) {
  return args -> { if (r.count()==0) r.saveAll(List.of(new Car(null,"Ford","2022","12 A 2345",1L),new Car(null,"Peugeot","208","45 B 6789",2L),new Car(null,"Renault","Clio","78 C 9012",3L))); };
 }
}
