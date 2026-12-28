package com.example.sandwich.domain.productos;

import com.example.sandwich.domain.PersistenceId;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


/*
//como habra datos en esta clase abstracta que debera almacenarse -> debo agregar un Entity
@Entity
//como va a ser clase padre-hijo y las entidades se deben almacenar
// decidir que estrategia de relacion va a tener  --- MIRAR HERENCIA Y BASE DE DATOS.TXT
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
// el valor discrimatorio es para la base de datos , ya que al ser sigle table, y se unifican en una tabla
// debo crear el nombre del a columna y entonces agregar a sus subclases hijas , su tipo
@DiscriminatorColumn(name = "tipo_producto")
*/

// la idea actual -2026- seria que ahora productoPerse deja de ser abstracto , y pasa a ser una clase
// lo que va a cambiar justamente son las variantes y las variantes justamente tendra su nombre, precio, y su id
// ya dejo de pensarlo como abstraerme segun CANTIDAD (KG,CANTIDAD) con un precio y de este tenga 2 subclases
// las variantes pueden ser chica, mediana, grande - x12 - etc etc y tendra el precio del producto en si

@Entity
@Getter
@Setter
public class Producto extends PersistenceId {

  private String nombre;

  @Enumerated(EnumType.STRING)
  private Categoria categoria;

  private boolean activo = true; // para dar de baja o no el producto (si hay o no stock, si se vende o no se vende mas)

  //el dueño de la relacion sera Variante, por que ESTE o desde ACA se haran las modificaciones de precios
  @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Variante> variantes = new ArrayList<>();

  private String descripcion;

  // SABORES: no cambian el precio, solo son una opcion a elegir (ej: "Jamón y queso", "Atún").
  // @ElementCollection = una lista de valores simples (String) guardada en su propia tabla,
  // sin crear una entidad nueva. Tabla producto_sabor con columnas (producto_id, sabor).
  // Si la lista esta vacia (tortas, pan...), la pagina no muestra el select de sabor.
  @ElementCollection
  @CollectionTable(name = "producto_sabor", joinColumns = @JoinColumn(name = "producto_id"))
  @Column(name = "sabor")
  private List<String> sabores = new ArrayList<>();

  public void agregarSabores(String... nuevosSabores) {
    sabores.addAll(List.of(nuevosSabores));
  }

  public void agregarVariante(String nombre, BigDecimal precio) {
    Variante v = new Variante();
    v.setNombre(nombre);
    v.setPrecio(precio);
    v.setProducto(this);
    variantes.add(v);
  }
  // justamente como torta y pan no tiene SABOR perce, debo forzar al sistema a que si no hay sabores a elegir
  // se guarde en la bbdd. esto es para que el SERVICE lo use para cuando no hay SABOR FIJADO
  // y de ahi se va a rellenar o crear un OBJETO en la TABLA DE DATOS con el molde de PRODUCTO
  public boolean ofreceSabor(String sabor) {
    if (sabores.isEmpty()) {
      return sabor == null;          // sin sabores: solo vale "no elegir ninguno"
    }
    return sabores.contains(sabor);  // con sabores: tiene que estar en la lista
  }
}
