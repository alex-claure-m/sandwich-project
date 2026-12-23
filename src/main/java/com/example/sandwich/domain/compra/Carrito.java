package com.example.sandwich.domain.compra;

import com.example.sandwich.domain.PersistenceId;
import com.example.sandwich.domain.productos.Variante;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class Carrito extends PersistenceId {
  	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    //quiero que ver bidireccional o udireccional? -> necesito que el/los productos conozca a CARRITO? NO! -> UNIDIRECCIONAL
    //entonces una anotacion MANYtoOne en ITEM
    // tiene sentido que un carrito deba conocer todos los item que fueron seleccionados para la sumatoria y claculo subtotal
    // : se lee: UN CARRITO conoce MUCHOS ITEMS
    // el JOINCOLUMN hace que se cree una columna en la tabla ITEM
    @JoinColumn(name="carrito_id")
		private List<Item> itemsProductos = new ArrayList<>();

    /*
    * 2026
    * TIENE SENTIDO QUE CARRITO conozca a COMPRADOR?
    *  por que un carrito debe llegar ligado y en todo caso es el COMPRADOR que conoce al CARRITO
    *  ya que el cliente se loggea, entonces al estar loggeado, ya es un comprador(o potencial comprador)
    *
    *
    @OneToOne(mappedBy = "carritoCompras",cascade = CascadeType.ALL)
    private Comprador comprador;
    */


    //el carrito sumara todos aquellos productos que estan en mi lista de items que selecciono el cliente
    public BigDecimal getTotal(){
        BigDecimal total = BigDecimal.ZERO;
        for(Item item : itemsProductos){
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public void agregar(Variante unaVariante, String sabor, int cantidad){
        Item nuevo = new Item();
        nuevo.setVariante(unaVariante);
        nuevo.setSabor(sabor);
        nuevo.setCantidad(cantidad);
        nuevo.setPrecioUnitario(unaVariante.getPrecio());
        itemsProductos.add(nuevo);           // ← siempre se ejecuta
    }

    // NO CUENTA ITEMS que tiene dentro de cada CARRITO, sino mas bien
    // CUANTAS UNIDADES TENES de todos ITEMS
    public int getCantidadProductosDelItem(){
        /*int total = 0;
        for (Item item : itemsProductos) {
            total = total + item.getCantidad();    // le pregunto a cada ítem su cantidad
        }
        return total;*/
        return itemsProductos.stream().mapToInt(Item::getCantidad).sum();
    }



}
