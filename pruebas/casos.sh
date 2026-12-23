#!/usr/bin/env bash
# Autor: Jesus Yair Mediavilla Sosa
# Fecha: 22/12/2026
# Casos de prueba con curl. Requiere Tomcat recién iniciado (los datos están en memoria)
# y la opción -Dinventario.pruebas=true para el caso del error 500.
# Uso: bash pruebas/casos.sh      Guarda cada respuesta en pruebas/evidencias/
cd "$(dirname "$0")" || exit 1
URL=http://localhost:8080/inventario
mkdir -p evidencias
printf 'N\tTipo\tCaso\tEsperado\tObtenido\tResultado\n' > evidencias/resultados.tsv
n=0; fallos=0
HOY=$(TZ=ECT5 date +%F); MANANA=$(TZ=ECT5 date -d tomorrow +%F)

# caso TIPO DESCRIPCION ESTADO TEXTO_ESPERADO TEXTO_PROHIBIDO argumentos_de_curl...
caso() {
    local tipo=$1 nombre=$2 estado=$3 si=$4 no=$5; shift 5
    n=$((n + 1)); local id; id=$(printf '%02d' $n); local archivo=evidencias/caso_$id.txt
    curl -s -i --max-time 10 "$@" > "$archivo"
    local real; real=$(head -1 "$archivo" | cut -d' ' -f2)
    local ok=CUMPLE
    [ "$real" = "$estado" ] || ok=FALLA
    [ -z "$si" ] || grep -qF -- "$si" "$archivo" || ok=FALLA
    [ -z "$no" ] || ! grep -qF -- "$no" "$archivo" || ok=FALLA
    [ $ok = CUMPLE ] || fallos=$((fallos + 1))
    printf '%s\t%s\t%s\t%s\t%s\t%s\n' "$id" "$tipo" "$nombre" "$estado" "$real" "$ok" | tee -a evidencias/resultados.tsv
}
# Crea el JSON de un bien: codigo nombre cantidad fecha (en archivo, para conservar UTF-8)
bien() {
    printf '{"codigo":"%s","nombre":"%s","categoriaId":1,"cantidad":%s,"unidad":"Cajas","estado":"Nuevo","fecha":"%s","donante":"María Muñoz","correo":"maria@ejemplo.com","telefono":"0991234567"}' "$@" > cuerpo.tmp
}
JSON=(-H 'Content-Type: application/json' --data-binary @cuerpo.tmp)
FORM='categoriaId=1&unidad=Cajas&estado=Nuevo&fecha=2026-12-01&donante=Mar%C3%ADa+Mu%C3%B1oz&correo=maria%40ejemplo.com&telefono=0991234567'
L60=$(printf 'a%.0s' $(seq 60))

caso Normal "Saludo con tildes y eñe" 200 "José Ñañez" "" "$URL/bienvenida?nombre=Jos%C3%A9+%C3%91a%C3%B1ez"
caso Límite "Saludo con nombre de 60 caracteres" 200 "$L60" "" "$URL/bienvenida?nombre=$L60"
caso Error "Saludo con nombre de 61 caracteres" 400 "" "Apache Tomcat" "$URL/bienvenida?nombre=${L60}a"
caso Error "Saludo con etiqueta script: se escapa" 200 "&lt;script&gt;" "<script>" "$URL/bienvenida?nombre=%3Cscript%3Ealert(1)%3C/script%3E"
caso Normal "Resumen de existencias en JSON" 200 '"totalBienes":16' "" "$URL/api/resumen"
caso Normal "Formulario válido: redirige (PRG)" 303 "Location: /inventario/bienes" "" -d "codigo=ALI-017&nombre=Pi%C3%B1as+en+alm%C3%ADbar&cantidad=15&$FORM" "$URL/bienes"
caso Normal "El bien registrado conserva la eñe" 200 "Piñas en almíbar" "" "$URL/api/bienes/17"
caso Error "Formulario sin datos" 400 "No se guardó" "" -d "codigo=" "$URL/bienes"
caso Error "Formulario con código repetido" 409 "ya existe" "" -d "codigo=ALI-017&nombre=Otro+bien&cantidad=15&$FORM" "$URL/bienes"
bien ALI-018 "Avena" 1 2026-12-01
caso Límite "API: cantidad mínima 1" 201 "Location: /inventario/api/bienes/18" "" "${JSON[@]}" "$URL/api/bienes"
bien ALI-019 "Lentejas" 1000 "$HOY"
caso Límite "API: cantidad máxima 1000 y fecha de hoy" 201 '"cantidad":1000' "" "${JSON[@]}" "$URL/api/bienes"
bien ALI-020 "Maíz" 1001 2026-12-01
caso Error "API: cantidad 1001" 400 '"cantidad":' "" "${JSON[@]}" "$URL/api/bienes"
bien ALI-020 "Maíz" 0 2026-12-01
caso Error "API: cantidad 0" 400 '"cantidad":' "" "${JSON[@]}" "$URL/api/bienes"
bien ALI-020 "Maíz" 10 "$MANANA"
caso Error "API: fecha de mañana" 400 "futura" "" "${JSON[@]}" "$URL/api/bienes"
bien ALI-001 "Arroz repetido" 10 2026-12-01
caso Error "API: código repetido" 409 "ya existe" "" "${JSON[@]}" "$URL/api/bienes"
printf '{"codigo":' > cuerpo.tmp
caso Error "API: JSON mal formado" 400 "JSON válido" "Exception" "${JSON[@]}" "$URL/api/bienes"
caso Error "API: contenido que no es JSON" 415 "application/json" "" -H 'Content-Type: text/plain' -d hola "$URL/api/bienes"
bien ALI-018 "Avena en hojuelas" 25 2026-12-01
caso Normal "API: actualizar un bien" 200 "Avena en hojuelas" "" -X PUT "${JSON[@]}" "$URL/api/bienes/18"
caso Normal "API: eliminar un bien" 204 "" "" -X DELETE "$URL/api/bienes/18"
caso Error "API: consultar el bien eliminado" 404 "No existe" "" "$URL/api/bienes/18"
caso Error "API: id que no es número" 400 "número entero" "Exception" "$URL/api/bienes/abc"
caso Error "Página inexistente: 404 sin traza" 404 "No encontramos" "Apache Tomcat" "$URL/no-existe"
caso Error "Fallo interno: 500 sin traza" 500 "Algo falló" "Exception" "$URL/pruebas/fallo"
rm -f cuerpo.tmp
echo "Casos: $n. Fallos: $fallos"
[ "$fallos" -eq 0 ]
