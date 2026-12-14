# Remind Me

This repo contains the Android reminder apps and Firebase Functions. Start with [Installation](README.md#installation) and [Build and checks](README.md#build-and-checks). Use JDK 17 and Android SDK 35. From the root use the wrapper for `./gradlew test lintRelease assembleRelease`.

For Functions checks, run `npm ci --prefix functions` then `npm run check --prefix functions` with the Node version in its manifest. Verify calls and notifications with fixtures or test devices. Keep device signing and Firebase credentials in the existing private configuration.
