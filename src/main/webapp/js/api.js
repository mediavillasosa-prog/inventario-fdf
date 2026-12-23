const URL_API = "/inventario/api";

const TIEMPO_MAXIMO_MS = 5000;

async function leerMensajeError(respuesta) {
    try {
        const cuerpo = await respuesta.json();
        return [cuerpo.mensaje, ...Object.values(cuerpo.errores ?? {})].join(" ");
    } catch {
        return "El servidor respondió con el error HTTP " + respuesta.status + ".";
    }
}

async function pedir(ruta, opciones = {}) {
    const controlador = new AbortController();
    const reloj = setTimeout(() => controlador.abort(), TIEMPO_MAXIMO_MS);

    try {
        const respuesta = await fetch(URL_API + ruta, { ...opciones, signal: controlador.signal });

        if (!respuesta.ok) {
            throw new Error(await leerMensajeError(respuesta));
        }
        if (respuesta.status === 204) {
            return null;
        }
        return await respuesta.json();
    } catch (error) {
        console.error("Falló la petición a " + ruta + ":", error);

        if (error.name === "AbortError") {
            throw new Error("El servidor tardó demasiado en responder.");
        }
        if (error instanceof TypeError) {
            throw new Error("No se pudo conectar con el servidor. Verifique que Tomcat esté encendido.");
        }
        if (error instanceof SyntaxError) {
            throw new Error("El servidor devolvió una respuesta que no es JSON válido.");
        }
        throw error;
    } finally {
        clearTimeout(reloj);
    }
}

const CABECERAS_JSON = { "Content-Type": "application/json" };

async function listar(recurso, filtros = {}) {
    const parametros = new URLSearchParams();
    for (const [clave, valor] of Object.entries(filtros)) {
        if (valor !== "" && valor !== null && valor !== undefined) {
            parametros.append(clave, valor);
        }
    }
    const texto = parametros.toString();
    return await pedir("/" + recurso + (texto ? "?" + texto : ""));
}

async function obtener(id) {
    return await pedir("/bienes/" + encodeURIComponent(id));
}

async function crear(datos) {
    return await pedir("/bienes", {
        method: "POST",
        headers: CABECERAS_JSON,
        body: JSON.stringify(datos)
    });
}

async function actualizar(id, datos) {
    return await pedir("/bienes/" + encodeURIComponent(id), {
        method: "PUT",
        headers: CABECERAS_JSON,
        body: JSON.stringify(datos)
    });
}

async function eliminar(id) {
    return await pedir("/bienes/" + encodeURIComponent(id), { method: "DELETE" });
}

async function existeCodigo(codigo) {
    const coincidencias = await listar("bienes", { codigo: codigo });
    return coincidencias.length > 0;
}
