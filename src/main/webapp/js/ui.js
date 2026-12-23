function mostrarToast(mensaje, tipo = "success") {
    const toast = document.getElementById("toast");
    document.getElementById("toast-mensaje").textContent = mensaje;
    toast.className = "toast align-items-center border-0 text-bg-" + tipo;
    bootstrap.Toast.getOrCreateInstance(toast, { delay: 4000 }).show();
}

function debounce(funcion, espera) {
    let temporizador = null;
    return function (...argumentos) {
        clearTimeout(temporizador);
        temporizador = setTimeout(() => funcion.apply(this, argumentos), espera);
    };
}
