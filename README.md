# AndroidPdfViewer – prikaz PDF dokumentov v Android aplikacijah

**PORA · Dejan Rankić**

Kako lahko uporabnik prebere turistični vodnik, ne da bi zapustil aplikacijo? V tem primeru lahko lista po vodniku *Slovenske Alpe*, poveča podrobnosti in odpre svoj PDF. V aplikaciji [BeenThere](#uporaba-v-aplikaciji-beenthere) isti pregledovalnik prikaže dnevnik uporabnikovih potovanj.

| Vgrajeni vodnik | Povečava druge strani | Neveljavna datoteka |
| :---: | :---: | :---: |
| <img src="docs/reader.png" width="240" alt="Prva stran vodnika s Triglavom"> | <img src="docs/zoom.png" width="240" alt="Povečan prikaz Škrlatice na drugi strani"> | <img src="docs/invalid.png" width="240" alt="Obvestilo o neuspešnem odpiranju PDF-ja"> |

## Zagon in uporaba

Potrebujete Android Studio, JDK 17, Android SDK 37 in telefon ali emulator z Androidom 6.0 (API 23) ali novejšim. Posebna strojna oprema ni potrebna. Za prvi prenos odvisnosti potrebujete internet. Vgrajeni primer deluje brez povezave.

1. Klonirajte repozitorij in v Android Studiu odprite mapo `android-pdf-viewer`.
2. Počakajte na sinhronizacijo Gradle, izberite napravo in zaženite modul **app**. Za namestitev iz terminala lahko uporabite spodnje ukaze.
3. Na prvi strani vodnika povlecite navzgor ali pritisnite desno puščico. Števec se spremeni iz **1 / 3** v **2 / 3**.
4. Z **+** in **−** spremenite povečavo ali uporabite dva prsta. Ob zasuku naprave se ohrani trenutna stran.
5. Z **Odpri PDF** izberite dokument prek sistemskega izbirnika. Če izbiro prekličete, ostane odprt prejšnji dokument. **Primer** znova odpre vodnik na prvi strani.

```sh
git clone https://github.com/dejan-rankic/android-pdf-viewer.git
cd android-pdf-viewer
./gradlew installDebug
```

Za izdelavo APK-ja brez priključene naprave zaženite `./gradlew assembleDebug`. V sistemu Windows uporabite `gradlew.bat`.

### Preizkus napake

Ustvarite novo besedilno datoteko z vsebino `test`, jo poimenujte `Neveljaven.pdf` in prenesite v mapo **Downloads** na emulatorju. Izberite jo z **Odpri PDF**. Končnica ustreza filtru, vsebina pa ni veljaven PDF. Aplikacija prikaže »PDF-ja ni mogoče odpreti« in onemogoči listanje ter povečavo. Z gumbom **Primer** nadaljujete brez ponovnega zagona.

Na emulatorju **Pixel 7 z Androidom 15** sem preveril listanje, povečavo z gumbom, zasuk, odpiranje veljavnega dokumenta, preklic izbire, opisano napako in vrnitev na primer. Zgornji posnetki prikazujejo ta preizkus.

## Zakaj AndroidPdfViewer?

Za prikaz večstranskega vodnika sem potreboval listanje, povečavo in podatek o trenutni strani. [AndroidPdfViewer](https://github.com/mhiew/AndroidPdfViewer) te funkcije združi v komponenti `PDFView`, ki jo lahko vključim v obstoječo postavitev XML. Za izris uporablja PdfiumAndroid. Izbral sem različico razvijalca **mhiew**, ker je na voljo v repozitoriju Maven Central in podpira oba vira dokumentov v tej nalogi.

| Prednosti | Omejitve |
| --- | --- |
| Dokument se odpre neposredno v aplikaciji, zato lahko ob njem prikažem lastne kontrolnike. | Za ustvarjanje in urejanje dokumentov potrebujem druga orodja. |
| Isti pregledovalnik sprejme URI datoteke in bajte dokumenta v pomnilniku. | Pri uporabi `fromBytes` je v pomnilniku tudi celotna vhodna datoteka. |
| Knjižnica upravlja kretnje, izris in predpomnjenje delov strani. | Izvorne knjižnice PDFium povečajo velikost APK-ja. Pri veliki povečavi je treba izrisati nove podrobnosti. |
| Povratni klici omogočajo prikaz napak in spremljanje strani. | Uporabljena izdaja je beta iz leta 2022. Pred produkcijsko uporabo bi preveril vzdrževanje in združljivost s ciljnimi napravami. |

## Kako deluje prikaz

V [app/build.gradle.kts](app/build.gradle.kts) je odvisnost vključena z naslednjo vrstico.

```kotlin
implementation("com.github.mhiew:android-pdf-viewer:3.2.0-beta.3")
```

[Example.kt](app/src/main/java/si/dejanrankic/pdf/Example.kt) z Androidovim [PdfDocument](https://developer.android.com/reference/android/graphics/pdf/PdfDocument) ustvari tri strani in jih zapiše v polje bajtov. [MainActivity.kt](app/src/main/java/si/dejanrankic/pdf/MainActivity.kt) izbere vir in nastavi [PDFView v postavitvi XML](app/src/main/res/layout/reader.xml). Spodaj je skrajšan primer.

```kotlin
val source = if (uri == null) viewer.fromBytes(example()) else viewer.fromUri(uri)
source.defaultPage(start)
    .spacing(10)
    .enableSwipe(true)
    .enableDoubletap(true)
    .onPageChange { index, count ->
        status.text = "${index + 1} / $count"
    }
    .onError { message.text = "PDF-ja ni mogoče odpreti." }
    .load()
```

Indeksi se začnejo z 0, zato prikazani številki strani prištejem 1. V aplikaciji `onError` obravnava neuspešno odpiranje celotnega dokumenta, `onPageError` pa napako pri izrisu posamezne strani. Pri zamenjavi dokumenta `recycle()` sprosti prejšnji prikaz.

## Licenca, uporabniki in vzdrževanje

Podatki so bili preverjeni 21. 12. 2026 in se nanašajo na **mhiew/AndroidPdfViewer**, ki je izpeljanka izvirnega projekta.

| Podatek | Ugotovitev |
| --- | --- |
| Licenca knjižnice | [Apache License 2.0](https://github.com/mhiew/AndroidPdfViewer/blob/master/LICENSE). Dovoljuje uporabo, spreminjanje in distribucijo pod pogoji licence. Pri distribuciji je treba priložiti licenco, ohraniti ustrezna obvestila in označiti spremenjene datoteke. |
| Število uporabnikov | Natančno število aktivnih uporabnikov ni javno objavljeno. V nalogi sta preverjeni dve aplikaciji, demo in BeenThere. [GitHub](https://api.github.com/repos/mhiew/AndroidPdfViewer) beleži 109 zvezdic in 61 razvejitev. To sta kazalnika zanimanja, iz katerih ni mogoče izračunati števila uporabnikov. |
| Razvijalci | [GitHubov seznam sodelujočih](https://api.github.com/repos/mhiew/AndroidPdfViewer/contributors?per_page=100) vsebuje 15 računov, vključno s prispevki iz zgodovine izvirnika. Število trenutno aktivnih vzdrževalcev ni navedeno. |
| Zadnja sprememba | [Zadnji commit na veji master](https://github.com/mhiew/AndroidPdfViewer/commit/45ef4a2e65a084906af98bcb0b2cae5d16592509) je 12. 10. 2022 vključil popravek povezave v README. Predlogi sprememb in prijave napak so na GitHubu. |
| Zadnja izdaja | [Maven Central](https://repo.maven.apache.org/maven2/com/github/mhiew/android-pdf-viewer/maven-metadata.xml) navaja `3.2.0-beta.3` z dne 22. 5. 2022. Dolgo obdobje brez novih izdaj je tveganje pri nadgradnjah Androida. |

## Časovna in prostorska zahtevnost

Spodnja ocena opisuje posamezne korake. Čas izrisa je odvisen tudi od slik, pisav in števila grafičnih elementov na strani.

| Korak | Čas | Dodatni pomnilnik |
| --- | --- | --- |
| Zapis in kopiranje dokumenta velikosti **B** bajtov v polje za `fromBytes` | O(B) za kopiranje | O(B) za bajte dokumenta |
| Obdelava ene že izrisane slike širine **w** in višine **h** | O(w × h) za prehod čez slikovne pike | O(w × h) za sliko |
| Posodobitev števca v `onPageChange` | O(1) za indekse tipa Int | O(1) |
| Priprava vrstic dnevnika za **n** potovanj omejene dolžine | O(n) za prehod po seznamu | O(n) za naložen seznam, dodatno še podatki PDF-ja |

Slika velikosti 1080 × 1600 pri štirih bajtih na slikovno piko zavzame približno **6,6 MiB**. Podvojitev obeh dimenzij zahteva štirikrat toliko pomnilnika za celotno sliko. Pregledovalnik [nalaga dele strani](https://github.com/mhiew/AndroidPdfViewer/blob/master/android-pdf-viewer/src/main/java/com/github/barteksc/pdfviewer/PagesLoader.java), zato dejanska poraba vključuje vidne dele, predpomnilnik in notranje strukture PDFiuma. Primer izračuna ni meritev porabe aplikacije.

## Primeri uporabe

1. **Turizem** – pohodnik brez povezave odpre shranjen vodnik in poveča zemljevid poti.
2. **Izobraževanje** – študent med reševanjem naloge prelista zapiske predavanj.
3. **Spletna trgovina** – kupec v podrobnostih naročila pregleda račun.
4. **Javni prevoz** – potnik na vozovnici poveča kodo za pregled.
5. **Servis na terenu** – tehnik poišče shemo v priročniku naprave.
6. **Kultura** – obiskovalec festivala odpre večstranski program dogodkov.
7. **Osebni dnevnik** – uporabnik pregleda poročilo o potovanjih, sestavljeno iz lokalnih podatkov.

## Uporaba v aplikaciji BeenThere

V [projektu z vaj](https://github.com/3-letnik-UN-2026-2027/2026-2027-pora-pora-my-second-app-dejan-rankic/commit/b531e8d4ce58987b76109f8cc83d6e69cf026157) uporabnik odpre **Moja potovanja**, doda vsaj eno potovanje, izbere vrstni red in pritisne **Dnevnik PDF**. Pri praznem seznamu je gumb onemogočen. Za dostop do kode je morda potrebno dovoljenje v učnem repozitoriju.

`JournalPdf.kt` iz podatkov SQLite pripravi dokument z največ sedmimi potovanji na stran. `JournalFragment.kt` ga prikaže s klicem `PDFView.fromBytes()`. Ob ponovnem odpiranju dnevnika se upoštevajo spremembe seznama in izbrani vrstni red. Dokument ostane v pomnilniku naprave.

Na emulatorju sem dodal osem vzorčnih potovanj. Sedem jih je na prvi strani, osmo je na drugi. Po spremembi razvrščanja je Maribor namesto Ljubljane postal prvi zapis.

<img src="docs/beenthere.png" width="280" alt="Dnevnik BeenThere z Mariborom na prvem mestu in Ljubljano na drugi strani">

## Predstavitev do pet minut

| Čas | Kaj pokažem |
| --- | --- |
| 0:00–0:40 | Zakaj sem izbral knjižnico, katero različico uporabljam in kaj pomeni starost izdaje. |
| 0:40–2:00 | Vodnik, listanje, povečavo, zasuk in odpiranje lastne datoteke. |
| 2:00–2:40 | Neveljaven PDF, obvestilo o napaki in vrnitev na primer. |
| 2:40–3:35 | Izbiro med `fromUri` in `fromBytes`, povratne klice in porabo pomnilnika. |
| 3:35–4:50 | BeenThere, spremembo razvrščanja in prikaz osmih potovanj na dveh straneh. |
