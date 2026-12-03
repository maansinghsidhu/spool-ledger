# SpoolLedger

> **Archivio bobine 3D offline, calcolatore fisico dei metri e preventivi di stampa — zero pubblicità, nessuna registrazione obbligatoria.**

> **Lingue:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | Italiano | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**SpoolLedger** (`io.appfactory.spoolledger`) è un'app Android offline progettata per maker e print farm 3D per gestire l'inventario delle bobine, convertire grammi in metri e calcolare preventivi FDM/resina.

## Funzioni e piani

### Funzioni gratuite (100% offline, zero pubblicità)
- **Archivio bobine illimitato**: marca, materiale (PLA, PETG, ABS, TPU, ASA), colore, temperature e peso residuo.
- **Calcolatore metri al netto della tara**: converte il peso netto su bilancia in metri e ore residue.
- **Calcolatore costi ed elettricità**: stima i costi reali con tariffa kWh, durata e margine scarti.
- **Scalatura automatica dei grammi**: registra le stampe completate per aggiornare la bobina attiva.
- **Esportazione/importazione JSON e CSV**: backup e ripristino locali.
- **Widget schermata Home**: monitora bobine quasi finite e l'ultimo preventivo.

### Funzioni Officina Pro
- **Preventivi commerciali**: ammortamento orario, manodopera, inserti, commissioni e margine di profitto.
- **Allocazioni multi-bobina**: gestione di stampe multimateriale.
- **Listino sconti per quantità**: prezzi a scaglioni per lotti.
- **Registri umidità ed essiccazione**: controllo per materiali igroscopici (Nylon, PETG, TPU).
- **Fatture PDF e preventivi Markdown**: esportazione professionale offline.
- **Consulente IA prezzi**: suggerimenti su margini e materiali.

## Privacy e architettura dual-flavor
- **`foss`**: 100% open source, zero permessi di rete, zero tracker, niente GMS o Firebase.
- **`play`**: accesso facoltativo Google/e-mail e sincronizzazione cloud isolata.

## Compilazione da sorgente
Richiede JDK 17 e Android SDK (API 35):
```bash
./gradlew assembleFossDebug
```
Distribuito con licenza MIT ([LICENSE](../../LICENSE)).
