# Gradle 8.9 Wrapper Provenance

## Pinned release

- Gradle version: `8.9`
- Distribution: official binary ZIP, `gradle-8.9-bin.zip`
- Distribution URL: `https://services.gradle.org/distributions/gradle-8.9-bin.zip`
- Official distribution SHA-256: `d725d707bfabd4dfdc958c624003b3c80accc03f7037b5122c4b1d0ef15cecab`
- Official wrapper JAR SHA-256: `498495120a03b9a6ab5d155f5de3c8f0d986a449153702fb80fc80e134484f17`

Both checksums were read from Gradle's published release checksum register:
https://gradle.org/release-checksums/

## Wrapper JAR provenance

The committed `gradle/wrapper/gradle-wrapper.jar` was retrieved from the Gradle
project's `v8.9.0` source tag at
https://github.com/gradle/gradle/blob/v8.9.0/gradle/wrapper/gradle-wrapper.jar
and its bytes were SHA-256 hashed before commit. The computed digest exactly
matches Gradle's published 8.9 Wrapper JAR checksum above. The matching digest
is also recorded in `gradle/wrapper/gradle-wrapper.jar.sha256`.

The launcher scripts `gradlew` and `gradlew.bat` were retrieved from the same
Gradle `v8.9.0` tag. They are the upstream generated launchers, not locally
handwritten substitutes.

## Runtime verification still required

This provenance check establishes the identity of the wrapper JAR and pins the
distribution checksum. It does not establish that the Android project builds.
The first clean-run verification must execute `./gradlew --version` (or
`gradlew.bat --version`) and then the unit-test, lint, and APK tasks against
the exact repository commit. The wrapper will validate the downloaded Gradle
distribution against `distributionSha256Sum`.

## Source references

- Gradle 8.9 release checksums: https://gradle.org/release-checksums/
- Gradle Wrapper security guidance: https://docs.gradle.org/current/userguide/securing_build_tool.html
- Gradle 8.9 upstream wrapper JAR: https://github.com/gradle/gradle/blob/v8.9.0/gradle/wrapper/gradle-wrapper.jar
- Gradle 8.9 upstream POSIX launcher: https://github.com/gradle/gradle/blob/v8.9.0/gradlew
- Gradle 8.9 upstream Windows launcher: https://github.com/gradle/gradle/blob/v8.9.0/gradlew.bat
