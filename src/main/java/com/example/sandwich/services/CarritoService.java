package com.example.sandwich.services;

import com.example.sandwich.domain.compra.Carrito;
import com.example.sandwich.domain.compra.Comprador;
import com.example.sandwich.domain.productos.Producto;
import com.example.sandwich.domain.productos.Variante;
import com.example.sandwich.repository.CompradorRepository;
import com.example.sandwich.repository.UsuarioRepository;
import com.example.sandwich.repository.VarianteRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Service
public class CarritoService {
  private final CompradorRepository compradorRepository;
  private final UsuarioRepository usuarioRepository;
  private final VarianteRepository  varianteRepository;


  public CarritoService(CompradorRepository compradorRepository, UsuarioRepository usuarioRepository, VarianteRepository varianteRepository) {
    this.compradorRepository = compradorRepository;
    this.usuarioRepository = usuarioRepository;
    this.varianteRepository = varianteRepository;
  }
  @Transactional
  // debo buscar si existe ya un cliente en el sistema, si no existe creo uno y lo asocio con su user
  // si ya existe, entonces devuelvo su carrito de compra
  public Carrito carritoDe(String username){
   Optional<Comprador> encontrado = compradorRepository.findByClienteUsuario(username);
      if(encontrado.isEmpty()){
        Comprador nuevoComprador = new Comprador();
        nuevoComprador.setCliente(usuarioRepository.findByUsuario(username));
        nuevoComprador.setCarritoCompras(new Carrito());
        return compradorRepository.save(nuevoComprador).getCarritoCompras();
      }
      return encontrado.get().getCarritoCompras();
  }

  // @Transactional: todo el metodo es UNA sola operacion.
  // - si algo tira excepcion, no queda nada guardado a medias (rollback)
  // - el carrito que traje de la base queda "vigilado" por Hibernate: al terminar el metodo
  //   ve el Item nuevo en la lista y lo guarda solo (cascade de Carrito) -> no hace falta save
  // - variante.getProducto() es LAZY: solo se puede cargar mientras la transaccion esta abierta
  @Transactional
  public void agregar(String username, Long varianteId, String sabor, int cantidad) {
    // 1. cantidad: el formulario se puede tocar con F12, asi que valido aca tambien (robustez)
    if (cantidad < 1 || cantidad > 99) {
      throw new IllegalArgumentException("Cantidad inválida: " + cantidad);
    }

    // 2. la variante sale de la BASE por su id: el precio nunca viene del formulario
    Optional<Variante> encontrada = varianteRepository.findById(varianteId);
    if (encontrada.isEmpty()) {
      throw new IllegalArgumentException("No existe la variante " + varianteId);
    }
    Variante variante = encontrada.get();

    // 3. reglas del producto: le PREGUNTO al producto, no reviso su lista desde aca
    Producto producto = variante.getProducto();
    if (!producto.isActivo()) {
      throw new IllegalArgumentException("El producto " + producto.getNombre() + " no está disponible");
    }
    if (!producto.ofreceSabor(sabor)) {
      throw new IllegalArgumentException("Sabor inválido para " + producto.getNombre() + ": " + sabor);
    }

    // 4. la regla de "como se agrega" la sabe el Carrito (capa de dominio)
    carritoDe(username).agregar(variante, sabor, cantidad);
  }

}