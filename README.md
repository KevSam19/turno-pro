<div align="center">

<img src="icons/icon-512.png" alt="Axo, el ajolote enfermero de Enfermia" width="140" height="140" style="border-radius:32px">

# 🩺 Enfermia

### Asistente clínico de enfermería, con Axo el ajolote enfermero

**Organiza tu turno completo desde el celular, sin internet y sin cuentas.**

[![Usar en el navegador](https://img.shields.io/badge/🌐_Usar_en_el_navegador-kevsam19.github.io-0b6bcb?style=for-the-badge)](https://kevsam19.github.io/turno-pro/)
[![Descargar APK](https://img.shields.io/badge/📱_Descargar_APK-Android-3ddc84?style=for-the-badge)](https://github.com/KevSam19/turno-pro/releases/download/apk-latest/TurnoPro.apk)

![Offline](https://img.shields.io/badge/100%25-offline-0f766e?style=flat-square)
![Sin cuentas](https://img.shields.io/badge/sin-cuentas_ni_servidor-7c3aed?style=flat-square)
![Un solo archivo](https://img.shields.io/badge/un_solo-archivo_HTML-e56b9f?style=flat-square)
![Español](https://img.shields.io/badge/idioma-español_MX-f59e0b?style=flat-square)

</div>

---

## ✨ ¿Qué hace Enfermia?

Enfermia es una app móvil de **un solo archivo HTML**, sin dependencias, que funciona **sin conexión**. Todos los datos se guardan **solo en tu dispositivo**; nada sale de tu teléfono.

### 🛡️ Seguridad clínica

- **Copiloto de seguridad**: antes de aplicar un medicamento cruza alergias, detecta doble dosis, vía incorrecta y dosis fuera de rango.
- **Semáforo de deterioro**: calcula **NEWS2, qSOFA, MEWS y PEWS** al capturar signos; la cama cambia de color según la gravedad.
- **Tablero de infusiones**: varias venoclisis a la vez con cuenta regresiva al término de la bolsa y aviso antes de que se acabe.
- **Nota de evolución automática** y **bitácora sellada** con hash encadenado, a prueba de ediciones.

### 🔄 Flujo de trabajo

- **Relevo por QR sin internet**: genera el QR de un paciente o del turno completo y tu compañera lo escanea con la app.
- **Podcast de relevo**: escucha la entrega SBAR en voz alta mientras caminas.
- **Manos libres por voz** y **radar de carga del día** con picos de trabajo y pulso del turno.
- **Cronómetro de código/paro**: metrónomo de compresiones a 110/min, contadores de adrenalina y registro exportable.

### 🧮 Día a día

- Indicaciones con recordatorios, signos vitales con gráficas y balance hídrico.
- **9 calculadoras**: goteo, dosis por peso, dilución, superficie corporal, IMC, diuresis, bomba de infusión, depuración de creatinina y quemaduras.
- Escalas clínicas, entrega **SBAR**, protocolos locales en contexto y tablero pictográfico para pacientes no verbales.
- **Modo nocturno rojo** para rondas, **modo guantes** con controles gigantes y **simulador de turno** para practicar sin riesgo.

---

## 📲 Cómo usarla

### Android (APK)

Descarga el APK firmado, que se compila automáticamente con cada cambio:

**[⬇️ Descargar Enfermia.apk](https://github.com/KevSam19/turno-pro/releases/download/apk-latest/TurnoPro.apk)**

### iPhone (sin App Store)

1. Abre **[kevsam19.github.io/turno-pro](https://kevsam19.github.io/turno-pro/)** en **Safari**.
2. Toca **Compartir** → **Agregar a pantalla de inicio**.
3. Queda como una app más y funciona sin internet.

### Navegador

Entra directo a **[kevsam19.github.io/turno-pro](https://kevsam19.github.io/turno-pro/)** desde cualquier dispositivo.

---

## 🚀 Primer uso

Al abrir por primera vez, la app inicia limpia (sin pacientes ni datos de ejemplo) y muestra una bienvenida animada con Axo: elección de apariencia (tema y color), tu nombre y un mini tutorial por las secciones. El tutorial se puede repetir desde **Ajustes → Ayuda**. Los datos de ejemplo solo se cargan si se piden desde Ajustes.

Para respaldar tus datos usa **Ajustes → Exportar respaldo**. Cada teléfono guarda lo suyo; el relevo entre compañeras se pasa por QR, sin servidor.

---

## 🛠️ Detalles técnicos

| | |
|---|---|
| **Arquitectura** | Un solo `index.html`, sin dependencias, offline con service worker |
| **Datos** | `localStorage` en el dispositivo, sin cuentas ni servidor |
| **Android** | Capacitor 7 (`com.kevsam19.turnopro`), Android 6.0+, APK firmado vía GitHub Actions |
| **Web** | GitHub Pages + PWA instalable (iOS y Android) |

Cada cambio en `main` compila automáticamente el APK y lo publica en la release [`apk-latest`](https://github.com/KevSam19/turno-pro/releases/tag/apk-latest).

---

<div align="center">

Hecho con 💗 por **Kevin** y **Axo** 🩺

*Enfermia no sustituye el juicio clínico ni los protocolos de tu hospital.*

</div>
