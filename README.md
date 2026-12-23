# StFix

[English](README.md) | [繁體中文](README_zh-TW.md) | [简体中文](README_zh-CN.md)

LSPosed module. Fixes Speedtest crashes on rooted / modified devices: returns safe default values for telephony queries, blocks binding to the Google ads CustomTabs service, and guards service-connection callbacks against NullPointerException.

## Scope

`org.zwanoo.android.speedtest (Speedtest by Ookla)`

## Install

1. Download the APK from Releases and install it.
2. Enable the module in LSPosed Manager.
3. Tick the scope above.
4. Reboot (or force-stop the scoped app and reopen it).

## Notes

Modern libxposed API module (minApiVersion 101). Tested on Android 12; Speedtest no longer crashes during proxy speed tests.

Requires LSPosed (or a compatible Xposed framework) and Android 8.0+.
