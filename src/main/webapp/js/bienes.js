// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 06/12/2026
// Archivo: bienes.js -> catálogo asincrónico con 4 estados, Promise.all, filtro y búsqueda con debounce

let categorias = [];     // categorías traídas de la API
let numeroPeticion = 0;  // identifica la última petición para ignorar respuestas viejas

// Elementos de la página
const buscador = document.getElementById("buscador");
const filtroCategoria = document.getElementById("filtro-categoria");
const cuerpoTabla = document.getElementById("cuerpo-tabla");
const mensajeError = document.getElementById("mensaje-error");

// Muestra solo uno de los 4 estados: cargando, exito, vacio o error
function mostrarEstado(estado) {
    for (const nombre of ["cargando", "exito", "vacio", "error"]) {
        document.getElementById("estado-" + nombre).hidden = nombre !== estado;
    }
}

// Devuelve el nombre de una categoría a partir de su id
function nombreCategoria(id) {
    const categoria = categorias.find((c) => c.id === id);
    return categoria ? categoria.nombre : "Sin categoría";
}

// Llena el select del filtro con las categorías de la API (conserva la selección actual)
function llenarFiltro() {
    const seleccionada = filtroCategoria.value;
    filtroCategoria.replaceChildren(new Option("Todas las categorías", ""));
    for (const categoria of categorias) {
        filtroCategoria.appendChild(new Option(categoria.nombre, categoria.id));
    }
    filtroCategoria.value = seleccionada;
}

// Crea una celda de texto (textContent evita inyección de HTML)
function crearCelda(texto) {
    const celda = document.createElement("td");
    celda.textContent = texto;
    return celda;
}

// Dibuja las filas de la tabla y calcula los totales del pie
function pintarTabla(bienes) {
    const fragmento = document.createDocumentFragment();
    let totalUnidades = 0;

    for (const bien of bienes) {
        const fila = document.createElement("tr");
        fila.append(
            crearCelda(bien.codigo),
            crearCelda(bien.nombre),
            crearCelda(nombreCategoria(bien.categoriaId)),
            crearCelda(bien.cantidad),
            crearCelda(bien.unidad)
        );

        // Celda de estado con insignia de color
        const celdaEstado = document.createElement("td");
        const insignia = document.createElement("span");
        insignia.className = "badge rounded-pill " + (bien.estado === "Nuevo" ? "text-bg-success" : "text-bg-warning");
        insignia.textContent = bien.estado;
        celdaEstado.appendChild(insignia);
        fila.appendChild(celdaEstado);

        // Celda de acción: botón eliminar
        const celdaAccion = document.createElement("td");
        const boton = document.createElement("button");
        boton.type = "button";
        boton.className = "btn btn-sm btn-outline-danger";
        boton.textContent = "Eliminar";
        boton.setAttribute("aria-label", "Eliminar " + bien.nombre);
        boton.addEventListener("click", () => eliminarBien(bien));
        celdaAccion.appendChild(boton);
        fila.appendChild(celdaAccion);

        fragmento.appendChild(fila);
        totalUnidades += Number(bien.cantidad);
    }

    cuerpoTabla.replaceChildren(fragmento);
    document.getElementById("total-unidades").textContent = totalUnidades;
    document.getElementById("total-productos").textContent =
        bienes.length + (bienes.length === 1 ? " bien registrado" : " bienes registrados");
}

// Decide si mostrar la tabla (éxito) o el mensaje de vacío
function mostrarResultado(bienes) {
    if (bienes.length === 0) {
        mostrarEstado("vacio");
    } else {
        pintarTabla(bienes);
        mostrarEstado("exito");
    }
}

// Filtros actuales para enviarlos a la API (q = búsqueda de texto de json-server)
function filtrosActuales() {
    return { q: buscador.value.trim(), categoriaId: filtroCategoria.value };
}

// Carga inicial: bienes y categorías EN PARALELO con Promise.all
async function iniciar() {
    mostrarEstado("cargando");
    const miPeticion = ++numeroPeticion;
    try {
        const [bienes, listaCategorias] = await Promise.all([
            listar("bienes", filtrosActuales()),
            listar("categorias")
        ]);
        if (miPeticion !== numeroPeticion) return; // llegó una respuesta vieja
        categorias = listaCategorias;
        llenarFiltro();
        mostrarResultado(bienes);
    } catch (error) {
        if (miPeticion === numeroPeticion) {
            mensajeError.textContent = error.message;
            mostrarEstado("error");
        }
    }
}

// Recarga solo los bienes (al buscar, filtrar o eliminar)
async function cargarBienes() {
    mostrarEstado("cargando");
    const miPeticion = ++numeroPeticion;
    try {
        const bienes = await listar("bienes", filtrosActuales());
        if (miPeticion === numeroPeticion) {
            mostrarResultado(bienes);
        }
    } catch (error) {
        if (miPeticion === numeroPeticion) {
            mensajeError.textContent = error.message;
            mostrarEstado("error");
        }
    }
}

// Elimina un bien (DELETE) y vuelve a cargar la lista
async function eliminarBien(bien) {
    if (!confirm("¿Desea eliminar \"" + bien.nombre + "\"?")) {
        return;
    }
    try {
        await eliminar(bien.id);
        mostrarToast("Bien eliminado correctamente", "success");
        await cargarBienes();
    } catch (error) {
        mostrarToast(error.message, "danger");
    }
}

// Búsqueda con debounce: espera 400 ms desde la última tecla antes de pedir datos
buscador.addEventListener("input", debounce(cargarBienes, 400));

// Al cambiar la categoría se vuelve a pedir la lista
filtroCategoria.addEventListener("change", cargarBienes);

// Botón para reintentar cuando falla la carga
document.getElementById("boton-reintentar").addEventListener("click", iniciar);

// Al abrir la página se carga todo
iniciar();
