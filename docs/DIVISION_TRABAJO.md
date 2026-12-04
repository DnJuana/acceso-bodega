# División del trabajo en 5 partes

Propuesta para el Grupo 3 · Caso 4 "Acceso a Bodega". Las partes no tienen nombres asignados: el grupo se las reparte.

Cada parte tiene **código propio** (para poder explicarlo y modificarlo en vivo en la pregunta individual), sus **indicadores de la rúbrica** y una **sección del informe** o tarea de entrega. Los puntos son de la Parte A (70 pts en total) y son aproximados.

| Parte |Encargado | Tema | Indicadores | Pts aprox. |
|---|---|---|---|---|
| 1 | Jhon |Login, contraseñas con SHA-256, permisos Bluetooth y estructura | 1, 5, 8 | 14 |
| 2 | Felipe |CRUD de Usuario autorizado y persistencia | 2, 3, 6 (+ entrega, ind. 20) | 11 (+2) |
| 3 | - |Protocolo, interfaz Conexion / Simulador y sketch .ino | 4, 12, 14 | 15 |
| 4 | Marc Lorens |Control de acceso por tarjeta (TAG con hash) y bitácora | 7, 9, 10 | 14 |
| 5 | Yerko |Panel de la bodega, API de clima y flujo completo de la demo | 11, 13, 15 | 16 |

La Parte B (presentación, demo, preguntas individuales, trabajo en equipo) es de todos: cada integrante presenta su parte (~2 minutos cada uno en los 10 minutos).

---

## Parte 1 · Login, seguridad de contraseñas, permisos y estructura

**Archivos:** `MainActivity.kt`, `PantallaLogin.kt`, `Cuentas.kt`, `Permisos.kt`, `AndroidManifest.xml`

**Indicadores:**
- **1 (5 pts)** Proyecto en Kotlin + Compose, archivos por pantalla, nombres claros, compila sin errores. Es quien cuida que `main` siempre compile y revisa los Pull Request.
- **8 (5 pts)** Contraseñas comparadas por hash SHA-256; ninguna clave en texto plano en el código ni en el almacenamiento.
- **5 (4 pts)** Permisos de Bluetooth pedidos en ejecución y flujo claro cuando se deniegan.

**Tareas (buscar `TODO PARTE 1`):**
1. `Cuentas.kt`: guardar solo el hash de la clave y comparar `sha256(clave)`. Quitar la línea TEMPORAL.
2. `PantallaLogin.kt`: validar campos vacíos.
3. `Permisos.kt`: implementar `rememberPedirPermisosBluetooth` con `RequestMultiplePermissions`. Quitar la línea TEMPORAL.
4. Flujo de permiso denegado en el panel: explicar por qué se necesita y permitir reintentar o abrir Ajustes.

**Informe:** apoya la sección 1 (por qué Bluetooth) con la parte técnica de permisos.

**Para la defensa:** ¿por qué SHA-256 y no guardar la clave? ¿qué es un hash y por qué no se puede "desencriptar"? ¿qué permisos pide Android 12+ y por qué en ejecución?

---

## Parte 2 · CRUD de Usuario autorizado y persistencia

**Archivos:** `UsuarioAutorizado.kt`, `AlmacenUsuarios.kt`, `PantallaListaUsuarios.kt`, `PantallaFormularioUsuario.kt`

**Indicadores:**
- **2 (6 pts)** CRUD de Usuario autorizado (nombre, rol, código de tarjeta): crear, ver, editar y eliminar, con validación de campos.
- **3 (3 pts)** Los datos se conservan al cerrar la app; interfaz coherente y usable.
- **6 (2 pts)** Justificación escrita de Bluetooth o WiFi (informe, sección 1).
- **20 (2 pts, Parte B)** Entrega completa con los nombres correctos.

**Tareas (buscar `TODO PARTE 2`):**
1. `AlmacenUsuarios.kt`: `aTexto` y `deTexto` (formato `id|nombre|rol|tagHash`), basado en `Almacen.kt` de la clase.
2. Formulario: validación completa (campos obligatorios, formato del código de tarjeta, tarjeta repetida).
3. Rol con opciones fijas (ej. Administrador, Bodeguero, Visita).
4. Confirmación antes de eliminar.
5. Informe sección 1 y armado final de los entregables (`Caso4_Grupo3_proyecto.zip` sin carpeta `build`, `Caso4_Grupo3_sketch.ino`, `Caso4_Grupo3_informe.pdf`).

**Para la defensa:** ¿cómo se guardan los datos y dónde? ¿por qué el formulario no muestra el código de tarjeta al editar? ¿qué pasa si el nombre trae el carácter `|`?

---

## Parte 3 · Protocolo, Conexion / Simulador y sketch

**Archivos:** `Protocolo.kt`, `Conexion.kt`, `app/src/test/.../ProtocoloTest.kt`, `sketch/Caso4_Grupo3_sketch.ino`, `docs/evidencia/` (captura del monitor serie)

**Indicadores:**
- **4 (5 pts)** Interfaz `Conexion` con implementación simulada; las pantallas no dependen de cuál se use.
- **12 (5 pts)** Mensajes `$TIPO,campos*CC` con checksum para `CMD,PUERTA,OPEN`, `CMD,PUERTA,CLOSE` y `GET,TAG`.
- **14 (5 pts)** Sketch que envía y recibe el protocolo para TAG y PUERTA, probado por consola serial (con captura).

**Tareas (buscar `TODO PARTE 3`):**
1. `SimuladorConexion`: responder `GET,TAG` con `DAT,TAG,<codigo>` y aceptar solo `CMD,PUERTA,OPEN/CLOSE`.
2. (Opcional) que el simulador a veces devuelva un mensaje corrupto, para la demo del indicador 13.
3. Sketch: completar las respuestas de TAG y PUERTA, probar en el Monitor Serie y guardar la captura.
4. Completar las pruebas de `ProtocoloTest.kt`.
5. Acordar con el grupo los códigos de tarjeta de prueba (simulador, sketch y CRUD).

**Informe:** sección 3, límites del **checksum** (detecta errores pero no es cifrado ni autenticación; qué haría una solución real).

**Para la defensa:** calcular un checksum XOR a mano, ¿por qué existe la interfaz `Conexion`? ¿qué cambia para usar Bluetooth real?

---

## Parte 4 · Control de acceso por tarjeta y bitácora

**Archivos:** `ControlAcceso.kt`, `PantallaBitacora.kt`, `Seguridad.kt` (objeto `Bitacora` del kit)

**Indicadores:**
- **7 (6 pts)** Control propio del caso: solo los TAG autorizados abren la puerta (guardados como hash) y cada intento rechazado queda en la bitácora.
- **10 (4 pts)** Bitácora con fecha y hora de los eventos importantes, guardada en el teléfono y visible en la app.
- **9 (4 pts)** Matriz de riesgos y controles (mínimo 5 filas) relacionada con ISO 27400/27001 y OT (informe, sección 2).

**Tareas (buscar `TODO PARTE 4`):**
1. `hashTag`: normalizar el código y devolver `sha256(...)`.
2. `buscarUsuario`: comparar el hash de la tarjeta leída con el `tagHash` de cada usuario.
3. `registrarAcceso` y `registrarRechazo` en la bitácora (decidir si se enmascara el TAG).
4. `PantallaBitacora`: listar eventos (más nuevos primero), destacar rechazos.
5. Revisar que todos los eventos importantes queden registrados (login, conexión, accesos, rechazos, órdenes, errores, cambios en el CRUD).

**Informe:** sección 2 (matriz de riesgos) y sección 3, límites del **hash** (ej. un TAG corto se puede adivinar por fuerza bruta; sin sal; el hash no evita clonar la tarjeta).

**Para la defensa (preguntas sugeridas por la rúbrica):** ¿por qué guardas el TAG como hash y no el código directo? ¿qué información queda en la bitácora y para qué sirve? ¿qué riesgo queda aunque uses hash?

---

## Parte 5 · Panel de la bodega, API de clima y flujo de la demo

**Archivos:** `PantallaPanel.kt`, `ApiClima.kt`

**Indicadores:**
- **11 (7 pts)** La app consulta por internet la temperatura de Santiago (Open-Meteo), la muestra en el panel junto al estado de la puerta, procesa el JSON y maneja fallas (sin internet o tiempo agotado).
- **13 (4 pts)** La app descarta mensajes inválidos o corruptos y muestra el error; solo abre si el TAG es autorizado y registra los rechazos.
- **15 (5 pts)** Flujo completo: login → conectar → leer TAG → verificar usuario → abrir puerta → ACK → registro.

**Tareas (buscar `TODO PARTE 5`):**
1. Consultar la temperatura al abrir el panel y con el botón "Actualizar"; mostrar el error si falla.
2. Botón "Leer tarjeta" con el flujo completo (los pasos están escritos en el código).
3. Botón "Cerrar puerta" (esperar `ACK,PUERTA,CLOSE`).
4. Botón "Probar mensaje corrupto" que muestre el error.
5. Escribir el guion de la demo (qué se muestra y en qué orden, incluyendo modo avión para la falla de internet) y conducir la demo.

**Para la defensa:** ¿qué pasa si no hay internet? ¿por qué la consulta va en un hilo aparte? ¿cómo sabe la app que la puerta realmente se abrió?

---

## Dependencias entre partes

Todas pueden empezar hoy en paralelo: el esqueleto compila con valores temporales y cada función tiene su firma definida.

- La **Parte 5** necesita, para el flujo completo, que la **Parte 3** responda `GET,TAG` en el simulador y que la **Parte 4** tenga `buscarUsuario`. Mientras tanto puede hacer el clima y la interfaz.
- La **Parte 4** necesita usuarios guardados (**Parte 2**) para probar con datos reales.
- Las **Partes 2, 3 y 5** deben usar los mismos códigos de tarjeta de prueba.

**Funciones compartidas (no cambiar su firma sin avisar al grupo):**

| Función | Dueño | La usan |
|---|---|---|
| `Cuentas.validar(usuario, clave)` | Parte 1 | Login |
| `rememberPedirPermisosBluetooth { }` | Parte 1 | Panel |
| `AlmacenUsuarios.guardar / cargar` | Parte 2 | MainActivity |
| `MensajesBodega.*`, `Protocolo.leer` | Parte 3 | Panel |
| `Conexion.enviar / recibir` | Parte 3 | Panel |
| `ControlAcceso.hashTag / buscarUsuario / registrar*` | Parte 4 | MainActivity, Panel |
| `Bitacora.registrar / leer` | Parte 4 (kit) | Todos |

## Calendario sugerido (evaluación: jueves 10 de diciembre)

- **Jue 3 a dom 6:** cada parte implementa sus TODO en su propia rama.
- **Lun 7:** integración en `main` (todas las ramas unidas) y primera prueba del flujo completo.
- **Mar 8:** informe completo, captura del sketch, correcciones.
- **Mié 9:** ensayo de la presentación y de la demo; generar los 3 archivos de entrega.
- **Jue 10:** subir entregas antes de la presentación.
