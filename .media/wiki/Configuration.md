# ⚙️ Configuration

Change Loot & Explore to fit your world or modpack.

---

## 📂 How It Works
* All files are in `config/loot_n_explore/`. The Frozen Depths files are in `config/loot_n_explore/frozen_depths/`.
* The files are created on the first start. Missing options are added back on every start, so you can delete a file to reset it.
* Restart the game or server after changing a file.
* Times are in ticks: 20 ticks are 1 second.
* Some files only exist when the matching mod is installed (marked below).

---

## 🔧 General

### `tweaks.json`
Switches to turn whole features off.

| Option | What it does |
| --- | --- |
| `disable_relic_attributes` | Relics give no attribute bonuses |
| `disable_relic_abilities` | Relics have no abilities |
| `disable_weapon_abilities` | Boss weapons have no abilities |
| `disable_spell_engine_abilities` | Relics and weapons use the Loot & Explore abilities even with Spell Engine installed, and mobs don't cast spells |
| `disable_mob_spell_casting` | Frozen Depths mobs don't cast Spell Engine spells |
| `disable_irons_content` | No Iron's Spells 'n Spellbooks content (NeoForge), even when Iron's is installed |
| `disable_mob_better_combat` | Frozen Depths mobs don't use Better Combat attacks |
| `disable_mob_combat_roll` | Frozen Depths mobs don't roll |
| `disable_custom_mod_music` | No Inn, structure or boss music |
| `disable_entity_hud_text` | No on-screen text from bosses, Generals and the Eternal Frostsiege |

### `client_v1.json` (client only)
* `hud_text_height`: how high the on-screen text of bosses, Generals and the Eternal Frostsiege is shown.

### `villages.json`
* Adds the Small Inns to village pools. Every entry names a village pool (`pool`), the Inn (`id`), how often it is picked (`weight`) and how many can be in one village (`limit`).
* Remove an entry to stop Inns in that village type.

---

## Food & Drinks

### `effects_v2.json`
* The buff strength of all food and drinks.
* Values are grouped by buff and tier, for example `drinks_damage_t2_boost` is the attack damage of all tier 2 drinks. Percent buffs are written as decimals (`0.1` is 10%).
* `compat_effects`: buffs of the drinks that need other mods. Each one lists its attributes, so you can change or replace them.
* `curse_effects`: the attributes of the Frozen Depths curses.

---

## Relics

### `relics_v2.json`
* The attribute bonuses of every Relic. Each Relic has a list of `attribute`, `amount` and `operation`.
* `operation` is `ADD_VALUE` (flat), `ADD_MULTIPLIED_BASE` or `ADD_MULTIPLIED_TOTAL` (percent, `0.05` is 5%).
* You can add any attribute, also from other mods. Attributes of mods that are not installed are skipped.

### `relic_abilities_v2.json`
* One entry per Relic: `enabled` turns the ability on or off, `values` holds its numbers (cooldown, damage, chance, radius, stacks and so on).
* Only used when the Relics don't use Spell Engine spells.

### `relic_loot_v1.json`
* Where Relics drop. Every entry is a loot table, with `rolls` (`1.0` is one Relic every time, `0.4` is a 40% chance, `2.0` is two) and the `items` that can drop (with `weight`).
* Add an entry to make a Relic drop from any other loot table, also from other mods.

---

## Weapons

### `weapon_abilities_v2.json`
* `ready_particles` / `ready_sound`: the particles and sound when a weapon ability is ready again.
* `abilities`: one entry per boss and weapon type (for example `wither.melee`). `enabled` turns it on or off, `values` holds chance, cooldown, damage and size.
* `frozen_weapons`: freezing on hit of the Frost Haunt's Axe, Guard's Frost Lance and Frozen Bow.
* `monarchs_frost_staff`: cooldown, damage and freezing of the staff icicle.

### `equipment_v1.json` (Spell Engine)
* Override the attributes of Loot & Explore weapons and armor. Empty by default, so the built-in values are used.

---

## Extra Loot (Spell Engine)
Details: [Spell Engine Compat](Spell-Engine-Compat).

### `loot_equipment_v1.json` / `loot_scrolls.json`
* Add items to Loot & Explore loot tables: RPG Series gear, food and drinks in `loot_equipment_v1.json`, spell scrolls in `loot_scrolls.json`.
* Every injector is a loot table with `rolls`, `bonus_rolls` and `entries`. An entry can be an item id or an item tag (starting with `#`).

---

## 🧊 Iron's Spells 'n Spellbooks (NeoForge)
What these files change is explained on the [Iron's Spells 'n Spellbooks](Irons-Spells-Compat) page.

### `irons_loot_v1.json`
* Iron's scrolls, inks, essences and mana potions for bookshelves, vaults and trial spawners. Each entry is a loot table id with `rolls` (expected picks), `replace` (bookshelves: chance to swap the normal result) and `picks` (weighted loot tables).
* Only used when Iron's is installed and `disable_irons_content` is off.
* Missing default entries are added on start; set `rolls` to 0 to disable one.

### `irons_v1.json`
* `frost_staff_ice_spell_power`: the Ice Spell Power the Monarch's Frost Staff adds (`0.2` is 20%).
* `frost_staff_mana_regen`: the Mana Regeneration the Monarch's Frost Staff adds (`0.35` is 35%).
* `mob_spells`: per mob ID (e.g. `loot_n_explore:frozen_magician`), then per Iron's spell ID (e.g. `irons_spellbooks:cone_of_cold`) with `enabled` (`true`/`false`), `min_level` and `max_level` (spell level range) and `cooldown_ticks` (ticks between casts). Missing entries are added on start. Turn all mob spell casting off with `disable_mob_spell_casting` in `tweaks.json`.

---

## ❄️ Frozen Depths

### `frozen_depths/frozen_depths_v1.json`

| Option | What it does |
| --- | --- |
| `structure_natural_spawn_chance` | How likely a Frozen Depths mob spawns when the game tries to spawn one inside a Frozen Depths structure (`1.0` is always) |
| `structure_natural_spawn_max_nearby` | No new mob spawns when this many are already close by |
| `structure_natural_spawn_check_radius` | How far (in blocks) "close by" reaches |
| `frozen_trial_spawner_ominous_projectiles` | Ominous Frozen Trial Spawners throw frostballs, Slowness arrows and freezing clouds |

### `frozen_depths/entity_attributes_v1.json`
* The attributes of every Frozen Depths mob, the Generals and the Frost Monarch.
* Every attribute has a `base` value and a multiplier for Normal (`normal_multiplier`) and Hard (`hard_multiplier`) difficulty.
* Only mobs that spawn after the change get the new values. Mobs that already exist in the world keep theirs.

### `frozen_depths/frostsiege.json`
* `enabled`: turn the Eternal Frostsiege off.
* **Starting:** every `check_interval_ticks` each player who can trigger a siege has a chance to start one (`chance_easy`, `chance_normal`, `chance_hard`). Using the ability of the cursed item adds `crown_ability_chance_bonus`, up to `max_chance`. After a siege, `cooldown_ticks` must pass before the next one. `warmup_ticks` is the time between the start and the first wave.
* **Waves:** `waves_easy`, `waves_normal`, `waves_hard` and `wave_pause_ticks` between them. `wave_mobs` lists the mobs of each wave.
* **Portals:** how many open per wave (`portals_easy`, `portals_normal`, `portals_hard`, plus `extra_portals_per_player` up to `max_extra_portals`), how far away (`portal_radius`), how long they stay (`portal_lifetime_ticks`), how long they can't be closed (`portal_shield_ticks`), how often they spawn a mob (`portal_spawn_interval_ticks`), the delay between portals (`portal_open_stagger_ticks`) and the chance that one opens behind you (`flank_portal_chance`).
* **Ominous siege** (with Bad Omen, Raid Omen or Trial Omen): portals spawn faster (`ominous_spawn_interval_multiplier`) and mobs are stronger (`ominous_strength_bonus`).
* `target_range`: how far the siege mobs find you. `reward_experience_per_wave`: experience for every wave you beat. `change_weather`: the siege makes it snow.

### Glacial Tomb (datapack)
The tomb is in `data/loot_n_explore/worldgen/structure/frozen_depths/glacial_tomb.json`, and a datapack can override that file. The fields you'll most likely change:
* `guaranteed_room.rooms_before`: how many rooms you pass before the boss room. Default `10`, from `0` to `14`.
* `guaranteed_room.branch_depth`: how far side branches grow off the way to the boss room. Default `4`, from `0` to `12`.
* `avoid_structure_sets`: list of `{ "structure_set": "<id>", "chunk_count": 1 to 16 }`, no tomb starts that close to a start chunk of that set. Default empty, the tomb uses `minecraft:villages` with `7`.
* `max_pieces`: the most pieces one tomb can have. Default `160`, from `16` to `512`.
* `surface_piece.foundation.slope` and `margin_max`: how the ground around the skull gets reshaped. `slope` is the ring width per block of height difference (default `1.5`, from `0.5` to `3.0`), `margin_max` the widest ring (default `20`, up to `32`).
* `surface_check.max_anchor_deviation`: how far the middle sample can sit from the median before the spot gets no tomb. Default `16`, from `1` to `32`.

Boss room after 2 rooms:

```json
"guaranteed_room": {
  "pool": "loot_n_explore:frozen_depths/glacial_tomb/loot_room",
  "rooms_before": 2
}
```
