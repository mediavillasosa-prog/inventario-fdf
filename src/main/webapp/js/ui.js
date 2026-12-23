// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 06/12/2026
// Archivo: ui.js -> utilidades compartidas: toast de Bootstrap y debounce

// Muestra el toast de Bootstrap (tipo: "success" o "danger"). Usa textContent: no inyecta HTML
function mostrarToast(mensaje, tipo = "success") {
    const toast = document.getElementById("toast");
    document.getElementById("toast-mensaje").textContent = mensaje;
    toast.className = "toast align-items-center border-0 text-bg-" + tipo;
    bootstrap.Toast.getOrCreateInstance(toast, { delay: 4000 }).show();
}

// Debounce: ejecuta la función solo cuando pasan "espera" ms sin nuevas llamadas
function debounce(funcion, espera) {
    let temporizador = null;
    return function (...argumentos) {
        clearTimeout(temporizador);
        temporizador = setTimeout(() => funcion.apply(this, argumentos), espera);
    };
}
