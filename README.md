# Pack Tree

A small mod for Minecraft 26.4 (Fabric, Quilt, NeoForge and Forge) that tidies up the resource pack
screen: press **Edit Groups**, tick a few packs and confirm, and they go into a folder you can open
and close, like a tree view. Handy when you have many add-ons for one pack, such as the Fresh
Animations extensions. It only changes how the list looks — the packs and the order the game loads
them in stay exactly the same.

*[Po polsku niżej.](#user-content-po-polsku)*

<p><img src="common/src/main/resources/assets/pack-tree/icon.png" width="160" alt="Pack Tree icon"></p>

![The resource pack screen with the Fresh Animations and Small Tweaks folders open and an Extensions folder closed](screenshots/packs.png)

The screenshot is from a clean profile: only this mod and Fabric API, with a few resource packs to group.

## How it works

- **Three buttons sit right of the search box: Edit Groups (the bundle), Expand All and Collapse
  All.**
- **Edit Groups puts a checkbox on every turned-on pack's icon** (the Selected list, where the order
  matters). Tick two or more packs (the checkbox on a folder ticks all of its packs), then press the
  green tick and name the folder. The name starts as what the ticked packs' names have in common.
  The red cross or Esc cancels. The checkbox is on the left, so buttons other mods add at the right
  end of a row, such as Respackopts' settings button, still work.
- **Groups live in the Selected list only.** A pack that is turned off leaves its group, and the
  Available list stays as in vanilla. Before each change the old `config/pack-tree.json` is kept as
  `pack-tree.json.bak`.
- **A group always stays one block.** If its packs end up apart (a pack updated, added or turned
  on in between), the screen pulls them back together where the group's first pack is, outer groups
  first.
- **Moving is done in Edit Groups.** There the right half of a pack's icon holds the up and down arrows,
  and a group's arrows sit left of the feather. Outside editing a click only opens or closes a group;
  the experimental option Move Outside Editing brings the arrows back there too.
- **An updated pack stays in its group.** When the Modrinth App or you swap a pack for a new version,
  its file name changes; the group keeps it by matching the name without the version number.
- **Groups can hold groups.** Tick whole groups (with their checkbox) and press the green tick: they go
  inside the new group, each keeping its own packs, open/closed state and name.
  The number on the right is the packs inside (all levels); a small bundle and a second number
  show how many groups sit directly inside.
- **While editing, a hovered group shows a feather and ×:** the feather renames the group, ×
  removes it (the packs stay where they are). Groups still open and close while editing. Expand
  All and Collapse All are greyed out while there are no groups.
- **The up and down arrows follow the tree.** A pack or a group passes the pack or closed group next
  to it and goes into an open group next to it. From the first row (up) or last row (down) of a
  group it leaves for the top level, passing the rest of the outer group so no group gets split; a
  group left empty is removed. A group's own arrows show while editing, left of the feather. Going
  into a group never changes the real order.
- **A folder only holds packs that already stand next to each other.** If another pack sits between
  two packs of the same folder, you get two folders with the same name. So reading the tree from top
  to bottom always gives the real order, and moving packs works the same as in vanilla.
- **Click a folder row to open or close it.** With the keyboard: Enter or Space, ← closes, → opens.
  Folders remember their state in `config/pack-tree-expanded.json`.
- **A pack you just turned on, turned off or moved stays in sight:** its folder opens by itself.
- **While you type in the search box, folders with matching packs are open.**

## Install

1. Have a Minecraft 26.4 profile with one of these loaders:

   | Loader | Version | Jar |
   | --- | --- | --- |
   | [Fabric Loader](https://fabricmc.net/use/) | 0.20.1 or newer | `pack-tree-fabric-1.1.0.jar` |
   | [Quilt Loader](https://quiltmc.org/install/) | 0.30.2 or newer | `pack-tree-fabric-1.1.0.jar` (Quilt runs Fabric mods) |
   | [NeoForge](https://neoforged.net/) | 26.4.0.34-beta or newer | `pack-tree-neoforge-1.1.0.jar` |
   | [Forge](https://files.minecraftforge.net/) | 26.4-67.0.5 or newer | `pack-tree-forge-1.1.0.jar` |

2. Download the jar for your loader from [Releases](https://github.com/EnderNoch/Pack-Tree/releases)
   and put it in the profile's `mods` folder.
3. Start the game and open Options → Resource Packs.

## Settings

In the game: Mod Menu (Fabric, Quilt) or the mod list (NeoForge, Forge), Pack Tree, the settings
button. **Group Icons**: Stack (the first packs fanned out), Grid (2 × 2) or First Pack; **Icons in
Stack**: 2–5; **Counter**: Packs and Groups, Packs or Off; **Count Packs**: All Levels or Directly
Inside. They are saved in `config/pack-tree.json` too.

Folders are saved in `config/pack-tree.json`, which is read again whenever it changes, even with
the game running. You can also write rules there by hand:

```json
{
  "autoGroup": false,
  "minGroupSize": 2,
  "groups": [
    {
      "name": "Fresh Animations",
      "packs": ["FreshAnimations*"]
    },
    {
      "name": "Extensions",
      "packs": ["FA+*"],
      "parent": "Fresh Animations"
    }
  ]
}
```

- **`groups`** — named folders. Each entry in `packs` is matched against the pack's id, name and file
  name; `*` is any text, `?` one character, case doesn't matter. Edit Groups saves the packs'
  exact ids. A pack goes into the first folder that matches it.
- **`parent`** — the group a group sits in; leave it out for a group at the top.
- **`autoGroup`** — also group packs whose names start with the same word, without a rule. Off by
  default.
- **`minGroupSize`** — the smallest number of packs in a row that makes a folder (at least 2).

## Good to know

- **No library mods are needed.** Fabric API is not needed on Fabric or Quilt; the mod uses only
  the loader itself.
- **On NeoForge and Forge the mod id is `pack_tree`**, because those loaders do not allow `-` in
  mod ids. The config files are the same `config/pack-tree.json` on every loader.
- **It works for data packs too**, since they use the same screen.
- **The buttons are translated into the game's main languages** (about 60, generated by
  `tools/make_lang.py`), with Minecraft's own words where it has them, such as Cancel and Done;
  other languages show English.
- **Client-side only.** Servers don't need it and don't notice it.
- **A future Minecraft update won't crash the game because of it.** If Mojang changes the pack
  screen, the list simply goes back to vanilla until the mod is updated.

## Building

Gradle needs a JDK 17 or newer to start and downloads JDK 25 for the build by itself:

```
./gradlew build
```

One jar per loader ends up in `fabric/build/libs/`, `neoforge/build/libs/` and
`forge/build/libs/`. The layout follows the
[MultiLoader-Template](https://github.com/jaredlll08/MultiLoader-Template): all the code, mixins,
language files and the icon live in `common/`, which is compiled against vanilla Minecraft; each
loader module adds only its metadata and a one-method class that tells the code where the config
folder is (`PackTreePlatform`). `fabric/` uses Fabric Loom, `neoforge/` NeoForge ModDevGradle and
`forge/` ForgeGradle 7. The versions are in `gradle.properties`.

## License

MIT, see [LICENSE](LICENSE).

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.

---

## Po polsku

*[In English above.](#user-content-pack-tree)*

Mały mod do Minecrafta 26.4 (Fabric, Quilt, NeoForge i Forge), który porządkuje ekran paczek
zasobów: klikasz **Edytuj grupy**, zaznaczasz kilka paczek, potwierdzasz i trafiają do folderu,
który można otwierać i zamykać, jak w drzewie. Przydaje się przy wielu dodatkach do jednej paczki,
np. rozszerzeniach Fresh Animations. Zmienia tylko wygląd listy: paczki i kolejność, w jakiej gra
je wczytuje, zostają dokładnie takie same.

<p><img src="common/src/main/resources/assets/pack-tree/icon.png" width="160" alt="Ikona Pack Tree"></p>

![Ekran paczek zasobów z otwartymi folderami Fresh Animations i Drobne poprawki oraz zamkniętym folderem Rozszerzenia](screenshots/packs-pl.png)

Zrzut jest z czystego profilu: tylko ten mod i Fabric API, plus kilka paczek zasobów do pogrupowania.

### Jak to działa

- **Z prawej strony wyszukiwarki są trzy przyciski: Edytuj grupy (woreczek), Rozwiń wszystkie i
  Zwiń wszystkie.**
- **Edytuj grupy stawia pole wyboru na ikonie każdej włączonej paczki** (lista Wybrane, bo tam liczy
  się kolejność). Zaznacz co najmniej dwie paczki (pole wyboru na folderze zaznacza wszystkie jego
  paczki), potem kliknij zielony ptaszek i nazwij folder. Nazwa na start to to, co nazwy
  zaznaczonych paczek mają wspólnego. Czerwony krzyżyk albo Esc anuluje. Pole wyboru jest po lewej,
  więc przyciski, które inne mody dodają na prawym końcu wiersza, np. przycisk ustawień Respackopts,
  dalej działają.
- **Grupy są tylko w liście Wybrane.** Wyłączona paczka wychodzi ze swojej grupy, a lista Dostępne
  zostaje jak w zwykłej grze. Przed każdą zmianą poprzedni `config/pack-tree.json` zostaje zapisany
  jako `pack-tree.json.bak`.
- **Grupa zawsze jest jednym blokiem.** Gdy jej paczki się rozjadą (paczka zaktualizowana, dodana
  albo włączona pomiędzy), ekran zbiera je z powrotem w miejscu pierwszej paczki grupy, najpierw
  grupy zewnętrzne.
- **Przesuwanie jest w Edytuj grupy.** Tam prawa połowa ikony paczki ma strzałki w górę i w dół,
  a strzałki grupy są obok piórka. Poza edycją kliknięcie tylko otwiera i zamyka grupę; opcja
  eksperymentalna Przesuwanie poza edycją przywraca tam strzałki.
- **Zaktualizowana paczka zostaje w swojej grupie.** Gdy Modrinth App albo Ty podmienicie paczkę na
  nową wersję, zmienia się nazwa pliku; grupa rozpoznaje ją po nazwie bez numeru wersji.
- **Grupy mogą być w grupach.** Zaznacz całe grupy (ich polem wyboru) i kliknij zielony ptaszek:
  trafią do nowej grupy, każda ze swoimi paczkami, stanem otwarcia i nazwą. Liczba po prawej to
  paczki w środku (na wszystkich poziomach); mały woreczek z drugą liczbą pokazuje, ile grup jest
  bezpośrednio w środku.
- **W trakcie edycji grupa pod kursorem pokazuje piórko i ×:** piórko zmienia nazwę grupy, × ją
  usuwa (paczki zostają na swoich miejscach). Grupy dalej się otwierają i zamykają w trakcie edycji.
  Rozwiń wszystkie i Zwiń wszystkie są szare, dopóki nie ma żadnej grupy.
- **Strzałki w górę i w dół działają po drzewie.** Paczka albo grupa przeskakuje sąsiednią paczkę
  albo zamkniętą grupę i wchodzi do sąsiedniej otwartej grupy. Z pierwszego wiersza grupy (w górę)
  albo ostatniego (w dół) wychodzi na najwyższy poziom, mijając resztę zewnętrznej grupy, żeby żadna
  grupa się nie rozdzieliła; grupa, która zostanie pusta, znika. Grupa ma swoje strzałki w trybie
  edycji, obok piórka. Wejście do grupy nigdy nie zmienia prawdziwej kolejności.
- **Folder obejmuje tylko paczki, które już stoją obok siebie.** Gdy między dwiema paczkami tego
  samego folderu stoi inna paczka, powstają dwa foldery o tej samej nazwie. Dzięki temu drzewo
  czytane od góry do dołu zawsze daje prawdziwą kolejność, a przesuwanie paczek działa tak samo jak
  w zwykłej grze.
- **Kliknięcie w wiersz folderu otwiera go albo zamyka.** Z klawiatury: Enter albo Spacja, ←
  zamyka, → otwiera. Foldery pamiętają swój stan w `config/pack-tree-expanded.json`.
- **Paczka, którą właśnie włączono, wyłączono albo przesunięto, zostaje na widoku:** jej folder
  otwiera się sam.
- **Gdy piszesz w wyszukiwarce, foldery z pasującymi paczkami są otwarte.**

### Instalacja

1. Przygotuj profil Minecraft 26.4 z jednym z tych loaderów:

   | Loader | Wersja | Plik jar |
   | --- | --- | --- |
   | [Fabric Loader](https://fabricmc.net/use/) | 0.20.1 lub nowsza | `pack-tree-fabric-1.1.0.jar` |
   | [Quilt Loader](https://quiltmc.org/install/) | 0.30.2 lub nowsza | `pack-tree-fabric-1.1.0.jar` (Quilt uruchamia mody Fabric) |
   | [NeoForge](https://neoforged.net/) | 26.4.0.34-beta lub nowsza | `pack-tree-neoforge-1.1.0.jar` |
   | [Forge](https://files.minecraftforge.net/) | 26.4-67.0.5 lub nowsza | `pack-tree-forge-1.1.0.jar` |

2. Pobierz plik jar dla swojego loadera z [Releases](https://github.com/EnderNoch/Pack-Tree/releases)
   i wrzuć go do folderu `mods` profilu.
3. Uruchom grę i otwórz Opcje → Paczki zasobów.

### Ustawienia

W grze: Mod Menu (Fabric, Quilt) albo lista modów (NeoForge, Forge), Pack Tree, przycisk ustawień.
**Ikony grup**: Stos (pierwsze paczki rozłożone wachlarzem), Siatka (2 × 2) albo Pierwsza paczka;
**Ikony w stosie**: 2–5; **Licznik**: Paczki i grupy, Paczki albo Wył.; **Liczenie paczek**:
Wszystkie poziomy albo Tylko bezpośrednio. One też zapisują się w `config/pack-tree.json`.

Foldery zapisują się w `config/pack-tree.json`, który jest czytany od nowa przy każdej zmianie,
nawet przy włączonej grze. Można tam też ręcznie pisać reguły:

```json
{
  "autoGroup": false,
  "minGroupSize": 2,
  "groups": [
    {
      "name": "Fresh Animations",
      "packs": ["FreshAnimations*"]
    },
    {
      "name": "Extensions",
      "packs": ["FA+*"],
      "parent": "Fresh Animations"
    }
  ]
}
```

- **`groups`**: nazwane foldery. Każdy wpis w `packs` jest porównywany z id paczki, jej nazwą i
  nazwą pliku; `*` to dowolny tekst, `?` jeden znak, wielkość liter nie ma znaczenia. Edytuj grupy
  zapisuje dokładne id paczek. Paczka trafia do pierwszego folderu, który do niej pasuje.
- **`parent`**: grupa, w której stoi dana grupa; pomiń to pole dla grupy na najwyższym poziomie.
- **`autoGroup`**: grupuje też paczki, których nazwy zaczynają się od tego samego słowa, bez
  reguły. Domyślnie wyłączone.
- **`minGroupSize`**: najmniejsza liczba paczek obok siebie, z której powstaje folder (co najmniej 2).

### Dobrze wiedzieć

- **Nie są potrzebne żadne mody-biblioteki.** Fabric API nie jest potrzebne ani na Fabricu, ani na
  Quilcie; mod używa tylko samego loadera.
- **Na NeoForge i Forge id moda to `pack_tree`**, bo te loadery nie pozwalają na `-` w id moda.
  Pliki ustawień to na każdym loaderze ten sam `config/pack-tree.json`.
- **Działa też dla paczek danych**, bo mają ten sam ekran.
- **Przyciski są przetłumaczone na główne języki gry** (ok. 60, generowane przez
  `tools/make_lang.py`), ze słowami samego Minecrafta tam, gdzie je ma, np. Anuluj i Gotowe;
  pozostałe języki pokazują angielski.
- **Tylko po stronie klienta.** Serwery go nie potrzebują i go nie zauważają.
- **Przyszła aktualizacja Minecrafta nie wysypie przez niego gry.** Jeśli Mojang zmieni ekran
  paczek, lista po prostu wraca do wyglądu vanilli, dopóki mod nie dostanie aktualizacji.

### Budowanie

Gradle potrzebuje do startu JDK 17 albo nowszego, a JDK 25 do budowania pobiera sam:

```
./gradlew build
```

Po jednym pliku jar na loader ląduje w `fabric/build/libs/`, `neoforge/build/libs/` i
`forge/build/libs/`. Układ jest jak w
[MultiLoader-Template](https://github.com/jaredlll08/MultiLoader-Template): cały kod, mixiny, pliki
językowe i ikona są w `common/`, kompilowanym na zwykłym Minecrafcie; każdy moduł loadera dokłada
tylko swoje metadane i klasę z jedną metodą, która mówi kodowi, gdzie jest folder ustawień
(`PackTreePlatform`). `fabric/` używa Fabric Loom, `neoforge/` NeoForge ModDevGradle, a `forge/`
ForgeGradle 7. Wersje są w `gradle.properties`.

### Licencja

MIT, zobacz [LICENSE](LICENSE).

To nie jest oficjalny produkt Minecraft. Nie jest zatwierdzony przez Mojang ani Microsoft ani z
nimi powiązany.
