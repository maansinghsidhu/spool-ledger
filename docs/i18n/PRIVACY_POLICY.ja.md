# スプールレジャー (SpoolLedger) — プライバシーポリシー

**最終更新日:** 2026-12-03 · **パッケージ ID:** `io.appfactory.spoolledger`

> **言語:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | 日本語 | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. ローカル優先の保管
フィラメントスプール在庫、印刷消費ログ、乾燥サイクル記録、見積もりデータは端末内のオフライン Room データベースにローカル保存されます。

## 2. 広告ゼロ・トラッカーゼロ
SpoolLedger には**広告 SDK**、**行動分析**、**追跡またはデータ販売ライブラリ**は一切含まれていません。

## 3. オープンソース・オフラインモード（`foss` フレーバー）
`foss` ビルドは **`INTERNET` 権限ゼロ**であり、Google Play Services や Firebase を含みません。`foss` 版（および `play` 版のオフライン／未構成時のフォールバック）では、在庫管理と AI アドバイザーの推論は 100% 端末上で動作します。

## 4. 任意のクラウド同期と AI アドバイザー（`play` フレーバー）
アカウント登録は完全に任意です。Google Play 版で Google またはメールでサインインすると、データは分離されたクラウド領域（`spool-ledger`）に同期されます。**設定**からいつでもログアウトまたはクラウドアカウントの完全削除が可能です。

Google Play 版で **AI 印刷アドバイザー**を実行すると、見積もり概要（ジョブ名、材質、グラム数・コスト・利益率の指標、任意の質問）が **Firebase AI Logic** 経由で **Google Gemini** に送信されます（オフライン時は端末内ロジックにフォールバックします）。

## 5. データの可搬性と管理
**設定**から JSON または CSV でいつでも在庫を書き出し・読み込みでき、一時 PDF キャッシュの削除やアカウント削除もアプリ内で完結します。

## 6. 推定値に関する免責事項
見積もり計算、残長物理計算、乾燥や材質の推奨は情報提供目的の工房向け推定値です。商用制作の前には必ずノズル/ベッド温度、重量、価格をご確認ください。
