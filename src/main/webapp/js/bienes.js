let categorias = [];
let numeroPeticion = 0;

const buscador = document.getElementById("buscador");
const filtroCategoria = document.getElementById("filtro-categoria");
const cuerpoTabla = document.getElementById("cuerpo-tabla");
const mensajeError = document.getElementById("mensaje-error");

function mostrarEstado(estado) {
    for (const nombre of ["cargando", "exito", "vacio", "error"]) {
        document.getElementById("estado-" + nombre).hidden = nombre !== estado;
    }
}

function nombreCategoria(id) {
    const categoria = categorias.find((c) => c.id === id);
    return categoria ? categoria.nombre : "Sin categoría";
}

function llenarFiltro() {
    const seleccionada = filtroCategoria.value;
    filtroCategoria.replaceChildren(new Option("Todas las categorías", ""));
    for (const categoria of categorias) {
        filtroCategoria.appendChild(new Option(categoria.nombre, categoria.id));
    }
    filtroCategoria.value = seleccionada;
}

function crearCelda(texto) {
    const celda = document.createElement("td");
    celda.textContent = texto;
    return celda;
}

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

        const celdaEstado = document.createElement("td");
        const insignia = document.createElement("span");
        insignia.className = "badge rounded-pill " + (bien.estado === "Nuevo" ? "text-bg-success" : "text-bg-warning");
        insignia.textContent = bien.estado;
        celdaEstado.appendChild(insignia);
        fila.appendChild(celdaEstado);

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

function mostrarResultado(bienes) {
    if (bienes.length === 0) {
        mostrarEstado("vacio");
    } else {
        pintarTabla(bienes);
        mostrarEstado("exito");
    }
}

function filtrosActuales() {
    return { q: buscador.value.trim(), categoriaId: filtroCategoria.value };
}

async function iniciar() {
    mostrarEstado("cargando");
    const miPeticion = ++numeroPeticion;
    try {
        const [bienes, listaCategorias] = await Promise.all([
            listar("bienes", filtrosActuales()),
            listar("categorias")
        ]);
        if (miPeticion !== numeroPeticion) return;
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

buscador.addEventListener("input", debounce(cargarBienes, 400));

filtroCategoria.addEventListener("change", cargarBienes);

document.getElementById("boton-reintentar").addEventListener("click", iniciar);

iniciar();
