// ============================================================================
// PARTE 3 · Sketch del microcontrolador · Caso 4: Acceso a Bodega
// Rúbrica: indicador 14 (envía y recibe el protocolo para TAG y PUERTA OPEN/CLOSE,
// probado por consola serial -> guardar captura en docs/evidencia/)
//
// Formato: $TIPO,campo1,campo2*CC   (CC = XOR de los caracteres entre $ y *)
// Pruebas por el Monitor Serie (115200 baudios, fin de línea "Nueva línea"):
//   $GET,TAG*28           -> $DAT,TAG,<codigo>*CC
//   $CMD,PUERTA,OPEN*59   -> $ACK,PUERTA,OPEN*5A
//   $CMD,PUERTA,CLOSE*1B  -> $ACK,PUERTA,CLOSE*18
//   $CMD,PUERTA,OPEN*00   -> $ERR,CHK*29   (checksum malo)
//   CMD,PUERTA,OPEN       -> $ERR,FMT*36   (sin $ ni *)
// Basado en microcontrolador.ino del kit.
// ============================================================================

const int PIN_CERRADURA = 2;   // LED o relé que representa la cerradura
String linea = "";

// Tarjetas que el lector "lee" (simuladas). Deben coincidir con SimuladorConexion.
// TODO PARTE 3: acordar los códigos con el grupo
const char* TARJETAS[] = { "A1B2C3D4", "CAFE1234", "DEADBEEF" };
const int N_TARJETAS = 3;

String checksum(String cuerpo) {
  byte x = 0;
  for (unsigned int i = 0; i < cuerpo.length(); i++) x ^= cuerpo[i];
  char buf[3];
  sprintf(buf, "%02X", x);
  return String(buf);
}

void enviar(String cuerpo) {
  Serial.println("$" + cuerpo + "*" + checksum(cuerpo));
}

void procesar(String m) {
  m.trim();
  int fin = m.indexOf('*');
  if (!m.startsWith("$") || fin < 0) { enviar("ERR,FMT"); return; }
  String cuerpo = m.substring(1, fin);
  if (m.substring(fin + 1) != checksum(cuerpo)) { enviar("ERR,CHK"); return; }

  if (cuerpo == "GET,TAG") {
    // TODO PARTE 3: responder "DAT,TAG," + una tarjeta de TARJETAS (random(N_TARJETAS))
    enviar("ERR,CMD");   // <- reemplazar
  } else if (cuerpo == "CMD,PUERTA,OPEN") {
    // TODO PARTE 3: activar PIN_CERRADURA y responder ACK,PUERTA,OPEN
    enviar("ERR,CMD");   // <- reemplazar
  } else if (cuerpo == "CMD,PUERTA,CLOSE") {
    // TODO PARTE 3: desactivar PIN_CERRADURA y responder ACK,PUERTA,CLOSE
    enviar("ERR,CMD");   // <- reemplazar
  } else {
    enviar("ERR,CMD");
  }
}

void setup() {
  Serial.begin(115200);
  pinMode(PIN_CERRADURA, OUTPUT);
  digitalWrite(PIN_CERRADURA, LOW);   // la puerta parte cerrada
  randomSeed(analogRead(0));
}

void loop() {
  while (Serial.available()) {
    char c = Serial.read();
    if (c == '\n') { procesar(linea); linea = ""; }
    else if (c != '\r' && linea.length() < 64) linea += c;
  }
}
