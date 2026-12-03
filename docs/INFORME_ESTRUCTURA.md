# Estructura del informe (2 a 4 páginas)

Archivo final: `Caso4_Grupo3_informe.pdf`. Armado final: Parte 2.

## Portada breve (media página como máximo)
INACAP · TI3V42 · Evaluación 2 · Caso 4 Acceso a Bodega · Grupo 3 · integrantes.

## 1. Justificación de la conexión (Bluetooth o WiFi) · Parte 2 (con apoyo de Parte 1)
Indicador 6. Por qué es la más pertinente para el lector de tarjetas de una bodega: alcance, consumo, si la puerta debe funcionar sin internet, seguridad, costo. Mencionar que la app usa WiFi/internet solo para la API de clima.

## 2. Matriz de riesgos y controles · Parte 4
Indicador 9. Mínimo 5 filas, relacionada con ISO 27400 / 27001 y con la industria OT.

| # | Riesgo | Probabilidad | Impacto | Control aplicado en la app | Referencia (ISO / OT) |
|---|---|---|---|---|---|
| 1 | Tarjeta no autorizada intenta abrir | | | TAG verificado contra hash + registro del rechazo | |
| 2 | Robo de la base de usuarios del teléfono | | | TAG y claves guardados como hash | |
| 3 | Mensaje alterado o corrupto en el canal | | | Checksum; se descarta y se muestra el error | |
| 4 | Acceso no autorizado a la app | | | Login con SHA-256 | |
| 5 | Sin internet / API caída | | | Manejo de fallas, la puerta funciona igual | |
| 6 | Clonación de tarjeta / falsificación de mensajes | | | (riesgo residual: ver sección 3) | |

## 3. Límites del hash y del checksum · Partes 3 y 4
- **Checksum (Parte 3):** detecta errores accidentales, pero no impide falsificar un mensaje ni lo oculta: no es cifrado ni autenticación. Solución real: cifrado del canal (ej. BLE con emparejamiento seguro, TLS), autenticación del dispositivo, códigos MAC (HMAC).
- **Hash (Parte 4):** protege el TAG y la clave si roban el almacenamiento, pero un TAG o clave corta se puede adivinar por fuerza bruta, sin sal dos usuarios iguales tienen el mismo hash, y no impide clonar la tarjeta física.

## Conclusión (opcional, 3 a 5 líneas)
