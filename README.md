# Turno Pro · Asistente Clínico de Enfermería

App móvil de un solo archivo HTML (sin dependencias, funciona sin conexión) para organizar el trabajo de enfermería del día: indicaciones con recordatorios, signos vitales con gráficas, balance hídrico, escalas clínicas, 9 calculadoras (goteo, dosis por peso, dilución, superficie corporal, IMC, diuresis, bomba de infusión, depuración de creatinina y quemaduras) y entrega SBAR. El saludo y la agenda se adaptan a la hora (días, tardes y noches).

Los datos se guardan solo en el navegador del dispositivo (localStorage).

Publicada con GitHub Pages: https://kevsam19.github.io/turno-pro/

## APK para Android
Cada cambio en `main` compila automáticamente el APK con GitHub Actions (Capacitor + Android SDK) y lo publica firmado en la release [`apk-latest`](https://github.com/KevSam19/turno-pro/releases/tag/apk-latest):

- Descarga directa: https://github.com/KevSam19/turno-pro/releases/download/apk-latest/TurnoPro.apk
- Proyecto Android: carpeta `android/` (Capacitor 7, `com.kevsam19.turnopro`, Android 6.0+).
- La firma usa los secretos del repositorio (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`). El keystore de respaldo está en la carpeta `android-signing/` del chat (no se sube al repo).
- Los datos siguen siendo locales de cada teléfono; para respaldarlos usa Ajustes → Exportar respaldo.

## Primer uso
Al abrir por primera vez la app inicia limpia (sin pacientes ni datos de ejemplo) y muestra una bienvenida animada: elección de apariencia (tema y color), nombre del usuario y un mini tutorial por las secciones. El tutorial se puede repetir desde Ajustes → Ayuda. Los datos de ejemplo solo se cargan si se piden desde Ajustes.

