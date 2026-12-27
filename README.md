# Livella

Livella a bolla digitale per Android 6.0 e versioni successive. Appoggia il telefono sulla superficie da misurare per leggere la pendenza totale e quella sui due assi. La bolla si sposta verso il lato più alto e l’app indica «In piano» sotto 0,5°.

- [Sito Whiteware Lab](https://whiteware-lab.github.io/livella/)
- [Ultimo APK ufficiale](https://github.com/Whiteware-Lab/Livella/releases/latest)

## Sviluppo

Apri il progetto in Android Studio con JDK 17 e Android SDK 36, oppure esegui `./gradlew :app:lintDebug :app:assembleDebug` (`gradlew.bat` su Windows). L’APK di sviluppo usa il suffisso `.debug`.

## Rilascio

1. Aggiorna `livellaVersionName` con una versione `X.Y.Z` e incrementa `livellaVersionCode` in [gradle.properties](gradle.properties).
2. Pubblica il commit e un tag corrispondente, ad esempio `v1.0.0`.
3. La pipeline esegue lint, compila e verifica l’APK firmato e pubblica su GitHub l’APK, il suo SHA-256 e `livella-update.json`.

Per riprovare la pubblicazione di un tag esistente, avvia il workflow Android da `main` e indica il tag nel campo `tag`.

I segreti del repository `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` e `ANDROID_KEY_PASSWORD` configurano la firma. Mantieni la stessa chiave per gli aggiornamenti Android.

All’avvio la versione ufficiale legge `livella-update.json` dall’ultima release stabile con una richiesta in background. Quando trova un codice versione più alto, propone all’utente di aprire la pagina di download. La misura resta disponibile offline.
