# Pack Tree

A small Fabric mod for Minecraft 26.3 that tidies up the resource pack screen: packs with similar
names go into folders you can open and close, like a tree view. Handy when you have many add-ons
for one pack, such as the Fresh Animations extensions. It only changes how the list looks — the
packs and the order the game loads them in stay exactly the same.

*[Po polsku niżej.](#po-polsku)*

<p><img src="src/main/resources/assets/pack-tree/icon.png" width="160" alt="Pack Tree icon"></p>

## How it works

- **A folder only holds packs that already stand next to each other.** If another pack sits between
  two packs of the same group, you get two folders. So reading the tree from top to bottom always
  gives the real order, and moving packs up and down works the same as in vanilla.
- **Packs are grouped by the first word of their name** (`FA+Creepers` and `FA+Spiders` → `FA`),
  and by the rules in `config/pack-tree.json`. A folder is named after what its packs' names have
  in common, or after its rule.
- **Click a folder row to open or close it.** With the keyboard: Enter or Space, ← closes, → opens.
  Folders start closed and remember their state in `config/pack-tree-expanded.json`.
- **A pack you just turned on, turned off or moved stays in sight:** its folder opens by itself.
- **While you type in the search box, folders with matching packs are open.**

## Install

1. Have a Minecraft 26.3 profile with [Fabric Loader](https://fabricmc.net/use/).
2. Download the `.jar` from [Releases](https://github.com/EnderNoch/Pack-Tree/releases) and put it
   in the profile's `mods` folder.
3. Start the game and open Options → Resource Packs.

## Settings

`config/pack-tree.json` is created on the first start and read again whenever it changes, even
with the game running:

```json
{
  "autoGroup": true,
  "minGroupSize": 2,
  "groups": [
    {
      "name": "Fresh Animations",
      "packs": ["FreshAnimations*", "Fresh Animations*", "FA+*"]
    }
  ]
}
```

- **`autoGroup`** — group packs by the first word of their name. Set it to `false` to use only the
  rules below.
- **`minGroupSize`** — the smallest number of packs in a row that makes a folder (at least 2).
- **`groups`** — named folders. Each pattern is matched against the pack's name and its file name;
  `*` is any text, `?` one character, case doesn't matter. A pack goes into the first rule that
  matches it.

## Good to know

- **Fabric API is not needed.** The mod uses only Fabric Loader.
- **It works for data packs too**, since they use the same screen.
- **Client-side only.** Servers don't need it and don't notice it.
- **A future Minecraft update won't crash the game because of it.** If Mojang changes the pack
  screen, the list simply goes back to vanilla until the mod is updated.

## Building

Gradle needs a JDK 17 or newer to start and downloads JDK 25 for the build by itself:

```
./gradlew build
```

The mod ends up in `build/libs/`.

## License

MIT, see [LICENSE](LICENSE).

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.

---

## Po polsku

Mały mod Fabric do Minecrafta 26.3, który porządkuje ekran paczek zasobów: paczki o podobnych
nazwach trafiają do folderów, które można otwierać i zamykać, jak w drzewie. Przydaje się przy
wielu dodatkach do jednej paczki, np. rozszerzeniach Fresh Animations. Zmienia tylko wygląd listy —
paczki i kolejność, w jakiej gra je wczytuje, zostają dokładnie takie same.

- **Folder obejmuje tylko paczki, które już stoją obok siebie.** Gdy między nimi jest inna paczka,
  powstają dwa foldery, więc drzewo czytane od góry do dołu zawsze daje prawdziwą kolejność.
- **Grupowanie po pierwszym słowie nazwy** i według reguł w `config/pack-tree.json` (domyślnie
  reguła „Fresh Animations” dla `FreshAnimations*` i `FA+*`).
- **Kliknięcie w wiersz folderu otwiera go albo zamyka**; z klawiatury Enter lub Spacja, ← zamyka,
  → otwiera. Stan folderów zapisuje się w `config/pack-tree-expanded.json`.
- **Folder z paczką, którą właśnie włączono, wyłączono albo przesunięto, otwiera się sam**, a przy
  wyszukiwaniu otwarte są foldery z pasującymi paczkami.

Instalacja: profil Minecraft 26.3 z [Fabric Loaderem](https://fabricmc.net/use/), plik `.jar` z
[Releases](https://github.com/EnderNoch/Pack-Tree/releases) do folderu `mods`. Fabric API nie jest
potrzebne, mod działa tylko po stronie klienta, a po aktualizacji Minecrafta lista w razie czego
wraca do wyglądu vanilli zamiast wysypać grę.

Licencja MIT. To nie jest oficjalny produkt Minecraft; nie jest zatwierdzony przez Mojang ani
Microsoft ani z nimi powiązany.
