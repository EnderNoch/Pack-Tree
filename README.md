# Pack Tree

A small mod for Minecraft 26.3 (Fabric, Quilt, NeoForge and Forge) that tidies up the resource pack
screen: press **Edit Groups**, tick a few packs and confirm, and they go into a folder you can open
and close, like a tree view. Handy when you have many add-ons for one pack, such as the Fresh
Animations extensions. It only changes how the list looks — the packs and the order the game loads
them in stay exactly the same.

*[Po polsku niżej.](#po-polsku)*

<p><img src="common/src/main/resources/assets/pack-tree/icon.png" width="160" alt="Pack Tree icon"></p>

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
- **Groups can hold groups.** Tick whole groups (with their checkbox) and press the green tick: they go
  inside the new group, each keeping its own packs, open/closed state and name.
  The number on the right is the packs inside (all levels); a small bundle and a second number
  show how many groups sit directly inside.
- **While editing, a hovered group shows a feather and ×:** the feather renames the group, ×
  removes it (the packs stay where they are). Groups still open and close while editing. Expand
  All and Collapse All are greyed out while there are no groups.
- **The up and down arrows follow the tree.** A pack or a group passes the pack or closed group
  next to it and goes into an open group next to it. From the first row (up) or last row (down) of a
  group it leaves for the top level, passing the rest of the outer group so no group gets split; a
  group left empty is removed. Hover a group's icon for its own arrows. Going into a group never
  changes the real order.
- **A folder only holds packs that already stand next to each other.** If another pack sits between
  two packs of the same folder, you get two folders with the same name. So reading the tree from top
  to bottom always gives the real order, and moving packs works the same as in vanilla.
- **Click a folder row to open or close it.** With the keyboard: Enter or Space, ← closes, → opens.
  Folders remember their state in `config/pack-tree-expanded.json`.
- **A pack you just turned on, turned off or moved stays in sight:** its folder opens by itself.
- **While you type in the search box, folders with matching packs are open.**

## Install

1. Have a Minecraft 26.3 profile with one of these loaders:

   | Loader | Version | Jar |
   | --- | --- | --- |
   | [Fabric Loader](https://fabricmc.net/use/) | 0.19.5 or newer | `pack-tree-fabric-1.0.0.jar` |
   | [Quilt Loader](https://quiltmc.org/install/) | 0.30.2 or newer | `pack-tree-fabric-1.0.0.jar` (Quilt runs Fabric mods) |
   | [NeoForge](https://neoforged.net/) | 26.3.0.118 or newer | `pack-tree-neoforge-1.0.0.jar` |
   | [Forge](https://files.minecraftforge.net/) | 26.3-66.1.9 or newer | `pack-tree-forge-1.0.0.jar` |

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

Mały mod do Minecrafta 26.3 (Fabric, Quilt, NeoForge i Forge), który porządkuje ekran paczek
zasobów: klikasz **Edytuj grupy**, zaznaczasz kilka paczek, potwierdzasz i trafiają do folderu,
który można otwierać i zamykać, jak w drzewie. Przydaje się przy wielu dodatkach do jednej paczki,
np. rozszerzeniach Fresh Animations. Zmienia tylko wygląd listy — paczki i kolejność, w jakiej gra
je wczytuje, zostają dokładnie takie same.

- **Obok wyszukiwarki są trzy przyciski: Edytuj grupy (woreczek), Rozwiń wszystkie i Zwiń wszystkie.**
- **Edytuj grupy pokazuje ptaszki na ikonach włączonych paczek** (lista Wybrane, bo tam liczy się
  kolejność). Zaznacz co najmniej dwie paczki (ptaszek na folderze zaznacza wszystkie jego paczki),
  potem zielony ptaszek u góry i nazwa folderu. Czerwony krzyżyk albo Esc anuluje. Ptaszek jest po
  lewej, więc przyciski innych modów z prawej strony wiersza (np. ustawienia Respackopts) dalej
  działają.
- **Grupy są tylko w liście Wybrane.** Wyłączona paczka wychodzi ze swojej grupy, a lista Dostępne
  wygląda jak w zwykłej grze. Przed każdą zmianą poprzedni `config/pack-tree.json` zostaje jako
  `pack-tree.json.bak`.
- **Ustawienia** (Mod Menu albo lista modów → Pack Tree → przycisk ustawień): ikony grup (stos, siatka 2 × 2
  albo pierwsza paczka), liczba ikon w stosie (2–5), licznik (paczki i grupy, same paczki albo wyłączony)
  i liczenie paczek (wszystkie poziomy albo tylko bezpośrednio).
- **Grupy mogą być w grupach.** Zaznacz całe grupy (ich ptaszkiem) i kliknij zielony ptaszek: trafią do
  nowej grupy, każda ze swoimi paczkami, stanem i nazwą.
  Liczba po prawej to paczki w środku (na wszystkich poziomach), a mały woreczek z drugą liczbą
  pokazuje, ile grup jest bezpośrednio w środku.
- **W edycji grupa po najechaniu pokazuje piórko i ×:** piórko zmienia nazwę grupy, × ją
  usuwa (paczki zostają na miejscu). Grupy dalej się zwijają i rozwijają podczas edycji. Rozwiń
  i Zwiń wszystkie są szare, dopóki nie ma żadnej grupy.
- **Strzałki w górę i w dół działają po drzewie.** Paczka albo grupa przeskakuje sąsiednią paczkę
  albo zamkniętą grupę i wchodzi do sąsiedniej otwartej grupy. Z pierwszego (w górę) albo ostatniego
  (w dół) miejsca w grupie wychodzi na sam wierzch, bez grupy, omijając resztę zewnętrznej grupy;
  grupa, która zostanie pusta, znika. Grupa ma swoje strzałki na ikonie po najechaniu. Wejście do
  grupy nigdy nie zmienia prawdziwej kolejności.
- **Folder obejmuje tylko paczki, które już stoją obok siebie.** Gdy między nimi jest inna paczka,
  powstają dwa foldery o tej samej nazwie, więc drzewo czytane od góry zawsze daje prawdziwą kolejność.
- **Kliknięcie w wiersz folderu otwiera go albo zamyka**; z klawiatury Enter lub Spacja, ← zamyka,
  → otwiera. Foldery zapisują się w `config/pack-tree.json`, ich stan w `config/pack-tree-expanded.json`.
- **Przyciski są przetłumaczone na główne języki gry** (ok. 60), ze słowami samego Minecrafta tam,
  gdzie je ma (np. Anuluj, Gotowe); pozostałe języki pokazują angielski.
- **Folder z paczką, którą właśnie włączono, wyłączono albo przesunięto, otwiera się sam**, a przy
  wyszukiwaniu otwarte są foldery z pasującymi paczkami.

Instalacja: profil Minecraft 26.3 z Fabric Loaderem (0.19.5+), Quilt Loaderem (0.30.2+), NeoForge
(26.3.0.118+) albo Forge (26.3-66.1.9+), plik `.jar` dla swojego loadera z
[Releases](https://github.com/EnderNoch/Pack-Tree/releases) do folderu `mods` (Quilt bierze jar
Fabrica). Fabric API nie jest potrzebne, mod działa tylko po stronie klienta, a po aktualizacji Minecrafta lista w razie czego
wraca do wyglądu vanilli zamiast wysypać grę.

Licencja MIT. To nie jest oficjalny produkt Minecraft; nie jest zatwierdzony przez Mojang ani
Microsoft ani z nimi powiązany.
