# 线轴账本 (SpoolLedger)

> **离线优先的 3D 打印耗材线轴库、米数物理计算器与打印成本报价工具 — 零广告、无需强制注册。**

> **语言：** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | 简体中文 | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**SpoolLedger** (`io.appfactory.spoolledger`) 是专为 3D 打印爱好者、创客与打印农场打造的离线 Android 应用，提供精准耗材库存追踪、克重转米数物理计算与全面 FDM/光固化打印报价功能。

## 功能与版本

### 免费功能（100% 离线，零广告）
- **无限耗材线轴库**：记录品牌、材质 (PLA, PETG, ABS, TPU, ASA)、色板、喷嘴/热床温度与剩余重量。
- **去皮称重算米数**：将电子秤净重（毛重减空轴皮重）精准换算为剩余米数与可用打印时长。
- **打印成本与电费计算器**：综合克重、电价 ($/kWh)、打印时长与失败容错核算真实成本。
- **自动扣减克重**：记录已完成打印任务，立即从活跃线轴扣减耗材。
- **JSON/CSV 导出与导入**：本地随时备份与恢复全部库存及打印历史。
- **桌面微件**：直接在主屏幕查看低余量提醒和最近报价。

### Pro 工坊功能
- **商业报价生成器**：计入设备小时折旧、人工费、五金嵌件、平台手续费与利润率。
- **多线轴分配**：精细管理多材料打印任务。
- **批量阶梯定价矩阵**：快速核算批量订单折扣价。
- **湿度与烘干记录**：监控易受潮耗材（尼龙、PETG、TPU）。
- **品牌 PDF 与 Markdown 报价单**：导出专业客户报价单与发票。
- **AI 打印定价顾问**：提供利润率诊断与材质替代建议。

## 隐私与双风味架构
- **`foss`**：100% 开源、零网络权限、零追踪器、无 GMS 或 Firebase 依赖。
- **`play`**：提供可选 Google/邮箱登录与隔离云端同步。

## 从源码构建
需要 JDK 17 与 Android SDK (API 35)：
```bash
./gradlew assembleFossDebug
```
基于 MIT 许可证开源 ([LICENSE](../../LICENSE))。
