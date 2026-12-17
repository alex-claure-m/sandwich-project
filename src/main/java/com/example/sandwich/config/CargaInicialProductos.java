package com.example.sandwich.config;

import com.example.sandwich.domain.productos.Categoria;
import com.example.sandwich.domain.productos.Producto;
import com.example.sandwich.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/*
 * Carga los productos la PRIMERA vez que arranca la app (cuando la tabla producto esta vacia).
 *
 * - CommandLineRunner: Spring ejecuta run() una sola vez, al terminar de arrancar
 *   (Hibernate ya creo las tablas).
 * - Si ya hay productos, no hace nada: asi no se duplican en cada reinicio.
 *   Por eso, cambiar un precio ACA despues de la primera carga no tiene efecto:
 *   los precios se cambian en la base (UPDATE variante SET precio = ... WHERE id = ...).
 *
 * LOS PRECIOS SON DE EJEMPLO: cambialos por los reales antes del primer arranque
 * (o vacia las tablas producto/variante y reinicia para que se vuelvan a cargar).
 */
@Component
public class CargaInicialProductos implements CommandLineRunner {

  private final ProductoRepository productoRepository;

  public CargaInicialProductos(ProductoRepository productoRepository) {
    this.productoRepository = productoRepository;
  }

  @Override
  public void run(String... args) {
    if (productoRepository.count() > 0) {
      return; // ya hay productos: no duplicar
    }

    // ---------- SANDWICHES DE MIGA ----------
    Producto simple = nuevo("Sándwich de miga simple",
        "Dos tapas de pan de miga con el relleno que elijas.", Categoria.SANDWICH_MIGA);
    simple.agregarVariante("x12", precio("9000"));
    simple.agregarVariante("x24", precio("17500"));
    simple.agregarVariante("x36", precio("26000"));
    simple.agregarVariante("x48", precio("34000"));
    simple.agregarSabores("Jamón y queso", "Verdura", "Atún", "Jamón crudo");
    productoRepository.save(simple);

    Producto triple = nuevo("Sándwich de miga triple",
        "Tres tapas y doble relleno. El clásico de los cumpleaños.", Categoria.SANDWICH_MIGA);
    triple.agregarVariante("x12", precio("13000"));
    triple.agregarVariante("x24", precio("25500"));
    triple.agregarVariante("x36", precio("38000"));
    triple.agregarVariante("x48", precio("50000"));
    triple.agregarSabores("Jamón y queso", "Verdura", "Atún", "Jamón crudo");
    productoRepository.save(triple);

    // ---------- TORTAS ----------
    Producto tortaChocolate = nuevo("Torta de chocolate",
        "Bizcochuelo de chocolate con dulce de leche y merengue.", Categoria.TORTA);
    tortaChocolate.agregarVariante("Chica (8 porciones)", precio("18000"));
    tortaChocolate.agregarVariante("Mediana (12 porciones)", precio("26000"));
    tortaChocolate.agregarVariante("Grande (20 porciones)", precio("40000"));
    productoRepository.save(tortaChocolate);

    Producto tortaFrutilla = nuevo("Torta de frutilla",
        "Bizcochuelo de vainilla, crema y frutillas frescas.", Categoria.TORTA);
    tortaFrutilla.agregarVariante("Chica (8 porciones)", precio("20000"));
    tortaFrutilla.agregarVariante("Mediana (12 porciones)", precio("29000"));
    tortaFrutilla.agregarVariante("Grande (20 porciones)", precio("44000"));
    productoRepository.save(tortaFrutilla);

    // ---------- ALFAJORES ----------
    Producto alfajorChocolate = nuevo("Alfajor de chocolate",
        "Relleno de dulce de leche y bañado en chocolate.", Categoria.ALFAJOR);
    alfajorChocolate.agregarVariante("x6", precio("6000"));
    alfajorChocolate.agregarVariante("x12", precio("11500"));
    alfajorChocolate.agregarVariante("x24", precio("22000"));
    alfajorChocolate.agregarVariante("x48", precio("42000"));
    productoRepository.save(alfajorChocolate);

    Producto alfajorMaicena = nuevo("Alfajor de maicena",
        "Tapitas de maicena, dulce de leche y coco rallado.", Categoria.ALFAJOR);
    alfajorMaicena.agregarVariante("x6", precio("4500"));
    alfajorMaicena.agregarVariante("x12", precio("8500"));
    alfajorMaicena.agregarVariante("x24", precio("16000"));
    alfajorMaicena.agregarVariante("x48", precio("30000"));
    productoRepository.save(alfajorMaicena);

    // ---------- PAN ----------
    Producto panFrances = nuevo("Pan francés",
        "Del día, crocante por fuera y suave por dentro.", Categoria.PAN);
    panFrances.agregarVariante("1/4 kg", precio("800"));
    panFrances.agregarVariante("1/2 kg", precio("1500"));
    panFrances.agregarVariante("1 kg", precio("2800"));
    panFrances.agregarVariante("2 kg", precio("5400"));
    productoRepository.save(panFrances);

    Producto panCasero = nuevo("Pan casero",
        "Hecho con masa madre. Se vende por unidad.", Categoria.PAN);
    panCasero.agregarVariante("Unidad", precio("2500"));
    productoRepository.save(panCasero);

    Producto bizcochos = nuevo("Bizcochos de grasa",
        "Los infaltables del mate.", Categoria.PAN);
    bizcochos.agregarVariante("1/4 kg", precio("2500"));
    bizcochos.agregarVariante("1/2 kg", precio("4800"));
    bizcochos.agregarVariante("1 kg", precio("9200"));
    bizcochos.agregarVariante("2 kg", precio("18000"));
    productoRepository.save(bizcochos);
  }

  // ---------- ayudas para no repetir ----------

  private Producto nuevo(String nombre, String descripcion, Categoria categoria) {
    Producto producto = new Producto();
    producto.setNombre(nombre);
    producto.setDescripcion(descripcion);
    producto.setCategoria(categoria);
    return producto;   // activo ya viene en true por defecto
  }

  // siempre desde String: new BigDecimal(0.1) con double arrastra errores de redondeo
  private BigDecimal precio(String valor) {
    return new BigDecimal(valor);
  }
}
