# SpoolLedger — Informativa sulla Privacy

**Ultimo aggiornamento:** 2026-12-03 · **ID pacchetto:** `io.appfactory.spoolledger`

> **Lingue:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | Italiano | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Archiviazione locale prioritaria
Il tuo inventario bobine, i consumi di stampa, i registri di essiccazione e i preventivi sono salvati localmente sul dispositivo in un database Room offline.

## 2. Zero pubblicità e zero tracciamento
SpoolLedger **non contiene SDK pubblicitari**, **analisi comportamentali** né **librerie di tracciamento o vendita dati**.

## 3. Modalità offline open source (variante `foss`)
La build `foss` dichiara **zero permessi `INTERNET`** e non include Google Play Services o Firebase. Nella variante `foss` (e in modalità offline o non configurata della variante `play`), inventario ed euristiche del consulente IA vengono eseguiti al 100% sul dispositivo.

## 4. Sincronizzazione cloud facoltativa e Consulente IA (variante `play`)
L'accesso è strettamente facoltativo. Scegliendo Google o e-mail nella versione Google Play, i dati vengono sincronizzati in uno spazio cloud isolato (`spool-ledger`). Puoi uscire o eliminare definitivamente l'account cloud in qualsiasi momento da **Impostazioni**.

Quando avvii il **Consulente IA** nella versione Google Play, SpoolLedger invia un riepilogo del preventivo (nome lavoro, materiale, metriche di costo/grammi/margine e domanda facoltativa) a **Google Gemini** tramite **Firebase AI Logic** per generare consigli (con fallback locale offline).

## 5. Portabilità e controllo
Esporta o importa il tuo archivio in JSON o CSV da **Impostazioni**, svuota la cache temporanea con un tocco o elimina l'account direttamente dall'app.

## 6. Avviso sulle stime
Preventivi, calcoli fisici e indicazioni di essiccazione sono stime informative. Verifica sempre temperature, pesi e prezzi commerciali prima della produzione.
