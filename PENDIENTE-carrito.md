# Pendiente: agregar al carrito (`/carrito/agregar`)

Resumen para retomar. Última actualización: 17/12/2026.

## Lo que ya está hecho

- **Productos en la base:** `Producto` → `Variante` (precio `BigDecimal`) + `sabores` (`@ElementCollection`, tabla `producto_sabor`).
- `ProductoRepository.findByCategoriaAndActivoTrue(categoria)`.
- `config/CargaInicialProductos.java`: carga 9 productos / 31 variantes / 8 sabores si la tabla está vacía (**precios de ejemplo**).
- `sql/carga-productos.sql`: lo mismo en SQL para MySQL Workbench (borra y recarga).
- `ArmarPedisosController.sanguchitosMiga` manda `productos` → `sandwichMiga.html` los muestra con `th:each` (presentación + precio + sabor).
- `verPedidos.html`: sin datos hardcodeados; muestra "carrito vacío" o la lista de `${items}` + `${total}`.
- Tests (H2 en memoria, no tocan MySQL): `ProductoRepositoryTest`, `ArmarPedidosControllerTest` → 10/10 OK.
  Correrlos desde IntelliJ (▶ de cada clase). **No** "Run All Tests": `testeoMail/mailSend` envía un mail real.

## Lo que falta en otras páginas

- `torta.html`, `alfajores.html`, `pan.html`: reemplazar los productos fijos por el mismo bloque `th:each` de `sandwichMiga.html`.
- En `ArmarPedisosController`, en cada método: `model.addAttribute("productos", productoRepository.findByCategoriaAndActivoTrue(Categoria.TORTA / ALFAJOR / PAN));`

## Problemas del modelo actual (por eso hay que tocarlo)

1. `Item` no tiene `cantidad` ni precio.
2. `Carrito.itemsProductos` es `@OneToMany` **sin `mappedBy`**: Hibernate crea una tabla intermedia aparte, distinta de la columna `carrito_id` de `Item`. Son dos relaciones que no se conocen.
3. `Carrito.precioTotalAbonar` es `float` (pierde precisión con plata) y es un dato guardado que se puede desincronizar. Se reemplaza por un `getTotal()` calculado.

## Flujo a implementar

```
[Agregar] → POST /carrito/agregar (varianteId, sabor, cantidad)
  → CarritoController → CarritoService.agregar(username, ...)
      1. busca la Variante por id  (el precio sale de la BASE, nunca del HTML)
      2. busca o crea el carrito del usuario (vía Comprador)
      3. si ya hay un ítem con la misma variante y sabor → suma cantidad; si no → Item nuevo con la "foto" del precio
  → redirect a la página de donde vino (header Referer)
```

---

### Paso 1: `Item`

```java
@ManyToOne
@JoinColumn(name = "carrito_id")
private Carrito unCarritoPorComprador;

@ManyToOne
@JoinColumn(name = "variante_id")
private Variante variante;

private String sabor;            // null si el producto no tiene sabores
private Integer cantidad;

@Column(precision = 10, scale = 2)
private BigDecimal precioUnitario;   // "foto" del precio al agregar: si mañana sube, el pedido no cambia

public BigDecimal getSubtotal() {
  return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
}
```

### Paso 2: `Carrito`

```java
@Getter @Setter @Entity
public class Carrito extends PersistenceId {

  // mappedBy: la FK (carrito_id) la maneja el campo unCarritoPorComprador de Item
  @OneToMany(mappedBy = "unCarritoPorComprador", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Item> itemsProductos = new ArrayList<>();

  @OneToOne(mappedBy = "carritoCompras")
  private Comprador comprador;

  public void agregar(Variante variante, String sabor, int cantidad) {
    for (Item item : itemsProductos) {
      if (item.getVariante().getId().equals(variante.getId())
          && Objects.equals(item.getSabor(), sabor)) {
        item.setCantidad(item.getCantidad() + cantidad);   // ya estaba: sumo
        return;
      }
    }
    Item nuevo = new Item();
    nuevo.setVariante(variante);
    nuevo.setSabor(sabor);
    nuevo.setCantidad(cantidad);
    nuevo.setPrecioUnitario(variante.getPrecio());
    nuevo.setUnCarritoPorComprador(this);
    itemsProductos.add(nuevo);
  }

  public BigDecimal getTotal() {
    return itemsProductos.stream().map(Item::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public int getCantidadProductos() {   // para el numerito del carrito
    return itemsProductos.stream().mapToInt(Item::getCantidad).sum();
  }
}
```

Se borra `precioTotalAbonar`.

### Paso 3: `Comprador` y repositorios nuevos

En `Comprador`, el carrito se guarda en cascada:

```java
@OneToOne(cascade = CascadeType.ALL)
@JoinColumn(name = "carrito_id", referencedColumnName = "id")
private Carrito carritoCompras;
```

Repositorios nuevos:

```java
public interface VarianteRepository extends JpaRepository<Variante, Long> { }

public interface CompradorRepository extends JpaRepository<Comprador, Long> {
  // Comprador.cliente (Usuario) → Usuario.usuario (nombre de usuario): Spring arma el JOIN
  Optional<Comprador> findByClienteUsuario(String username);
}
```

### Paso 4: `services/CarritoService`

```java
@Service
public class CarritoService {
  private final CompradorRepository compradorRepository;
  private final UsuarioRepository usuarioRepository;
  private final VarianteRepository varianteRepository;
  // constructor con los 3

  @Transactional
  public Carrito carritoDe(String username) {
    return compradorRepository.findByClienteUsuario(username)
        .map(Comprador::getCarritoCompras)
        .orElseGet(() -> {                       // primera compra: crear comprador + carrito
          Comprador c = new Comprador();
          c.setCliente(usuarioRepository.findByUsuario(username));
          c.setCarritoCompras(new Carrito());
          return compradorRepository.save(c).getCarritoCompras();
        });
  }

  @Transactional
  public void agregar(String username, Long varianteId, String sabor, int cantidad) {
    if (cantidad < 1 || cantidad > 99) throw new IllegalArgumentException("Cantidad inválida");

    Variante variante = varianteRepository.findById(varianteId)
        .orElseThrow(() -> new IllegalArgumentException("No existe la variante " + varianteId));

    Producto producto = variante.getProducto();
    if (!producto.isActivo()) throw new IllegalArgumentException("Producto no disponible");
    if (producto.getSabores().isEmpty()) sabor = null;          // tortas, pan: sin sabor
    else if (!producto.getSabores().contains(sabor))            // que no inventen un sabor con F12
      throw new IllegalArgumentException("Sabor inválido");

    carritoDe(username).agregar(variante, sabor, cantidad);
    // sin save: dentro de @Transactional Hibernate guarda los cambios al terminar
  }
}
```

### Paso 5: `controllers/CarritoController`

```java
@Controller
@RequestMapping("/carrito")
public class CarritoController {
  private final CarritoService carritoService;
  // constructor

  @PostMapping("/agregar")
  public String agregar(@AuthenticationPrincipal UserDetails usuario,
                        @RequestParam Long varianteId,
                        @RequestParam(required = false) String sabor,
                        @RequestParam(defaultValue = "1") int cantidad,
                        @RequestHeader(value = "Referer", required = false) String deDondeVino) {
    carritoService.agregar(usuario.getUsername(), varianteId, sabor, cantidad);
    return "redirect:" + (deDondeVino != null ? deDondeVino : "/ver-pedidos");
  }
}
```

- Los `@RequestParam` se llaman igual que los `name` del formulario: `varianteId`, `sabor`, `cantidad`.
- Sin sesión, Spring Security manda al login antes de llegar acá (`/carrito/**` cae en `anyRequest().authenticated()`).

### Paso 6: mostrar el carrito y el contador

- En el controller de `/ver-pedidos`:

  ```java
  Carrito carrito = carritoService.carritoDe(usuario.getUsername());
  model.addAttribute("items", carrito.getItemsProductos());
  model.addAttribute("total", carrito.getTotal());
  ```

- `@ControllerAdvice` con `@ModelAttribute("cantidadCarrito")` → `carrito.getCantidadProductos()`, para que el numerito del navbar se vea en todas las páginas. Si no hay sesión, 0.
- `POST /carrito/eliminar/{id}`: el botón ✕ de `verPedidos.html` ya apunta ahí.

### Paso 7: agregar sin recargar

- En `tienda.js`, interceptar el submit del form, hacer `fetch` a `/carrito/agregar`, que devuelva JSON `{ "cantidadCarrito": N }`, y actualizar todos los `.carrito__cantidad` (desktop y celular).

---

## Al terminar

- Probar con la app: agregar, ver `/ver-pedidos`, que no se dupliquen ítems iguales, y que el total sea correcto.
- Pedir revisión + tests de `CarritoService` / `CarritoController` (mismo estilo que los de productos).
- En MySQL quedan restos viejos que `ddl-auto=update` no borra: la tabla intermedia `carrito_items_productos` y la columna `precio_total_abonar`. Se pueden borrar a mano.
