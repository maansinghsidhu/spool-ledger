# SpoolLedger

> **Estoque offline de filamentos 3D, calculadora física de metros e orçamentos de impressão — zero anúncios, sem login obrigatório.**

> **Idiomas:** [English](../../README.md) | [Español](README.es.md) | Português (Brasil) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**SpoolLedger** (`io.appfactory.spoolledger`) é um aplicativo Android offline para makers, hobbistas e fazendas de impressão 3D, oferecendo controle preciso de carretéis, conversão de gramas para metros e orçamento FDM/resina.

## Recursos e planos

### Recursos gratuitos (100% offline, zero anúncios)
- **Estoque ilimitado de carretéis**: marca, material (PLA, PETG, ABS, TPU, ASA), cor, temperaturas e peso restante.
- **Calculadora de metros com desconto de tara**: converta o peso líquido (bruto menos tara vazia) em metros e horas restantes.
- **Calculadora de custos e energia**: calcule material, tarifa kWh, duração e margem de falha.
- **Dedução automática de gramas**: registre impressões concluídas para descontar do carretel ativo.
- **Exportação/importação JSON e CSV**: backup e restauração locais.
- **Widget na tela inicial**: monitore carretéis baixos e o último orçamento salvo.

### Recursos Oficina Pro
- **Orçamento comercial**: depreciação por hora, mão de obra, insertos, taxas e margem de lucro.
- **Múltiplos carretéis**: gerencie trabalhos multimateriais.
- **Tabela de preços em lote**: descontos progressivos por quantidade.
- **Registros de umidade e secagem**: acompanhe materiais higroscópicos (Náilon, PETG, TPU).
- **Faturas PDF e Markdown**: exportação profissional pronta para clientes.
- **Consultor IA de preços**: sugestões de margem e substituição de materiais.

## Privacidade e arquitetura dual-flavor
- **`foss`**: 100% código aberto, zero permissão de rede, zero rastreadores, sem GMS ou Firebase.
- **`play`**: login opcional Google/e-mail e sincronização isolada na nuvem.

## Compilar do código-fonte
Requer JDK 17 e Android SDK (API 35):
```bash
./gradlew assembleFossDebug
```
Distribuído sob a Licença MIT ([LICENSE](../../LICENSE)).
