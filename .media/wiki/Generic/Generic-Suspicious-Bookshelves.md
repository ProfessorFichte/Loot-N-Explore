# Generic Content: Suspicious Bookshelves

Brush the dust off these bookshelves to find powerful loot!
<div align="center" style="text-align:center">
<img src="https://raw.githubusercontent.com/ProfessorFichte/Loot-N-Explore/1.21.1/.media/images/generic/suspicious_bookshelf.png" alt="Suspicious Bookshelf">
</div>

---

## What Are Suspicious Bookshelves?
* Suspicious Bookshelves are hidden in Minecraft's structures, such as the Woodland Mansion and the Stronghold library.
* Brush them like suspicious sand to get the loot hidden behind the books.
* They look like normal bookshelves, so look closely and bring a brush!

<div align="center" style="text-align:center">
<img src="https://raw.githubusercontent.com/ProfessorFichte/Loot-N-Explore/1.21.1/.media/images/generic/sus_bookshelf_showcase.png" alt="Suspicious Bookshelves in a library">
</div>

---

## Where to Find Them

| Structure | Chance per bookshelf | Max per room or building |
| --- | --- | --- |
| Stronghold library | 3% | 4 |
| Woodland mansion | 5% | 2 |
| Snowy village | 15% | 3 |
| Desert village | 15% | 3 |
| Plains, savanna and taiga village | 15% | 3 |

* Inns and the structures of the Frozen Depths also have Suspicious Bookshelves with their own loot.

---

## Loot

| Structure | What you can find |
| --- | --- |
| Stronghold library | Strong enchanted books, sometimes a book with Mending, high tier spell scrolls |
| Woodland mansion | Totem of Undying, enchanted books, high tier spell scrolls |
| Snowy village | Enchanted books, an explorer map to a Frost Tower, spell scrolls |
| Desert village | Enchanted books, an explorer map to a Desert Pyramid, spell scrolls |
| Plains, savanna and taiga village | Enchanted books, an explorer map to a Pillager Outpost, spell scrolls |
| Inn | Books, paper, book and quill, enchanted books, an explorer map to a Pillager Outpost |

* Plain books drop from every Suspicious Bookshelf.
* Spell Engine scrolls only drop with Spell Engine installed. With Iron's Spells 'n Spellbooks, Iron's scrolls, inks and essences can replace the loot here, see [Iron's Spells 'n Spellbooks](Irons-Spells-Compat). Details: [Spell Engine Compat](Spell-Engine-Compat).

---

## ⚙️ Configuration
* There is no config file for them. They are placed with More RPG Library structure block modifiers, so a datapack can change them:
  * `data/loot_n_explore/mrpg_lib/structure_block_modifier/*.json`: which structures, the chance per bookshelf and the maximum per room or building.
  * `data/loot_n_explore/loot_table/archaeology/*.json`: the loot, including the spell scrolls.
