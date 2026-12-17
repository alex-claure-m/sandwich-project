package com.example.sandwich.controllers.armarpedidos;

import com.example.sandwich.domain.productos.Categoria;
import com.example.sandwich.domain.productos.Producto;
import com.example.sandwich.repository.ProductoRepository;
import com.example.sandwich.services.translate.TraductorService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/*
 * Prueba la pagina /armar-pedidos/sandwich-miga completa: controller + base + Thymeleaf.
 * MockMvc simula el navegador sin levantar un servidor real.
 *
 * Levanta toda la app (@SpringBootTest) pero contra H2 en memoria (properties de abajo),
 * asi que tu MySQL no se toca. El TraductorService se reemplaza por un "mock" para no
 * llamar a la API de traduccion; el clima si se consulta de verdad (si falla, el
 * controller lo atrapa y la pagina igual tiene que mostrar los productos).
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
@AutoConfigureMockMvc
class ArmarPedidosControllerTest {

  private static final String URL = "/armar-pedidos/sandwich-miga";

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ProductoRepository productoRepository;

  @MockBean
  private TraductorService traductorService;

  @BeforeEach
  void cargarProductos() {
    // borra lo que haya (por ejemplo, lo que cargue una carga inicial) y deja datos conocidos
    productoRepository.deleteAll();

    Producto triple = producto("Sándwich de miga triple", Categoria.SANDWICH_MIGA, true);
    triple.agregarVariante("x12", new BigDecimal("1500.00"));
    triple.agregarVariante("x24", new BigDecimal("2900.00"));
    triple.agregarSabores("Jamón y queso", "Atún");

    Producto inactivo = producto("Sándwich dado de baja", Categoria.SANDWICH_MIGA, false);
    inactivo.agregarVariante("x12", new BigDecimal("999.00"));

    Producto torta = producto("Torta de prueba", Categoria.TORTA, true);
    torta.agregarVariante("Chica", new BigDecimal("8000.00"));

    productoRepository.save(triple);
    productoRepository.save(inactivo);
    productoRepository.save(torta);
  }

  @AfterEach
  void limpiar() {
    productoRepository.deleteAll();
  }

  @Test
  void sinIniciarSesionRedirigeAlLogin() throws Exception {
    mockMvc.perform(get(URL))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrlPattern("**/login"));
  }

  @Test
  void elControllerMandaSoloLosSandwichesActivos() throws Exception {
    mockMvc.perform(get(URL).session(sesionIniciada()))
        .andExpect(status().isOk())
        .andExpect(view().name("sandwichMiga"))
        .andExpect(model().attribute("productos", hasSize(1)));
  }

  @Test
  void laPaginaMuestraLasVariantesConSuPrecio() throws Exception {
    mockMvc.perform(get(URL).session(sesionIniciada()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Sándwich de miga triple")))
        // el select de presentacion: "x12 — $ 1.500" (precio formateado con punto de miles)
        .andExpect(content().string(containsString("x12 — $ 1.500")))
        .andExpect(content().string(containsString("x24 — $ 2.900")))
        // lo que se envia es el id de la variante, nunca el precio
        .andExpect(content().string(containsString("name=\"varianteId\"")))
        // los sabores salen de la base
        .andExpect(content().string(containsString("name=\"sabor\"")))
        .andExpect(content().string(containsString("<option value=\"Atún\">Atún</option>")))
        // ni el inactivo ni la torta tienen que aparecer
        .andExpect(content().string(not(containsString("Sándwich dado de baja"))))
        .andExpect(content().string(not(containsString("Torta de prueba"))));
  }

  // ---------- ayudas ----------

  private Producto producto(String nombre, Categoria categoria, boolean activo) {
    Producto p = new Producto();
    p.setNombre(nombre);
    p.setDescripcion("descripcion de " + nombre);
    p.setCategoria(categoria);
    p.setActivo(activo);
    return p;
  }

  /*
   * Simula a alguien logueado: Spring Security guarda el usuario en la sesion
   * con esta clave, asi que armamos una sesion que ya lo tiene adentro.
   * (Se hace a mano porque spring-security-test esta comentado en el pom.)
   */
  private MockHttpSession sesionIniciada() {
    UserDetails usuario = User.withUsername("cliente").password("x").roles("USER").build();
    SecurityContext contexto = SecurityContextHolder.createEmptyContext();
    contexto.setAuthentication(
        new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities()));

    MockHttpSession sesion = new MockHttpSession();
    sesion.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, contexto);
    return sesion;
  }
}
