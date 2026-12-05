# SpoolLedger — Política de Privacidade

**Última atualização:** 2026-12-03 · **ID do pacote:** `io.appfactory.spoolledger`

> **Idiomas:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | Português (Brasil) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Armazenamento local em primeiro lugar
Seu estoque de filamentos, deduções de impressão, logs de secagem e orçamentos ficam salvos localmente no banco de dados Room offline do aparelho.

## 2. Zero anúncios e zero rastreadores
O SpoolLedger **não contém SDKs de anúncios**, **análises comportamentais** ou **bibliotecas de rastreamento ou venda de dados**.

## 3. Modo offline de código aberto (versão `foss`)
A versão `foss` declara **zero permissão `INTERNET`** e não inclui Google Play Services nem Firebase. Na versão `foss` (e quando a versão `play` está offline ou não provisionada), todo o estoque e as heurísticas do consultor de IA rodam 100% no dispositivo.

## 4. Sincronização na nuvem opcional e Consultor de IA (versão `play`)
O login é estritamente opcional. Se você entrar com Google ou e-mail na versão do Google Play, seu cofre e padrões são sincronizados com o espaço isolado `spool-ledger`. Você pode sair ou excluir sua conta na nuvem a qualquer momento em **Ajustes**.

Ao usar o **Consultor de IA** na versão do Google Play, o SpoolLedger envia um resumo do orçamento (nome do trabalho, material, métricas de custo/gramas/margem e sua pergunta opcional) ao **Google Gemini** via **Firebase AI Logic** para gerar recomendações (com fallback local quando offline).

## 5. Portabilidade e controle
Exporte ou importe seu estoque em JSON ou CSV em **Ajustes**, limpe o cache temporário com um toque ou exclua sua conta definitivamente dentro do app.

## 6. Aviso sobre estimativas
Orçamentos, cálculos físicos e dicas de secagem são estimativas informativas. Sempre confira temperaturas, pesos e preços comerciais antes de produzir.
