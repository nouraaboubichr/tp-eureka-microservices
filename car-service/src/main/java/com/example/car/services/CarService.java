package com.example.car.services;

import com.example.car.entities.Car;
import com.example.car.models.*;
import com.example.car.repositories.CarRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
@Service
public class CarService {
 private static final Logger log=LoggerFactory.getLogger(CarService.class);
 private final CarRepository repository;
 private final RestTemplate restTemplate;
 private final String clientUrl;
 public CarService(CarRepository repository,RestTemplate restTemplate,@Value("${lab.client-url}") String clientUrl) {
  this.repository=repository; this.restTemplate=restTemplate; this.clientUrl=clientUrl;
 }
 public List<CarResponse> findAll() {
  return repository.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(this::mapToCarResponse).toList();
 }
 public CarResponse findById(Long id) {
  return mapToCarResponse(repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Voiture non trouvée : "+id)));
 }
 private CarResponse mapToCarResponse(Car car) {
  Client client=null;
  try { client=restTemplate.getForObject(clientUrl+"{id}",Client.class,car.getClientId()); }
  catch(RestClientException e) { log.warn("Service client indisponible pour l'id {} : {}",car.getClientId(),e.getMessage()); }
  return CarResponse.builder().id(car.getId()).brand(car.getBrand()).model(car.getModel()).matricule(car.getMatricule()).client(client).build();
 }
}
