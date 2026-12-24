# Generic Content: Food, Drinks and Inns

Take a rest, grab a drink and prepare for adventure at an Inn!

---

## Inns
* Inns stand on their own in plains, deserts and badlands.
* Small Inns also appear in villages of every type (plains, desert, savanna, snowy and taiga).
* Inside an Inn you hear the Inn music.
* The chests hold bread, bottles, bowls, emeralds and, if you are lucky, the music disc *Jolly Time*.
* Some Inn bookshelves are suspicious, so bring a brush! See [Suspicious Bookshelves](Generic-Suspicious-Bookshelves).

<div align="center" style="text-align:center">
<img src="https://github.com/ProfessorFichte/Loot-N-Explore/blob/1.21.1/.media/images/generic/lne_inn.png?raw=true" alt="Plains Inn">
</div>

---

## The Innkeeper
* The **Innkeeper Shelf** is the job block of the Innkeeper villager. You find it in Inns.
* **Novice:** buys empty glass bottles, bowls and Empty Beer Mugs for emeralds, and sells bread and cooked meat.
* **Apprentice to Master:** sells a random food or drink of the next tier at every level (tier 0 at Apprentice up to tier 3 at Master).

---

## Food & Drinks
* Food and drinks buff you for a few minutes.
* Buy them from the Innkeeper or find them in Frozen Depths chests. With Spell Engine installed, Inn chests have them too. Details: [Spell Engine Compat](Spell-Engine-Compat).
* They come in 4 tiers. A higher tier lasts longer and gives more.
* Beer-like drinks leave an **Empty Beer Mug** behind. Place it as decoration or sell it to the Innkeeper.
* Bowls of food leave a bowl, all other drinks a glass bottle.

<div align="center" style="text-align:center">
<img src="https://raw.githubusercontent.com/ProfessorFichte/Loot-N-Explore/1.21.1/.media/images/generic/consumables_showcase.png" alt="Food and drinks of Loot & Explore">
</div>

| Tier | Tooltip color | Extra                                             |
| --- | --- |---------------------------------------------------|
| 0 | Blue |                                                   |
| 1 | Purple |                                                   |
| 2 | Yellow |                                                   |
| 3 | Dark red | Heals you to full and gives you absorption hearts |

* The tooltip of every food and drink shows its exact buff and duration.

<div align="center" style="text-align:center">
<img src="https://raw.githubusercontent.com/ProfessorFichte/Loot-N-Explore/1.21.1/.media/images/generic/lne_food_overview.png" alt="Food and drinks">
</div>

### Always Available
* **Tier 0:** Hot Chocolate (attack speed), Potato Soup (attack damage), Sweet Berry Punch (armor toughness)
* **Tier 1:** Beet Rootbeer (max health), Malt Extract (attack damage)
* **Tier 2:** Vital Drink (armor toughness, max health), Espresso (attack speed, movement speed)
* **Tier 3:** Knight's Favourite (attack speed, attack damage, knockback resistance), The Unshakable (knockback resistance, armor toughness, max health)

### 🧩 With Compatibility Mods
* More food and drinks show up when these mods are installed. They are in the Innkeeper trades and loot chests like the others.
* With Iron's Spells 'n Spellbooks, many of these drinks get Iron's effects instead of the Spell Power ones, see [Iron's Spells 'n Spellbooks](Irons-Spells-Compat).

<details>
<summary><b>Show all compatibility food &amp; drinks</b></summary>

| Needs | Items |
| --- | --- |
| **Spell Power** | Orange Juice, Sweet Chilli, Fruit Icewater, Chorus Extract, Hot Chilli, Holy Water, Enchanted Ale, Wizard's Elixir, Merlin's Flask, Crusader's Rest |
| **More RPG Library** + **Spell Power** | Watermelon Drink, Blueberry Punch, Green Chilli, Mossflower Tea, Honey Mead, Cactus Juice, Dettlaff's Blood, Scarlet Essence, Svablod's Brew |
| **Ranged Weapon API** | Apple Juice, Waldmeister, Forrest Spirit, Woodsnake Potion |
| **Critical Strike** | Blackpepper Bread, Inferno Chilli Oil, Grilled Eel Sushi Roll, Phantom Strike Tonic |
| **Witcher** | Beauclair White, Rivian Kriek, Butcher of Blaviken, White Wolf |

</details>

---

## ⚙️ Configuration
* `effects_v2.json`: the buff strength of every food and drink. The values are grouped by buff and tier (for example `drinks_damage_t2_boost`), so one value changes every drink with that buff and tier. Buffs of the compatibility drinks are in `compat_effects`.
* `villages.json`: which village pools get a Small Inn, how often (`weight`) and how many per village (`limit`). Remove an entry to stop Inns in that village type.
* `loot_equipment_v1.json` (Spell Engine only): extra food and drinks in Inn chests.
* Details for every option: [Configuration](Configuration).
