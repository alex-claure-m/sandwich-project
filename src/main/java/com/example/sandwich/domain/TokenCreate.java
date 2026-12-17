package com.example.sandwich.domain;

import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

import java.util.UUID;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;

//es un servicio en si, debido a que en usuarioService
// tiene un autowired y si no tiene service o configuration annotation
// no podre crear un token en usuarioService



@Service
public class TokenCreate {
  private static final SecureRandom RANDOM = new SecureRandom();

  public String tokenGenerate(){
    return String.format("%04d", RANDOM.nextInt(10000));
  }
}
