# Local UCI engine (optional)

The app works out of the box with its built-in Kotlin engine. To use a full UCI engine, build it for
Android and drop the shared object here with the exact name the app looks for:

```
app/src/main/jniLibs/arm64-v8a/libstockfish.so
app/src/main/jniLibs/armeabi-v7a/libstockfish.so
app/src/main/jniLibs/x86_64/libstockfish.so
```

The package manager installs these into the app's native library directory, where
`EngineController.localBinary()` finds them. The file must be executable and must speak UCI on
stdin/stdout.

Binaries are gitignored: distribute them with the APK build, never commit them.
