# SpoolLedger

> **Coffre de bobines 3D hors ligne, calculateur physique de mètres et devis d'impression — zéro pub, zéro inscription obligatoire.**

> **Langues :** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | Français | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**SpoolLedger** (`io.appfactory.spoolledger`) est une application Android hors ligne destinée aux makers 3D et fermes d'impression pour suivre l'inventaire de bobines, convertir grammes en mètres et chiffrer les impressions FDM/résine.

## Fonctionnalités et offres

### Fonctions gratuites (100% hors ligne, zéro pub)
- **Stock illimité de bobines** : marque, matériau (PLA, PETG, ABS, TPU, ASA), couleur, températures et poids restant.
- **Calculateur de mètres tare déduite** : convertit le poids net (brut moins tare à vide) en mètres et heures restants.
- **Calculateur de coûts et d'électricité** : calcule le coût réel avec grammes, tarif kWh, durée et marge d'échec.
- **Déduction automatique** : enregistrez une impression terminée pour déduire les grammes de la bobine active.
- **Export / import JSON & CSV** : sauvegarde et restauration locales.
- **Widget d'accueil** : surveillez les bobines basses et le dernier devis.

### Fonctions Atelier Pro
- **Devis commercial** : amortissement machine, main-d'œuvre, inserts, frais de plateforme et marge.
- **Allocations multi-bobines** : gestion des impressions multi-matériaux.
- **Grille de prix par lot** : tarifs dégressifs sur volume.
- **Journaux d'humidité et de séchage** : suivi des matériaux sensibles (Nylon, PETG, TPU).
- **Factures PDF et devis Markdown** : export professionnel hors ligne.
- **Conseiller IA tarifs & filaments** : recommandations de marge et d'alternatives.

## Confidentialité et architecture dual-flavor
- **`foss`** : 100% open source, aucune permission réseau, aucun traceur, ni GMS ni Firebase.
- **`play`** : connexion Google/e-mail optionnelle et synchronisation cloud isolée.

## Compiler depuis les sources
Nécessite JDK 17 et Android SDK (API 35) :
```bash
./gradlew assembleFossDebug
```
Distribué sous licence MIT ([LICENSE](../../LICENSE)).
