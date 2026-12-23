// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 06/12/2026
// Archivo: api.js -> funciones de acceso a la API (BienApiServlet) con fetch y async/await

// API de los Servlets en Tomcat (en el Momento 1 era json-server en el puerto 3000)
const URL_API = "/inventario/api";

// Tiempo máximo de espera por petición (si el servidor no responde, se cancela)
const TIEMPO_MAXIMO_MS = 5000;

// Obtiene el mensaje del servidor ({mensaje, errores}); si no es JSON, usa el código HTTP
async function leerMensajeError(respuesta) {
    try {
        const cuerpo = await respuesta.json();
        return [cuerpo.mensaje, ...Object.values(cuerpo.errores ?? {})].join(" ");
    } catch {
        return "El servidor respondió con el error HTTP " + respuesta.status + ".";
    }
}

// Función base: hace la petición, controla el tiempo de espera y traduce los errores
async function pedir(ruta, opciones = {}) {
    const controlador = new AbortController();
    const reloj = setTimeout(() => controlador.abort(), TIEMPO_MAXIMO_MS);

    try {
        const respuesta = await fetch(URL_API + ruta, { ...opciones, signal: controlador.signal });

        // fetch solo rechaza la promesa si no hay red; los errores 404/500 se revisan aquí
        if (!respuesta.ok) {
            throw new Error(await leerMensajeError(respuesta));
        }
        if (respuesta.status === 204) {
            return null; // DELETE responde sin cuerpo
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
        throw error; // la página decide qué mensaje mostrar
    } finally {
        clearTimeout(reloj);
    }
}

// Cabeceras para enviar JSON en POST y PUT
const CABECERAS_JSON = { "Content-Type": "application/json" };

// GET: lista un recurso ("bienes" o "categorias"); los filtros vacíos se ignoran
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

// GET: obtiene un solo bien por su id
async function obtener(id) {
    return await pedir("/bienes/" + encodeURIComponent(id));
}

// POST: crea un bien nuevo
async function crear(datos) {
    return await pedir("/bienes", {
        method: "POST",
        headers: CABECERAS_JSON,
        body: JSON.stringify(datos)
    });
}

// PUT: actualiza un bien existente
async function actualizar(id, datos) {
    return await pedir("/bienes/" + encodeURIComponent(id), {
        method: "PUT",
        headers: CABECERAS_JSON,
        body: JSON.stringify(datos)
    });
}

// DELETE: elimina un bien
async function eliminar(id) {
    return await pedir("/bienes/" + encodeURIComponent(id), { method: "DELETE" });
}

// GET: revisa si ya existe un bien con ese código (evita duplicados)
async function existeCodigo(codigo) {
    const coincidencias = await listar("bienes", { codigo: codigo });
    return coincidencias.length > 0;
}
