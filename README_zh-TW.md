# StFix

[English](README.md) | [繁體中文](README_zh-TW.md) | [简体中文](README_zh-CN.md)

LSPosed 模塊。修復 Speedtest 在 root／改機環境下的閃退：電話信息查詢回傳安全預設值、阻止綁定 Google 廣告 CustomTabs 服務、保護服務連接回調不因空指針崩潰。

## 作用域

`org.zwanoo.android.speedtest (Speedtest by Ookla)`

## 安裝

1. 從 Releases 下載 APK 並安裝。
2. 在 LSPosed 管理器啟用模塊。
3. 勾選上面的作用域。
4. 重啟（或強制停止作用域應用後重開）。

## 說明

新版 libxposed API 模塊（minApiVersion 101）。已在 Android 12 實測，代理測速不再閃退。

需要 LSPosed（或兼容的 Xposed 框架）及 Android 8.0 以上。
