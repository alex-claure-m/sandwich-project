package com.example.sandwich.controllers;

import com.example.sandwich.services.CarritoService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

  private final CarritoService carritoService;

  public CarritoController(CarritoService carritoservice){
    this.carritoService = carritoservice;
  }

  @PostMapping("/agregar")
  public  String agregar(@AuthenticationPrincipal UserDetails user, @RequestParam Long varianteId,
                         @RequestParam(required=false) String sabor,
                         @RequestParam(defaultValue = "1") int cantidad,
                         @RequestHeader(value = "Referer",required = false) String precedencia ){
    carritoService.agregar(user.getUsername(),varianteId,sabor,cantidad);
    if(precedencia != null){
      return "redirect:"+ precedencia;
    }
    return "redirect:/armar-pedidos/sandwich-miga";
  }

}
