# SpoolLedger — Política de Privacidad

**Última actualización:** 2026-12-03 · **ID de paquete:** `io.appfactory.spoolledger`

> **Idiomas:** [English](../../PRIVACY_POLICY.md) | Español | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Almacenamiento local primero
Tu inventario de bobinas, descuentos de impresión, registros de secado y presupuestos se almacenan localmente en tu dispositivo mediante una base de datos Room sin conexión.

## 2. Cero anuncios y cero rastreadores
SpoolLedger no contiene **ningún SDK de publicidad**, **ninguna analítica de comportamiento** ni **bibliotecas de seguimiento o venta de datos**.

## 3. Modo sin conexión de código abierto (sabor `foss`)
La compilación `foss` declara **cero permisos `INTERNET`** y no incluye Google Play Services ni Firebase. En el sabor `foss` (y cuando el sabor `play` está sin conexión o sin aprovisionar), todo el inventario y las heurísticas del asesor de IA se ejecutan 100% en tu dispositivo.

## 4. Sincronización en la nube opcional y Asesor de IA (sabor `play`)
El inicio de sesión es totalmente opcional. Si eliges iniciar sesión con Google o correo en la versión de Google Play, tus datos se sincronizan con tu espacio aislado (`spool-ledger`). Puedes cerrar sesión o eliminar tu cuenta y datos en la nube en cualquier momento desde **Ajustes**.

Al pulsar **Analizar presupuesto y bobinas** en la versión de Google Play, SpoolLedger envía un resumen del presupuesto (nombre del trabajo, material, métricas de coste/gramos/margen y tu consulta opcional) a **Google Gemini** mediante **Firebase AI Logic** para generar recomendaciones (con respaldo local sin conexión).

## 5. Control y portabilidad
Exporta o importa tu almacén como JSON o CSV desde **Ajustes**, limpia la caché temporal con un toque o elimina tu cuenta permanentemente.

## 6. Aviso sobre estimaciones
Los presupuestos, cálculos físicos y consejos de secado son estimaciones informativas de taller. Verifica siempre temperaturas, pesos y precios comerciales antes de producir.
