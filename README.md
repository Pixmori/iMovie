# iMovie

An Android movie player built with Kotlin, Jetpack Compose, and LibVLC.

## Build the debug APK

Use JDK 11 and the Android SDK with platform 31 installed.

```sh
./gradlew :app:assembleDebug
```

On Windows, use `gradlew.bat :app:assembleDebug`. The project also uses the Maven repositories listed in `settings.gradle`.

The OpenInstall SDK is optional. To enable invite attribution, obtain it from OpenInstall and place an `OpenInstall_*.jar` in `app/libs/`. SMS sign-in is disabled in a build without MobSDK credentials. To enable it, provide your own `IMOVIE_MOB_APP_KEY` and `IMOVIE_MOB_APP_SECRET` as environment variables, or set `imovieMobAppKey` and `imovieMobAppSecret` in your user Gradle properties.

For a signed release, create an ignored `keystore.properties` in the project root with your own `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`.

## License

Pixmori-owned source code is available under the [MIT License](LICENSE). Third-party code, dependencies, and media assets retain their original terms. The bundled LibVLC sources retain their [own license](libvlc/COPYING.LIB).
