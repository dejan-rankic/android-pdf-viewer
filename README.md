# AndroidPdfViewer – prikaz PDF dokumentov v Android aplikacijah

Demonstracijska aplikacija za predmet PORA prikazuje dokumente neposredno v aplikaciji. Uporablja Kotlin in [AndroidPdfViewer 3.2.0-beta.3](https://central.sonatype.com/artifact/com.github.mhiew/android-pdf-viewer), različico projekta, ki jo objavlja mhiew.

## Zagon

Projekt odprite v Android Studiu z JDK 17 in Android SDK 37. Po sinhronizaciji Gradle zaženite modul **app** na emulatorju ali telefonu z Androidom 6.0 ali novejšim. Za izdelavo razhroščevalnega APK-ja v terminalu uporabite `./gradlew assembleDebug`.

## Preizkus

1. Ob zagonu se odpre tristranski primer, ki ga aplikacija ustvari lokalno. Povlecite navzgor in spremljajte številko strani na dnu.
2. Dvakrat se dotaknite strani ali razmaknite prsta za povečavo.
3. Z **Odpri PDF** izberite dokument prek sistemskega izbirnika. Preklic izbire ohrani trenutni dokument.
4. Za preizkus napake izberite besedilno datoteko s končnico .pdf. Ob neuspešnem odpiranju se prikaže obvestilo. Z **Primer** se vrnete na začetni dokument.

[MainActivity.kt](app/src/main/java/si/dejanrankic/pdf/MainActivity.kt) prikaže primer s funkcijo `fromBytes`, izbrano datoteko pa s funkcijo `fromUri`. Ob zasuku zaslona shrani naslov dokumenta in indeks strani.

## Zaslonski posnetki

Na emulatorju Pixel 7 z Androidom 15 sem preizkusil listanje, povečavo, zasuk zaslona, odpiranje lokalnega dokumenta, preklic izbire in vrnitev na primer po napaki.

| Slovenske Alpe | Povečana druga stran | Neveljavna datoteka |
| --- | --- | --- |
| ![Triglav](docs/reader.png) | ![Škrlatica](docs/zoom.png) | ![Napaka pri odpiranju](docs/invalid.png) |

Puščici ob številki strani omogočata listanje. Gumba **−** in **+** spreminjata povečavo. Gumb **Primer** znova odpre prvo stran vgrajenega vodnika.
