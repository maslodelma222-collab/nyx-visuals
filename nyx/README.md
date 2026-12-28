# Nyx Visuals (Fabric, Minecraft 1.21.4)

Prawy Shift: menu. C (przytrzymaj): zoom. Kod nie byl jeszcze kompilowany ani testowany.

## Budowanie przez GitHub (nic nie instalujesz)
1. Zaloz konto na github.com i nowe repozytorium.
2. Wrzuc cala zawartosc tego folderu, razem z ukrytym folderem .github
   (jesli sie nie wgra: Add file > Create new file, nazwa .github/workflows/build.yml, wklej tresc).
3. Zakladka Actions > build > poczekaj na zielony znaczek > pobierz "nyx-visuals".

## Budowanie na komputerze
Zainstaluj JDK 21 i Gradle 8.12, potem w tym folderze: gradle build
Plik .jar bedzie w build/libs (bez "-sources").

## Instalacja
Zainstaluj Fabric Loader dla 1.21.4, do folderu mods wrzuc Fabric API i nyx-visuals.

Jesli build sie wywali, skopiuj czerwony blad i wyslij do poprawienia.
