# StFix

[English](README.md) | [繁體中文](README_zh-TW.md) | [简体中文](README_zh-CN.md)

LSPosed 模块。修复 Speedtest 在 root／改机环境下的闪退：电话信息查询返回安全默认值、阻止绑定 Google 广告 CustomTabs 服务、保护服务连接回调不因空指针崩溃。

## 作用域

`org.zwanoo.android.speedtest (Speedtest by Ookla)`

## 安装

1. 从 Releases 下载 APK 并安装。
2. 在 LSPosed 管理器启用模块。
3. 勾选上面的作用域。
4. 重启（或强制停止作用域应用后重开）。

## 说明

新版 libxposed API 模块（minApiVersion 101）。已在 Android 12 实测，代理测速不再闪退。

需要 LSPosed（或兼容的 Xposed 框架）及 Android 8.0 以上。
