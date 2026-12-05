# Android prototype

This is the first native Android shell for the CoC_Bot repository.

- Native Kotlin app; it does not package or execute the desktop Python bot.
- Shows whether its own Accessibility Service is enabled.
- The service currently performs no game interaction.
- Screen capture, game-specific recognition, and any automation are not implemented.
- The original desktop project depends on emulator/ADB and desktop libraries; those parts need separate Android-native replacements.

Build: GitHub Actions workflow `.github/workflows/android-apk.yml`.
