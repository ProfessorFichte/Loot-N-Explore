# 🧊 Iron's Spells 'n Spellbooks

Iron's Spells 'n Spellbooks adds scrolls, potions, spells and effects to Loot & Explore on NeoForge.

---

## Requirements
* NeoForge 1.21.1 only, with NeoForge 21.1.221 or newer.
* Iron's Spells 'n Spellbooks 1.21.1-3.15 or newer (tested with 3.16.4).
* Only active when Iron's is installed, `disable_irons_content` in `tweaks.json` is off, and Spell Engine's abilities are not active. Spell Engine takes priority: its abilities are active when Spell Engine is installed and `disable_spell_engine_abilities` is off. Details: [Spell Engine Compat](Spell-Engine-Compat).

---

## 📜 Loot

### Suspicious Bookshelves
* Iron's scrolls, inks, Arcane Essence, Blank Runes and Upgrade Orbs can replace the normal loot of a bookshelf, with a chance.
* Villages, Inns and Outposts: 30 %. Frost Towers and the Stronghold library: 35 %. Monarch's Castle, Monarch's Temple, Glacial Tomb and Woodland Mansion: 40 %.

### Frozen Vaults
* Iron's scrolls, inks, resources and mana potions are added to the vault rewards.
* Outpost: 50 %. Frost Tower: 60 %. Monarch's Castle and Glacial Tomb: 75 %, and they can add a Frost Spikes scroll.
* Ominous vaults of the Frost Tower, Monarch's Castle and Glacial Tomb: 100 %, with the best scrolls and inks.

### Trial Spawners
* Frozen Trial Spawners give a mana potion with a 30 % chance.
* Ominous Frozen Trial Spawners give one with 50 %, and it can be a stronger potion or elixir.

### Frostsiege Loot Bags and Monsters
* Loot Bag III: 50 % for one extra pick. Loot Bag IV: always one extra pick, which can be an elixir or a mana potion.
* General Frozen Magician, General Frozen Ranger, Monarch's Guard and Monarch's Soldier: 35 % for one extra pick.
* Frost Monarch: up to two extra picks, including a Frost Spikes scroll.

### Spell Engine Scrolls
* While Iron's is active, Loot & Explore adds no Spell Engine equipment or scrolls to loot, and Spell Engine scrolls are removed from its own loot tables. A bookshelf that had one always gets an Iron's pick instead.

---

## 🥤 Food & Drinks
With Iron's, these Innkeeper drinks get Iron's effects. They are also available without Spell Power.

| Drink | Iron's effect |
| --- | --- |
| Orange Juice | Casting Speed |
| Sweet Chilli | Mana Regeneration |
| Fruit Icewater | Ice Power |
| Chorus Extract | Ender Power |
| Hot Chilli | Fire Power |
| Holy Water | Holy Power |
| Enchanted Ale | Cooldown Reduction |
| Wizard's Elixir | Spell Power, Casting Speed |
| Merlin's Flask | Spell Power, Casting Speed, +100 Max Mana |
| Crusader's Rest | Holy Power, Attack Damage, Max Health |
| Watermelon Drink, Green Chilli, Mossflower Tea | Nature Power |
| Blueberry Punch | Lightning Power |
| Scarlet Essence | Blood Power, Spell Power (own lore text) |

---

## ❄️ Monarch's Frost Staff
* +20 % Ice Spell Power and +35 % Mana Regeneration.
* The staff's own Loot & Explore ability is only used without Spell Engine and without Iron's.

---

## ✨ Spells
* **Icicle Barrage** (Uncommon, up to level 10, 12 s cooldown): 3 to 6 icicles float around and fly at enemies. Found in normal Iron's scrolls.
* **Frost Spikes** (Rare, up to level 10, 18 s cooldown): a growing X of ice spikes from the ground. Found in Monarch's Castle and Glacial Tomb vaults, ominous vaults and from the Frost Monarch. This is Iron's spell, not the Frost Spikes of the Frost Wizard Book.

---

## 🔢 Frost Scaling
* Frost damage of Loot & Explore abilities and mobs is multiplied by Ice Spell Power and Spell Power.
* Relic attributes map to Iron's schools:

| Relic attribute | Iron's |
| --- | --- |
| Frost | Ice |
| Arcane | Evocation |
| Soul | Blood |
| Water | Nature |
| Generic | Spell Power |
| Haste | Casting Speed |
| Critical Chance | Cooldown Reduction |

---

## 👹 Monsters

| Monster | Ice Spell Power | Iron's spells |
| --- | --- | --- |
| Frozen Magician | 1.0 | Cone of Cold, Ice Block |
| General Frozen Magician | 1.2 | Cone of Cold, Ice Block, Ice Spikes, Ice Tomb (below half health, heals itself, doesn't attack from inside the ice) |
| Frost Monarch | 1.3 | Cone of Cold, Icicle Barrage |

* Their spells never hit allied Loot & Explore mobs.
* They cast between their own attacks. Levels and cooldowns are set per spell in `irons_v1.json`.

---

## ⚙️ Configuration
* `tweaks.json` → `disable_irons_content`: turns all of this off.
* `irons_loot_v1.json`: the loot above, with `rolls` (0 disables an entry) and `replace` for bookshelves.
* `irons_v1.json`: `frost_staff_ice_spell_power`, `frost_staff_mana_regen` and `mob_spells`.
* `effects_v2.json` → `drinks_max_mana_t3_boost` (100): the Max Mana of Merlin's Flask.
* Details for every option: [Configuration](Configuration).
