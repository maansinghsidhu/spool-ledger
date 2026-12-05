# 线轴账本 (SpoolLedger) — 隐私政策

**最后更新：** 2026-12-03 · **包名：** `io.appfactory.spoolledger`

> **语言：** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | 简体中文 | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. 本地优先存储
您的耗材线轴库存、打印扣减记录、烘干日志与成本报价均保存在设备本地的离线 Room 数据库和 DataStore 偏好设置中。

## 2. 零广告与零追踪器
SpoolLedger 不包含**任何广告 SDK**、**行为分析**或**第三方追踪/数据出售库**。

## 3. 开源离线模式（`foss` 风味）
开源 `foss` 构建声明**零 `INTERNET` 权限**，不包含 Google Play Services 或 Firebase SDK。在 `foss` 版本中（以及 `play` 版本的离线或未配置回退模式下），所有库存与 AI 顾问推理均 100% 在设备端运行。

## 4. 可选云同步与 AI 打印顾问（`play` 风味）
账号登录完全可选。如果您在 Google Play 版本中选择使用 Google 或邮箱登录，您的数据将同步到独立的 SpoolLedger 云空间（`spool-ledger`）。您可随时在**设置**中退出或永久删除云端账号及同步数据。

在 Google Play 版本中调用 **AI 打印顾问**时，SpoolLedger 会通过 **Firebase AI Logic** 将打印报价摘要（任务名称、所选材料、克重/成本/利润率指标及可选提问）发送至 **Google Gemini** 以生成建议（离线或未配置时自动回退至本地算法）。

## 5. 数据可携带性与控制权
您随时可在**设置**中将库存导出或导入为开放 JSON/CSV 格式，一键清除临时导出的 PDF 缓存，或在应用内直接永久删除账号。

## 6. 估算免责声明
成本报价、剩余长度物理换算与烘干/耗材建议均为工作坊参考估算值。商业生产前请务必核实喷嘴/热床温度、线轴克重及实际定价。
