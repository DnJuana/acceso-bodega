// Sketch Caso 4: Acceso a Bodega
// Protocolo: $TIPO,campos*CC a 9600 baudios

const int PIN_CERRADURA = 8; // Relé o LED indicador de cerradura
String tarjetas[] = {"A1B2C3D4", "CAFE1234", "DEADBEEF"};
int indiceTarjeta = 0;

String calcularChecksum(String cuerpo) {
    byte x = 0;
    for (unsigned int i = 0; i < cuerpo.length(); i++) {
        x ^= (byte)cuerpo[i];
    }
    char hex[3];
    sprintf(hex, "%02X", x);
    return String(hex);
}

String armarMensaje(String cuerpo) {
    return "$" + cuerpo + "*" + calcularChecksum(cuerpo);
}

void setup() {
    Serial.begin(9600);
    pinMode(PIN_CERRADURA, OUTPUT);
    digitalWrite(PIN_CERRADURA, LOW);
}

void loop() {
    if (Serial.available()) {
        String linea = Serial.readStringUntil('\n');
        linea.trim();
        if (linea.length() == 0) return;

        int asterisco = linea.indexOf('*');
        if (!linea.startsWith("$") || asterisco < 0) {
            Serial.println(armarMensaje("ERR,CHK"));
            return;
        }

        String cuerpo = linea.substring(1, asterisco);
        String chkRecibido = linea.substring(asterisco + 1);

        if (chkRecibido.length() != 2 || chkRecibido != calcularChecksum(cuerpo)) {
            Serial.println(armarMensaje("ERR,CHK"));
            return;
        }

        if (cuerpo == "CMD,PUERTA,OPEN") {
            digitalWrite(PIN_CERRADURA, HIGH);
            Serial.println(armarMensaje("ACK,PUERTA,OPEN"));
        }
        else if (cuerpo == "CMD,PUERTA,CLOSE") {
            digitalWrite(PIN_CERRADURA, LOW);
            Serial.println(armarMensaje("ACK,PUERTA,CLOSE"));
        }
        else if (cuerpo == "GET,TAG") {
            String tagActual = tarjetas[indiceTarjeta];
            indiceTarjeta = (indiceTarjeta + 1) % 3;
            Serial.println(armarMensaje("DAT,TAG," + tagActual));
        }
        else {
            Serial.println(armarMensaje("ERR,CMD"));
        }
    }
}