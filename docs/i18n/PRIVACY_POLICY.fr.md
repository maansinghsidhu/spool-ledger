# SpoolLedger — Politique de confidentialité

**Dernière mise à jour :** 2026-12-03 · **ID du paquet :** `io.appfactory.spoolledger`

> **Langues :** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | Français | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Stockage local prioritaire
Votre inventaire de bobines, déductions d'impression, journaux de séchage et devis sont stockés localement sur votre appareil dans une base Room hors ligne.

## 2. Zéro publicité et zéro traceur
SpoolLedger ne contient **aucun SDK publicitaire**, **aucune analyse comportementale** ni **aucune bibliothèque de pistage ou de revente de données**.

## 3. Mode hors ligne open source (variante `foss`)
La version `foss` ne déclare **aucune permission `INTERNET`** et n'inclut ni Google Play Services ni Firebase. Dans la variante `foss` (et hors ligne ou sans configuration sur `play`), l'inventaire et les heuristiques du conseiller IA s'exécutent à 100% sur votre appareil.

## 4. Synchronisation cloud optionnelle et Conseiller IA (variante `play`)
La connexion est strictement optionnelle. Si vous vous connectez avec Google ou par e-mail sur Google Play, votre coffre est synchronisé dans un espace cloud isolé (`spool-ledger`). Vous pouvez vous déconnecter ou supprimer votre compte cloud à tout moment dans **Paramètres**.

Lorsque vous utilisez le **Conseiller IA** dans la version Google Play, SpoolLedger transmet un résumé du devis (nom du projet, matériau, métriques de coût/marge et question facultative) à **Google Gemini** via **Firebase AI Logic** pour générer des recommandations (avec repli local hors ligne).

## 5. Portabilité et contrôle des données
Exportez ou importez votre stock en JSON ou CSV depuis **Paramètres**, videz le cache PDF temporaire en un geste ou supprimez définitivement votre compte.

## 6. Clause d'information
Les devis, calculs physiques et conseils de séchage sont des estimations informatives d'atelier. Vérifiez toujours températures, poids et prix avant toute production commerciale.
