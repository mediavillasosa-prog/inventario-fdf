// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
// Archivo: panel.js -> muestra en el inicio el resumen que devuelve ResumenServlet

// Pide el resumen y llena la tabla; si falla, muestra el motivo en el mismo lugar
async function cargarResumen() {
    const total = document.getElementById("resumen-total");
    try {
        const resumen = await listar("resumen");
        const filas = resumen.categorias.map((categoria) => {
            const fila = document.createElement("tr");
            for (const valor of [categoria.categoria, categoria.bienes, categoria.unidades]) {
                const celda = document.createElement("td");
                celda.textContent = valor; // textContent evita inyección de HTML
                fila.appendChild(celda);
            }
            return fila;
        });
        document.getElementById("resumen-filas").replaceChildren(...filas);
        document.getElementById("resumen-tabla").hidden = false;
        document.getElementById("resumen-fecha").textContent = "Fecha del servidor: " + resumen.generado;
        total.textContent = resumen.totalBienes + " bienes registrados, " + resumen.totalUnidades + " unidades en total.";
    } catch (error) {
        total.textContent = "No se pudo cargar el resumen. " + error.message;
    }
}

cargarResumen();
