# iMovie

Android movie player. The bundled LibVLC sources retain their license in libvlc/COPYING.LIB. Obtain the OpenInstall SDK from its provider and place the JAR in app/libs before building.

[![Download on APKPure](https://img.shields.io/badge/Android-Download%20on%20APKPure-3DDC84?logo=android&logoColor=white)](https://apkpure.com/p/com.pixmori.imovie)


## Local release signing

To sign release builds, create an ignored keystore.properties in the Android Gradle root (android/ for Flutter projects). Set storeFile, storePassword, keyAlias and keyPassword. Use your own signing key.

Configure MobSDK using your own `IMOVIE_MOB_APP_KEY` and `IMOVIE_MOB_APP_SECRET` environment variables, or the corresponding `imovieMobAppKey` and `imovieMobAppSecret` user Gradle properties.
