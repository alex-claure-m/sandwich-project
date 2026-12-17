package com.example.sandwich.controllers.armarpedidos;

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
@RequestMapping("/sandwich-miga")
public class SandwichisMigaController {

  private final TraductorService servicioTraduccion;

  @Autowired
  public SandwichisMigaController(TraductorService servicioTraduccion) {
    this.servicioTraduccion = servicioTraduccion;
  }

  @GetMapping("/")
  public String index(@AuthenticationPrincipal UserDetails userdetails, Model model){
    if (userdetails != null) {
      model.addAttribute("username", userdetails);
    }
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
    return "index"; //retorna el nombre de la vista a la cual quiero acceder
  }


  @GetMapping("/armar-pedidos/torta")
  public String tortas(@AuthenticationPrincipal UserDetails userdetails, Model model){
    if (userdetails != null) {
      model.addAttribute("username", userdetails);
    }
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

  @GetMapping("/armar-pedidos/alfajores")
  public String alfajores(@AuthenticationPrincipal UserDetails userdetails, Model model){
    if (userdetails != null) {
      model.addAttribute("username", userdetails);
    }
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

  @GetMapping("/armar-pedidos/pan")
  public String pan(@AuthenticationPrincipal UserDetails userdetails, Model model){
    if (userdetails != null) {
      model.addAttribute("username", userdetails);
    }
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
/*
@GetMapping("/armar-pedidos/sandwich-miga")
  public String mostrarProducto(Model model){
    List<Producto> productos= productoRepository.findBy
}
*/

}
