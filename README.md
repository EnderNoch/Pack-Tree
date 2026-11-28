# Pack Tree

A small Fabric mod for Minecraft 26.3 that tidies up the resource pack screen: press **New group**,
tick a few packs and confirm, and they go into a folder you can open and close, like a tree view.
Handy when you have many add-ons for one pack, such as the Fresh Animations extensions. It only
changes how the list looks — the packs and the order the game loads them in stay exactly the same.

*[Po polsku niżej.](#po-polsku)*

<p><img src="src/main/resources/assets/pack-tree/icon.png" width="160" alt="Pack Tree icon"></p>

## How it works

- **Three buttons sit right of the search box: New group, Open all folders and Close all folders.**
- **New group puts a checkbox on every pack's icon.** Tick two or more packs in one list (the
  checkbox on a folder ticks all of its packs), then press the green tick and name the folder. The
  name starts as what the ticked packs' names have in common. The red cross or Esc cancels. The
  checkbox is on the left, so buttons other mods add at the right end of a row, such as
  Respackopts' settings button, still work.
- **Hover a folder and click × at its right end to remove it.** The packs stay where they are.
- **A folder only holds packs that already stand next to each other.** If another pack sits between
  two packs of the same folder, you get two folders with the same name. So reading the tree from top
  to bottom always gives the real order, and moving packs works the same as in vanilla.
- **Click a folder row to open or close it.** With the keyboard: Enter or Space, ← closes, → opens.
  Folders remember their state in `config/pack-tree-expanded.json`.
- **A pack you just turned on, turned off or moved stays in sight:** its folder opens by itself.
- **While you type in the search box, folders with matching packs are open.**

## Install

1. Have a Minecraft 26.3 profile with [Fabric Loader](https://fabricmc.net/use/).
2. Download the `.jar` from [Releases](https://github.com/EnderNoch/Pack-Tree/releases) and put it
   in the profile's `mods` folder.
3. Start the game and open Options → Resource Packs.

## Settings

Folders are saved in `config/pack-tree.json`, which is read again whenever it changes, even with
the game running. You can also write rules there by hand:

```json
{
  "autoGroup": false,
  "minGroupSize": 2,
  "groups": [
    {
      "name": "Fresh Animations",
      "packs": ["FreshAnimations*", "FA+*"]
    }
  ]
}
```

- **`groups`** — named folders. Each entry in `packs` is matched against the pack's id, name and file
  name; `*` is any text, `?` one character, case doesn't matter. New group saves the packs'
  exact ids. A pack goes into the first folder that matches it.
- **`autoGroup`** — also group packs whose names start with the same word, without a rule. Off by
  default.
- **`minGroupSize`** — the smallest number of packs in a row that makes a folder (at least 2).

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

Mały mod Fabric do Minecrafta 26.3, który porządkuje ekran paczek zasobów: klikasz **Nowa grupa**,
zaznaczasz kilka paczek, potwierdzasz i trafiają do folderu, który można otwierać i zamykać, jak w
drzewie. Przydaje się przy wielu dodatkach do jednej paczki, np. rozszerzeniach Fresh Animations.
Zmienia tylko wygląd listy — paczki i kolejność, w jakiej gra je wczytuje, zostają dokładnie takie
same.

- **Obok wyszukiwarki są trzy przyciski: Nowa grupa, Rozwiń wszystkie i Zwiń wszystkie.**
- **Nowa grupa pokazuje ptaszki na ikonach paczek.** Zaznacz co najmniej dwie paczki w jednej liście
  (ptaszek na folderze zaznacza wszystkie jego paczki), potem zielony ptaszek u góry i nazwa folderu.
  Czerwony krzyżyk albo Esc anuluje. Ptaszek jest po lewej, więc przyciski innych modów z prawej
  strony wiersza (np. ustawienia Respackopts) dalej działają.
- **× po prawej stronie folderu (po najechaniu) usuwa folder**, paczki zostają na miejscu.
- **Folder obejmuje tylko paczki, które już stoją obok siebie.** Gdy między nimi jest inna paczka,
  powstają dwa foldery o tej samej nazwie, więc drzewo czytane od góry zawsze daje prawdziwą kolejność.
- **Kliknięcie w wiersz folderu otwiera go albo zamyka**; z klawiatury Enter lub Spacja, ← zamyka,
  → otwiera. Foldery zapisują się w `config/pack-tree.json`, ich stan w `config/pack-tree-expanded.json`.
- **Folder z paczką, którą właśnie włączono, wyłączono albo przesunięto, otwiera się sam**, a przy
  wyszukiwaniu otwarte są foldery z pasującymi paczkami.

Instalacja: profil Minecraft 26.3 z [Fabric Loaderem](https://fabricmc.net/use/), plik `.jar` z
[Releases](https://github.com/EnderNoch/Pack-Tree/releases) do folderu `mods`. Fabric API nie jest
potrzebne, mod działa tylko po stronie klienta, a po aktualizacji Minecrafta lista w razie czego
wraca do wyglądu vanilli zamiast wysypać grę.

Licencja MIT. To nie jest oficjalny produkt Minecraft; nie jest zatwierdzony przez Mojang ani
Microsoft ani z nimi powiązany.
