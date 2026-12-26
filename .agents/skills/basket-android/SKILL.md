---
name: basket-android
description: Update or troubleshoot the native Android UI, shared list, history, dictation, administration and connectivity.
---

Read the manifest and docs/ESTADO.md. Locate the affected methods in android/Main.java. Keep the native UI in European Portuguese, with navy and jade colours, accessible descriptions, dp dimensions and sp text.

- Distinguish marking an item as purchased, confirming removal and completing a trip. Show historical items only under Detalhes.
- Keep networking off the UI thread. Check busy, page, login, past, the five-second timer and lifecycle cleanup. Refresh the list on HTTP 409.
- Send no sessions or codes when testing an address. Check ServerAddress.java normalisation, HTTPS, disabled redirects and local cleanup when switching families.
- Preserve the option to forget the administrator code and the voice preference. Require user choice before using an external speech service.
- Build debug. On a device, test rotation, keyboard, small screens, back navigation, reopening, loss of connectivity and the affected flow. Record any untested cases.
