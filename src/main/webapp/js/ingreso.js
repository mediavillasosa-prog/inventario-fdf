const formulario = document.getElementById("formulario-ingreso");
const botonGuardar = document.getElementById("boton-guardar");
const botonSeguir = document.getElementById("boton-seguir");
const selectCategoria = document.getElementById("categoria");
const campoCodigo = document.getElementById("codigo");
const campoNombre = document.getElementById("nombre");
const campoDonante = document.getElementById("donante");

async function cargarCategorias() {
    try {
        const categorias = await listar("categorias");
        for (const categoria of categorias) {
            selectCategoria.appendChild(new Option(categoria.nombre, categoria.id));
        }
        if (performance.getEntriesByType("navigation")[0]?.type === "back_forward") {
            selectCategoria.value = sessionStorage.getItem("categoria") ?? "";
        }
    } catch (error) {
        botonGuardar.disabled = botonSeguir.disabled = true;
        mostrarToast(error.message, "danger");
    }
}

function limitarFecha() {
    const hoy = new Date();
    const mes = String(hoy.getMonth() + 1).padStart(2, "0");
    const dia = String(hoy.getDate()).padStart(2, "0");
    document.getElementById("fecha").max = hoy.getFullYear() + "-" + mes + "-" + dia;
}

function validarTexto(campo, minimo, mensaje) {
    campo.setCustomValidity(campo.value.trim().length >= minimo ? "" : mensaje);
}

campoCodigo.addEventListener("input", () => {
    campoCodigo.value = campoCodigo.value.toUpperCase();
});
campoNombre.addEventListener("input", () => validarTexto(campoNombre, 3, "El nombre debe tener al menos 3 letras."));
campoDonante.addEventListener("input", () => validarTexto(campoDonante, 3, "El donante debe tener al menos 3 letras."));

formulario.addEventListener("submit", async (evento) => {
    validarTexto(campoNombre, 3, "El nombre debe tener al menos 3 letras.");
    validarTexto(campoDonante, 3, "El donante debe tener al menos 3 letras.");
    formulario.classList.add("was-validated");
    if (!formulario.checkValidity()) {
        evento.preventDefault();
        formulario.reportValidity();
        return;
    }
    if (evento.submitter !== botonSeguir) {
        sessionStorage.setItem("categoria", selectCategoria.value);
        return;
    }
    evento.preventDefault();

    const codigo = campoCodigo.value.trim();
    const nuevoBien = {
        codigo: codigo,
        nombre: campoNombre.value.trim(),
        categoriaId: Number(selectCategoria.value),
        cantidad: Number(document.getElementById("cantidad").value),
        unidad: document.getElementById("unidad").value,
        fecha: document.getElementById("fecha").value,
        estado: formulario.elements["estado"].value,
        donante: campoDonante.value.trim(),
        correo: document.getElementById("correo").value.trim(),
        telefono: document.getElementById("telefono").value,
        observaciones: document.getElementById("observaciones").value.trim()
    };

    botonGuardar.disabled = botonSeguir.disabled = true;
    try {
        if (await existeCodigo(codigo)) {
            mostrarToast("El código " + codigo + " ya existe en el inventario.", "danger");
        } else {
            await crear(nuevoBien);
            formulario.reset();
            formulario.classList.remove("was-validated");
            mostrarToast("Registro guardado correctamente", "success");
        }
    } catch (error) {
        mostrarToast("No se pudo guardar el registro. " + error.message, "danger");
    } finally {
        botonGuardar.disabled = botonSeguir.disabled = false;
    }
});

formulario.addEventListener("reset", () => formulario.classList.remove("was-validated"));

limitarFecha();
cargarCategorias();
