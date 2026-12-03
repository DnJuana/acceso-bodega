# Acceso a Bodega · Caso 4 · Grupo 3

INACAP · Aplicaciones Móviles para IoT (TI3V42) · Evaluación 2.

App Android en Kotlin + Jetpack Compose que controla el acceso a una bodega con tarjetas: lee el TAG desde un microcontrolador (simulado), verifica si pertenece a un usuario autorizado (guardado como hash), abre o cierra la puerta con el protocolo `$TIPO,campos*CC`, registra todo en una bitácora y muestra la temperatura exterior de Santiago (Open-Meteo).

> **Estado:** esqueleto. Cada archivo indica a qué parte pertenece y qué falta con comentarios `TODO PARTE N`. La propuesta de división está en [docs/DIVISION_TRABAJO.md](docs/DIVISION_TRABAJO.md).

## Arquitectura

```
Pantallas (Compose) ──► interfaz Conexion ──► SimuladorConexion   (se usa en la entrega)
                                         └─► BluetoothConexion    (opcional, con hardware)
Pantallas (Compose) ──► ApiClima ──► internet (WiFi) ──► Open-Meteo
Microcontrolador (.ino) habla el mismo protocolo y se prueba por consola serial
```

## Estructura

```
app/src/main/java/com/example/myapplication/
├── MainActivity.kt               Navegación entre pantallas               · Parte 1
├── PantallaLogin.kt              Login                                     · Parte 1
├── Cuentas.kt                    Validación de la clave con SHA-256        · Parte 1
├── Permisos.kt                   Permisos de Bluetooth en ejecución        · Parte 1
├── UsuarioAutorizado.kt          Entidad del CRUD                          · Parte 2
├── AlmacenUsuarios.kt            Persistencia (SharedPreferences)          · Parte 2
├── PantallaListaUsuarios.kt      Ver / eliminar usuarios                   · Parte 2
├── PantallaFormularioUsuario.kt  Crear / editar usuario                    · Parte 2
├── Protocolo.kt                  Protocolo + mensajes de la bodega (kit)   · Parte 3
├── Conexion.kt                   Interfaz Conexion + SimuladorConexion     · Parte 3
├── ControlAcceso.kt              TAG con hash, accesos y rechazos          · Parte 4
├── PantallaBitacora.kt           Bitácora visible en la app                · Parte 4
├── Seguridad.kt                  sha256, ahora(), Bitacora (kit)           · Parte 4
├── PantallaPanel.kt              Panel: puerta, clima y flujo de la demo   · Parte 5
└── ApiClima.kt                   Consumo de Open-Meteo (kit)               · Parte 5
app/src/test/.../ProtocoloTest.kt Pruebas del protocolo                     · Parte 3
sketch/Caso4_Grupo3_sketch.ino    Sketch del microcontrolador               · Parte 3
docs/DIVISION_TRABAJO.md          División en 5 partes
docs/INFORME_ESTRUCTURA.md        Estructura del informe
docs/evidencia/                   Capturas (monitor serie, demo)
```

## Protocolo (Caso 4)

| Mensaje | Significado |
|---|---|
| `$GET,TAG*28` | App pide leer la tarjeta |
| `$DAT,TAG,A1B2C3D4*03` | Micro responde el código leído |
| `$CMD,PUERTA,OPEN*59` / `$ACK,PUERTA,OPEN*5A` | Abrir puerta / confirmación |
| `$CMD,PUERTA,CLOSE*1B` / `$ACK,PUERTA,CLOSE*18` | Cerrar puerta / confirmación |
| `$ERR,CHK*29` · `$ERR,FMT*36` · `$ERR,CMD*23` | Checksum inválido · formato · comando desconocido |

`CC` = XOR de todos los caracteres entre `$` y `*`, en 2 dígitos hexadecimales.

## Cómo abrirlo

1. Android Studio → **File › Open** → la carpeta del repositorio. Esperar el *Gradle sync*.
2. Ejecutar en un emulador o teléfono (minSdk 24).
3. Las pruebas del protocolo se corren con ▶ junto a `ProtocoloTest`.

La configuración de Gradle es la del proyecto visto en clases (AGP 9.0.1, Gradle 9.1.0). **Si tu Android Studio no sincroniza** por versión, crea un **New Project › Empty Activity** con el paquete `com.example.myapplication` y copia la carpeta `app/src/main/java/com/example/myapplication/`, los permisos de `AndroidManifest.xml` y la carpeta `app/src/test/` (el enunciado recomienda no copiar proyectos entre computadores con versiones distintas).

## Cómo trabajar en grupo

- Cada parte trabaja en su rama: `parte-1-login`, `parte-2-crud`, `parte-3-protocolo`, `parte-4-acceso`, `parte-5-panel`.
- Se integra a `main` con un Pull Request; `main` siempre debe compilar.
- Buscar los pendientes con **Edit › Find › Find in Files** → `TODO PARTE`.
- Las líneas marcadas **TEMPORAL** existen solo para que la app corra mientras tanto: hay que quitarlas.
- No cambiar la firma de las funciones compartidas sin avisar (tabla en la división del trabajo).

## Entregables (antes de la presentación del 10 de diciembre)

- `Caso4_Grupo3_proyecto.zip`: el proyecto sin la carpeta `build`.
- `Caso4_Grupo3_sketch.ino`: el sketch + captura de la prueba por consola serial.
- `Caso4_Grupo3_informe.pdf`: 2 a 4 páginas (ver `docs/INFORME_ESTRUCTURA.md`).
