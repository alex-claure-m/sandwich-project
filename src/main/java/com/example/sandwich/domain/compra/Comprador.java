package com.example.sandwich.domain.compra;

import com.example.sandwich.domain.PersistenceId;
import com.example.sandwich.domain.clients.Persona;
import com.example.sandwich.domain.clients.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Comprador extends PersistenceId {

  @OneToOne // necesito que Cliente conozca la clase Comprador? NO, no me interesa que cliente conozca que es un comprador
  // ya por dentro se sabe que lo sera -> unidireccional
  // solo agrego anotacion de relacion en esta clase
  // esta bien agregar que el comprador es el usuario en si, y no la persona
  @JoinColumn(name = "usuario",referencedColumnName = "id")
  private Usuario cliente;

  private String medioDePago; //bueno, no hay implementacion de esto

  /*
  * 2026
  * EN CAMBIO, el comprador esta INTEGRAMENTE ligado con un cliente por es es UN CLIENTE
  * y si es un CLIENTE, entonces debe conocer al CARRITO*/
  @OneToOne(cascade = CascadeType.ALL)
  @JoinColumn(name="carrito_id", referencedColumnName = "id")
  private Carrito carritoCompras;
}
