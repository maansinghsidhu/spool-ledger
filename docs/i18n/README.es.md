# SpoolLedger

> **Almacén de bobinas de filamento 3D sin conexión, calculadora física de metros y presupuestos de impresión — sin anuncios ni registro obligatorio.**

> **Idiomas:** [English](../../README.md) | Español | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**SpoolLedger** (`io.appfactory.spoolledger`) es una aplicación Android diseñada para aficionados a la impresión 3D, makers y granjas de impresión. Ofrece seguimiento preciso del inventario de bobinas, cálculos automáticos de gramos a metros y presupuestación completa FDM/resina.

## Funciones y planes

### Funciones gratuitas (100% sin conexión, cero anuncios)
- **Almacén ilimitado de bobinas**: registra marca, material (PLA, PETG, ABS, TPU, ASA), muestra de color, temperaturas de boquilla/cama y peso restante.
- **Calculadora de metros menos tara**: convierte el peso neto en báscula (bruto menos tara de bobina vacía) en metros restantes y estimaciones.
- **Calculadora de coste y electricidad**: calcula el coste de material según gramos, tarifa kWh, duración y margen por fallos.
- **Descuento automático de gramos**: registra impresiones completadas para descontar gramos de la bobina activa.
- **Exportación e importación JSON/CSV**: respaldo y restauración local de inventario e historial.
- **Widget de inicio**: supervisa bobinas bajas y tu último presupuesto desde la pantalla de inicio.

### Funciones del Taller Pro
- **Presupuestos comerciales**: incluye depreciación por hora, mano de obra, insertos, comisiones y márgenes.
- **Asignaciones multibobina**: gestiona impresiones multimaterial por bobina.
- **Matriz de descuento por volumen**: precios escalonados para pedidos al por mayor.
- **Registros de humedad y secado**: seguimiento de materiales sensibles (Nailon, PETG, TPU).
- **Facturas PDF y presupuestos Markdown**: exportación profesional sin conexión.
- **Asesor IA de precios**: sugerencias inteligentes de margen y cambios de material.

## Garantía de privacidad y sabores
- **`foss`**: 100% código abierto, sin permiso de red, sin analíticas ni dependencias de Google Play Services.
- **`play`**: incluye inicio de sesión opcional con Google/correo y sincronización aislada en la nube.

## Compilar desde código fuente
Requiere JDK 17 y Android SDK (API 35):
```bash
./gradlew assembleFossDebug
```
Licenciado bajo licencia MIT ([LICENSE](../../LICENSE)).
