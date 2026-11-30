@echo off
rem Offline-friendly wrapper: use the Gradle cached in D:\devtools. AGENTS.md toolchain.
if not defined JAVA_HOME set "JAVA_HOME=D:\devtools\jdk21"
if not defined ANDROID_HOME set "ANDROID_HOME=D:\devtools\android-sdk"
if not defined GRADLE_USER_HOME set "GRADLE_USER_HOME=D:\devtools\gradle-home"
set "CLIPDECK_GRADLE=D:\devtools\gradle-home\wrapper\dists\gradle-9.4.1-bin\arn2x92ynaizyzdaamcbpbhtj\gradle-9.4.1\bin\gradle.bat"
"%CLIPDECK_GRADLE%" %*
