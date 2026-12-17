// Menu hamburguesa de la barra de navegacion (se usa en todas las paginas)
document.addEventListener("DOMContentLoaded", () => {
  const boton = document.querySelector(".hamburguesa");
  const menu = document.getElementById("menu-principal");
  if (!boton || !menu) return;

  const cerrar = () => {
    menu.classList.remove("abierto");
    boton.setAttribute("aria-expanded", "false");
  };

  boton.addEventListener("click", () => {
    const abierto = menu.classList.toggle("abierto");
    boton.setAttribute("aria-expanded", String(abierto));
  });

  // si se toca afuera del menu, se cierra
  document.addEventListener("click", (e) => {
    if (!menu.contains(e.target) && !boton.contains(e.target)) cerrar();
  });

  // si se agranda la ventana a tamaño compu, se resetea
  window.addEventListener("resize", () => {
    if (window.innerWidth >= 960) cerrar();
  });
});
