package com.example.sandwich.controllers.armarpedidos;

import com.example.sandwich.domain.productos.Categoria;
import com.example.sandwich.repository.ProductoRepository;
import com.example.sandwich.services.translate.TraductorService;
import com.example.sandwich.services.weather.ServicioClimaOpenSource;
import com.example.sandwich.services.weather.model.Pais;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;

@Controller
@RequestMapping("/armar-pedidos")
public class ArmarPedisosController {

  private final TraductorService servicioTraduccion;
  private final ProductoRepository productoRepository;

  @Autowired
  public ArmarPedisosController(TraductorService servicioTraduccion, ProductoRepository productoRepository) {
    this.servicioTraduccion = servicioTraduccion;
    this.productoRepository = productoRepository;
  }

  @GetMapping("/sandwich-miga")
  public String sanguchitosMiga(@AuthenticationPrincipal UserDetails userdetails, Model model){
    if (userdetails != null) {
      model.addAttribute("username", userdetails);
    }
    model.addAttribute("productos",
        productoRepository.findByCategoriaAndActivoTrue(Categoria.SANDWICH_MIGA));
  try {

    //seteare todo servicio como clima y uno mas si no me equivoco
    ServicioClimaOpenSource servicioClima = ServicioClimaOpenSource.getInstance();
    Pais lugar = servicioClima.getCountry("Buenos Aires");
    String descripcionTraducido = servicioTraduccion.translaterText(lugar.getWheaterDescripcionPpal());
    model.addAttribute("ciudad",lugar.getNombreCiudad());
    model.addAttribute("sensacionTermica",lugar.getSensacionTermicaActual() );
    model.addAttribute("viento", lugar.getSpeedWind());
    model.addAttribute("descripcion", descripcionTraducido);
    model.addAttribute("icono", lugar.getWheaterIcon());
    model.addAttribute("temperaturaActual", lugar.getTemepraturaActual());
    model.addAttribute("temperaturaMinima", lugar.getTemperaturaMinima());
    model.addAttribute("temperaturaMaxima", lugar.getTemperaturaMaxima());
    System.out.println("traduccion:" + descripcionTraducido);
  }catch (
  IOException e) {
    model.addAttribute("error", "no se pudo obtener datos");
  }
    return "sandwichMiga"; //retorna el nombre de la vista a la cual quiero acceder

}
  @GetMapping("/torta")
  public String tortas(@AuthenticationPrincipal UserDetails userdetails, Model model){
    if (userdetails != null) {
      model.addAttribute("username", userdetails);
    }
    model.addAttribute("productos",
        productoRepository.findByCategoriaAndActivoTrue(Categoria.TORTA));
    try {

      //seteare todo servicio como clima y uno mas si no me equivoco
      ServicioClimaOpenSource servicioClima = ServicioClimaOpenSource.getInstance();
      Pais lugar = servicioClima.getCountry("Buenos Aires");
      String descripcionTraducido = servicioTraduccion.translaterText(lugar.getWheaterDescripcionPpal());
      model.addAttribute("ciudad",lugar.getNombreCiudad());
      model.addAttribute("sensacionTermica",lugar.getSensacionTermicaActual() );
      model.addAttribute("viento", lugar.getSpeedWind());
      model.addAttribute("descripcion", descripcionTraducido);
      model.addAttribute("icono", lugar.getWheaterIcon());
      model.addAttribute("temperaturaActual", lugar.getTemepraturaActual());
      model.addAttribute("temperaturaMinima", lugar.getTemperaturaMinima());
      model.addAttribute("temperaturaMaxima", lugar.getTemperaturaMaxima());
      System.out.println("traduccion:" + descripcionTraducido);
    }catch (
        IOException e) {
      model.addAttribute("error", "no se pudo obtener datos");
    }

    return "torta"; //retorna el nombre de la vista a la cual quiero acceder
  }

  @GetMapping("/alfajores")
  public String alfajores(@AuthenticationPrincipal UserDetails userdetails, Model model){
    if (userdetails != null) {
      model.addAttribute("username", userdetails);
    }
    model.addAttribute("productos",
        productoRepository.findByCategoriaAndActivoTrue(Categoria.ALFAJOR));
    try {

      //seteare todo servicio como clima y uno mas si no me equivoco
      ServicioClimaOpenSource servicioClima = ServicioClimaOpenSource.getInstance();
      Pais lugar = servicioClima.getCountry("Buenos Aires");
      String descripcionTraducido = servicioTraduccion.translaterText(lugar.getWheaterDescripcionPpal());
      model.addAttribute("ciudad",lugar.getNombreCiudad());
      model.addAttribute("sensacionTermica",lugar.getSensacionTermicaActual() );
      model.addAttribute("viento", lugar.getSpeedWind());
      model.addAttribute("descripcion", descripcionTraducido);
      model.addAttribute("icono", lugar.getWheaterIcon());
      model.addAttribute("temperaturaActual", lugar.getTemepraturaActual());
      model.addAttribute("temperaturaMinima", lugar.getTemperaturaMinima());
      model.addAttribute("temperaturaMaxima", lugar.getTemperaturaMaxima());
      System.out.println("traduccion:" + descripcionTraducido);
    }catch (
        IOException e) {
      model.addAttribute("error", "no se pudo obtener datos");
    }
    return "alfajores"; //retorna el nombre de la vista a la cual quiero acceder
  }

  @GetMapping("/pan")
  public String pan(@AuthenticationPrincipal UserDetails userdetails, Model model){
    if (userdetails != null) {
      model.addAttribute("username", userdetails);
    }
    model.addAttribute("productos",
        productoRepository.findByCategoriaAndActivoTrue(Categoria.PAN));
    try {

      //seteare todo servicio como clima y uno mas si no me equivoco
      ServicioClimaOpenSource servicioClima = ServicioClimaOpenSource.getInstance();
      Pais lugar = servicioClima.getCountry("Buenos Aires");
      String descripcionTraducido = servicioTraduccion.translaterText(lugar.getWheaterDescripcionPpal());
      model.addAttribute("ciudad",lugar.getNombreCiudad());
      model.addAttribute("sensacionTermica",lugar.getSensacionTermicaActual() );
      model.addAttribute("viento", lugar.getSpeedWind());
      model.addAttribute("descripcion", descripcionTraducido);
      model.addAttribute("icono", lugar.getWheaterIcon());
      model.addAttribute("temperaturaActual", lugar.getTemepraturaActual());
      model.addAttribute("temperaturaMinima", lugar.getTemperaturaMinima());
      model.addAttribute("temperaturaMaxima", lugar.getTemperaturaMaxima());
      System.out.println("traduccion:" + descripcionTraducido);
    }catch (
        IOException e) {
      model.addAttribute("error", "no se pudo obtener datos");
    }
    return "pan"; //retorna el nombre de la vista a la cual quiero acceder
  }



}
