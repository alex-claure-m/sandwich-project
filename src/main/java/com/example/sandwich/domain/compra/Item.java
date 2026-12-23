package com.example.sandwich.domain.compra;

import com.example.sandwich.domain.PersistenceId;
import com.example.sandwich.domain.productos.Producto;
import com.example.sandwich.domain.productos.Variante;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;


@Entity
@Setter
@Getter
public class Item extends PersistenceId {

  //cada carrito de compra contendra un producto y a su vez estara asociado con un comprador
  // un comprador contendra un carrito de compra y este carrito de compra tendra cada item de cada producto
  // que desee comprar
  /*
  * cuando un comprador decide agregar producto a su carrito
  * primero lo que sucede es que el el comprador agregra productos a su carrito pero no un producto perse
  * por que primero lo que agrega son los items de los productos (digamos que los que estan a la venta)
  * entonces la clase Item se relaciona a un producto en si
  * y la clase Comprador se relaciona con carrito de compras que tiene una lista de items
  * */
/*
  Clase Comprador: Representa al cliente que realiza las compras.
  Clase CarritoDeCompras: Representa el carrito de un comprador. Cada comprador tiene un único carrito activo, que contiene una colección de Item.
  Clase Item: Representa un producto específico en el carrito de compras. Cada Item está asociado con un Producto específico y tiene una cantidad y precio, calculado según el tipo de producto (por ejemplo, cantidad, peso, etc.).
  Clase abstracta Producto: Clase base para los distintos tipos de productos, como ProductoPorCantidad, ProductoPorKg, Torta, etc.
  Estructura de clases y relaciones
  Comprador tiene una relación uno a uno con CarritoDeCompras.
  CarritoDeCompras tiene una relación uno a muchos con Item.
  Item tiene una relación muchos a uno con Producto.
 */
  // recorda que el name  de @JoinColumn es como vas a llamar la columna -> si tenes dudas no isntancies
  // carrito necesita conocer al Item? ->

  /*
  @ManyToOne
  @JoinColumn(name="carrito_id")
	private Carrito unCarritoPorComprador;

  //un item es la referencia a un producto en particular, si no estuviese ITEM la relacion seria entree
  // producto - carrito -> y un producto puede estar en muchos carritos de compras y un carrito de compras tien emuchos productos
  // entonces item rompe esa relacion y aparece en el medio en la que : un producto puede estar ne muchos items
  @OneToOne
  // un producto necesita conocer a su item? no! , por que querria yo que un producto conozca ? por eso UNIDIRECCIONAL
  // pero un ITEM en realidad responde a un producto en si, entonces no es MANY-To-One , sino ONEtoONE
  private Producto producto;
*/
  //====>2026, como ya deja de apuntar a producto en si, va a ser itemVariable de producto
  // xq seran estas las que tendra los precios

  // ESTA VARIANTE , seria justamente la presentacion del producto.
  // sea 1/2kg con su PRECIO. o x12 con sus precio o x24 y su precio, etc
  @ManyToOne
  @JoinColumn(name ="variante_id")
  private Variante variante;

  //la idea es que no sea enum por que se va a tener que desplegar todo el proyecto de nuevo ante nuevos sabores
  // un string ofrece mejor, ahora. el item solo tendra un sabor en si
  // y por que por aca?? -> por que los sabores en si PODRIA no ser algo del producto perse, es un AGREGADO externo
  // que el cliente puede aprovechar y añadir (CLAVE!)
  // (como ademas ... esto no tiene comportamientos, ya que no tiene un precio propio o alguna regla propia x cada sabor..
  // // es mas interesante que justamente se mantenga como string y no CREAR una CLASE SABOR , que, recorda,
  // un SABOR para que sea CLASE es por que tiene COMPORTAMIENTO)
  @Column(name="sabor")
  private String sabor;

  @Column(name="cantidad")
  private int cantidad;

  @Column(name="precio_unitario", precision = 10, scale = 2)
  private BigDecimal precioUnitario;

  public BigDecimal getSubtotal(){
    return this.getPrecioUnitario().multiply(BigDecimal.valueOf(cantidad));
  }

}

