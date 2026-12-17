// Comportamiento de las paginas de "Armar pedido" (sandwich, torta, alfajores, pan)
document.addEventListener("DOMContentLoaded", () => {

  // ---------- botones - y + de cantidad ----------
  document.querySelectorAll(".contador").forEach((contador) => {
    const input = contador.querySelector("input");
    const min = Number(input.min) || 1;
    const max = Number(input.max) || 99;

    contador.querySelectorAll("button[data-paso]").forEach((boton) => {
      boton.addEventListener("click", () => {
        const valor = (Number(input.value) || min) + Number(boton.dataset.paso);
        input.value = Math.min(max, Math.max(min, valor));
      });
    });
  });

  // ---------- boton "Agregar" (todavia sin back) ----------
  // Por ahora solo muestra un aviso. Cuando exista el endpoint del carrito,
  // aca va el fetch() que le manda al back el producto, la opcion y la cantidad.
  const aviso = document.createElement("div");
  aviso.className = "aviso";
  aviso.setAttribute("role", "status");
  document.body.appendChild(aviso);
  let temporizador;

  document.querySelectorAll("[data-agregar]").forEach((boton) => {
    boton.addEventListener("click", () => {
      const producto = boton.closest(".producto");
      const nombre = producto.querySelector("h3").textContent.trim();
      const cantidad = producto.querySelector(".contador input")?.value || 1;

      aviso.textContent = `Agregaste ${cantidad} × ${nombre}`;
      aviso.classList.add("visible");
      clearTimeout(temporizador);
      temporizador = setTimeout(() => aviso.classList.remove("visible"), 2200);
    });
  });
});
