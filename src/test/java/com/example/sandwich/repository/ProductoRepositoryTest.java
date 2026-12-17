package com.example.sandwich.repository;

import com.example.sandwich.domain.productos.Categoria;
import com.example.sandwich.domain.productos.Producto;
import com.example.sandwich.domain.productos.Variante;
import com.example.sandwich.services.translate.TraductorService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/*
 * Prueba la parte de base de datos de los productos:
 *  - que Producto + Variante se guarden bien (cascade, producto_id, precio)
 *  - que findByCategoriaAndActivoTrue filtre como esperamos
 *
 * Levanta la app contra una base H2 en memoria (las properties pisan MySQL),
 * asi que tu base real no se toca.
 * @Transactional: cada test corre en una transaccion que se deshace al final,
 * entonces los tests no se ensucian entre si.
 *
 * Por que @SpringBootTest y no @DataJpaTest (que seria lo "normal" para un repositorio):
 * SandwichApplication tiene un @PostConstruct que usa ServicioClimaOpenSource,
 * y @DataJpaTest no carga servicios, asi que no arranca.
 * Las properties y el @MockBean son IGUALES a los de ArmarPedidosControllerTest:
 * asi Spring reutiliza el mismo arranque para los dos tests.
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:tienda-test;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.database=h2",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class ProductoRepositoryTest {

  @Autowired
  private ProductoRepository productoRepository;

  // sirve para forzar el INSERT (flush) y vaciar la cache (clear),
  // asi lo que leemos despues viene de la base y no de memoria
  @Autowired
  private EntityManager em;

  @MockBean
  private TraductorService traductorService;

  @BeforeEach
  void empezarConLaTablaVacia() {
    // por si una carga inicial (CommandLineRunner) ya metio productos al arrancar
    productoRepository.deleteAll();
  }

  private Producto crearProducto(String nombre, Categoria categoria, boolean activo) {
    Producto producto = new Producto();
    producto.setNombre(nombre);
    producto.setDescripcion("descripcion de " + nombre);
    producto.setCategoria(categoria);
    producto.setActivo(activo);
    return producto;
  }

  private void guardarYLimpiarCache(Producto... productos) {
    for (Producto p : productos) {
      productoRepository.save(p);
    }
    em.flush();
    em.clear();
  }

  @Test
  void alGuardarUnProductoSeGuardanTambienSusVariantes() {
    Producto triple = crearProducto("Sándwich de miga triple", Categoria.SANDWICH_MIGA, true);
    triple.agregarVariante("x12", new BigDecimal("1500.00"));
    triple.agregarVariante("x24", new BigDecimal("2900.00"));

    guardarYLimpiarCache(triple);   // un solo save: el cascade ALL guarda las variantes

    Producto leido = productoRepository.findById(triple.getId()).orElseThrow();
    assertThat(leido.getVariantes())
        .extracting(Variante::getNombre)
        .containsExactlyInAnyOrder("x12", "x24");
    // cada variante tiene id propio y quedo apuntando a su producto (columna producto_id)
    assertThat(leido.getVariantes()).allSatisfy(v -> {
      assertThat(v.getId()).isNotNull();
      assertThat(v.getProducto().getId()).isEqualTo(triple.getId());
    });
  }

  @Test
  void elPrecioSeGuardaSinPerderDecimales() {
    Producto torta = crearProducto("Torta de prueba", Categoria.TORTA, true);
    torta.agregarVariante("Chica", new BigDecimal("12345.67"));
    guardarYLimpiarCache(torta);

    Variante leida = productoRepository.findById(torta.getId()).orElseThrow().getVariantes().get(0);
    // con BigDecimal se compara con isEqualByComparingTo: 12345.67 y 12345.670 son el mismo precio
    assertThat(leida.getPrecio()).isEqualByComparingTo("12345.67");
  }

  @Test
  void findByCategoriaDevuelveSoloLosDeEsaCategoria() {
    guardarYLimpiarCache(
        crearProducto("Sándwich simple", Categoria.SANDWICH_MIGA, true),
        crearProducto("Sándwich triple", Categoria.SANDWICH_MIGA, true),
        crearProducto("Torta de chocolate", Categoria.TORTA, true),
        crearProducto("Pan francés", Categoria.PAN, true));

    List<Producto> migas = productoRepository.findByCategoriaAndActivoTrue(Categoria.SANDWICH_MIGA);

    assertThat(migas)
        .extracting(Producto::getNombre)
        .containsExactlyInAnyOrder("Sándwich simple", "Sándwich triple");
  }

  @Test
  void findByCategoriaNoDevuelveLosProductosDadosDeBaja() {
    guardarYLimpiarCache(
        crearProducto("Alfajor de maicena", Categoria.ALFAJOR, true),
        crearProducto("Alfajor discontinuado", Categoria.ALFAJOR, false));

    List<Producto> alfajores = productoRepository.findByCategoriaAndActivoTrue(Categoria.ALFAJOR);

    assertThat(alfajores)
        .extracting(Producto::getNombre)
        .containsExactly("Alfajor de maicena");
  }

  @Test
  void categoriaSinProductosDevuelveListaVacia() {
    assertThat(productoRepository.findByCategoriaAndActivoTrue(Categoria.PAN)).isEmpty();
  }

  @Test
  void sacarUnaVarianteDeLaListaLaBorraDeLaBase() {
    Producto pan = crearProducto("Pan casero", Categoria.PAN, true);
    pan.agregarVariante("1/2 kg", new BigDecimal("1000.00"));
    pan.agregarVariante("1 kg", new BigDecimal("1900.00"));
    guardarYLimpiarCache(pan);

    // orphanRemoval = true: si la variante sale de la lista, se borra la fila
    Producto leido = productoRepository.findById(pan.getId()).orElseThrow();
    leido.getVariantes().removeIf(v -> v.getNombre().equals("1/2 kg"));
    guardarYLimpiarCache(leido);

    assertThat(productoRepository.findById(pan.getId()).orElseThrow().getVariantes())
        .extracting(Variante::getNombre)
        .containsExactly("1 kg");
  }

  @Test
  void losSaboresSeGuardanEnSuPropiaTabla() {
    Producto simple = crearProducto("Sándwich simple", Categoria.SANDWICH_MIGA, true);
    simple.agregarSabores("Jamón y queso", "Verdura");
    Producto torta = crearProducto("Torta sin sabores", Categoria.TORTA, true);
    guardarYLimpiarCache(simple, torta);

    assertThat(productoRepository.findById(simple.getId()).orElseThrow().getSabores())
        .containsExactlyInAnyOrder("Jamón y queso", "Verdura");
    // un producto sin sabores devuelve lista vacia (la pagina no muestra el select)
    assertThat(productoRepository.findById(torta.getId()).orElseThrow().getSabores()).isEmpty();
  }
}
