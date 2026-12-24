# 🪄 Spell Engine

Spell Engine adds spells and weapon skills to Loot & Explore weapons, relics and Frozen Depths mobs, and spell scrolls to loot.

---

## Requirements
* Fabric and NeoForge 1.21.1, with Spell Engine 1.10.9 (the version the mod is built against).
* Spell Power 1.6.0 for the Spell Power attributes: drinks, relics, the Frost Staff and mobs.
* Frozen Depths mobs cast spells only with Player Animator (`playeranimator`) installed.

---

## Activation
* Spell Engine's abilities are active when Spell Engine is installed and `disable_spell_engine_abilities` in `tweaks.json` is off. They take priority over Iron's: while they are active, Iron's content is off (see [Iron's Spells 'n Spellbooks](Irons-Spells-Compat)).
* `disable_spell_engine_abilities` brings back the Loot & Explore abilities for weapons and relics, and turns off mob spell casting.
* It does not change the Spell Engine loot, the Spell Power drink and relic bonuses, or the Frost Staff's Spell Power.
* Each part has its own switch in `tweaks.json`: `disable_weapon_abilities`, `disable_relic_abilities`, `disable_relic_attributes` and `disable_mob_spell_casting`.

---

## 📜 Loot

### Equipment and Scrolls
* Added to the Loot & Explore loot tables while Spell Engine is active and Iron's is not.
* `rolls` is the number of picks, so `0.5` is a 50 % chance of one pick.
* `W`, `A`, `X` and `R` are weapon, armor, accessory and relic pools of that tier. "Spell scroll (tier 2)" is a Spell Engine scroll of that tier.

| Source | Rolls | Contents |
| --- | --- | --- |
| Outpost supply chests | 0.3 | A1, W1 (enchanted), X1 |
| Frost Tower hidden chests | 0.5 | A2, W2 (enchanted), X1, spell scroll (tier 2) |
| Glacial Tomb hidden chests | 0.75 | A3, W3 (enchanted), X2, R2, spell scroll (tier 3) |
| Monarch's Castle hidden chests | 0.75 | A3, W3, spell scroll (tier 3) |
| Monarch's Temple hidden chests | 1 | A2, W2 (enchanted), A3, W3 (enchanted), X3, R2 |
| Outpost vault | 0.5 | W1, A1, R1, and a spell scroll (tier 2) at 0.25 |
| Frost Tower vault | 0.5 | W2, A2, R2, X2, and a spell scroll (tier 3) at 0.4 |
| Monarch's Castle vault, ominous Frost Tower vault | 0.75 | W2, A2, W3, R2, X2, and a spell scroll (tier 3) at 0.5 |
| Glacial Tomb vault | 0.85 | W2, A2, W3, A3, R2, X3, and a spell scroll (tier 3) at 0.5 |
| Ominous Monarch's Castle vault | 2 | W3, X3, R2, spell scroll (tier 3) |
| Ominous Glacial Tomb vault | 2 | W4, X4, R3 |
| Frostsiege Loot Bag III | 0.5 | W2, A2, W3, R2, spell scroll (tier 3) |
| Frostsiege Loot Bag IV | 1 | W3, A3, X3, R2, spell scroll (tier 3) |
| General Frozen Magician, General Frozen Ranger, General Monarch's Guard, General Monarch's Soldier | 0.75 | R1, A2, W2, W3 |
| Frost Monarch | 2 | W3, A3, X3, R3, W5, A5 |

* Innkeeper drink tiers 0 to 3 are also added to Inn chests and to some vanilla and other mod chests. See [Food, Drinks and Inns](Generic-Food-Drinks-and-Inns).
* With Iron's instead: Iron's scrolls and potions replace this, see [Iron's Spells 'n Spellbooks](Irons-Spells-Compat).

### Suspicious Bookshelves
* Spell scrolls are one of the picks in the bookshelf loot tables. Spell Engine's scrolls only drop with Spell Engine installed.
* Woodland Mansion: tier 3, weight 40 of 100.
* Snowy, Desert, Plains, Savanna and Taiga villages: tier 2, weight 40 of 100.
* Stronghold library: tier 3 to 4, weight 10 of 20, only when Spell Engine has spells in that tier range.
* Frozen Depths bookshelves: one scroll entry each, weight 1 of 16 to 19. Outpost is tier 2, Frost Tower and Monarch's Castle tier 3, Glacial Tomb tier 3 to 4.
* Chances per bookshelf and room limits are in the [Suspicious Bookshelves](Generic-Suspicious-Bookshelves) page.

---

## ⚔️ Weapons & Weapon Skills
* With Spell Engine, each boss weapon gets a weapon skill and an extra spell. Sword uses Swift Strikes, axe uses Cleave, mace uses Smash.
* Frost Haunt's Axe uses Cleave and Guard's Frost Lance uses Impale.
* Maces and shields are only set without LNE Paladins, because it brings its own.

| Weapon set | Skill | Extra spell |
| --- | --- | --- |
| Ender Dragon sword, axe, mace | Swift Strikes, Cleave, Smash | Dragonclaw (melee) |
| Wither sword, axe, mace | Swift Strikes, Cleave, Smash | Wither Pulse (melee) |
| Elder Guardian sword, axe, mace | Swift Strikes, Cleave, Smash | Waterbomb (melee) |
| Glacial sword, axe, mace | Swift Strikes, Cleave, Smash | Avalanche (melee) |
| Guard's Frost Lance | Impale | Frostbite (melee) |
| Frost Haunt's Axe | Cleave | Frostbite (melee) |

| Ranged weapon | Spell |
| --- | --- |
| Ender Dragon bow and crossbow | Dragon Breath |
| Wither bow and crossbow | Cursed Wither Bolt |
| Elder Guardian bow and crossbow | Reef Arrows |
| Glacial bow and crossbow | Glacial Splitter |
| Frozen Bow | Frostbite (on arrow hit) |

* Boss shields get their own shield spell: Ender Dragon, Wither, Elder Guardian and Glacial.
* Without Spell Engine, or with `disable_spell_engine_abilities`, these weapons use `weapon_abilities_v2.json`.
* With Iron's instead: see [Iron's Spells 'n Spellbooks](Irons-Spells-Compat).

---

## 🔮 Relics
* With Spell Engine, every Relic gets a Spell Engine spell with its own id. It is cast like any other spell and replaces the Loot & Explore ability.
* Relic attribute bonuses are unchanged. Spell Power bonuses need Spell Power, and damage taken and healing taken need Spell Engine.
* The Relic list and abilities are in [Relics](Generic-Relics).
* With Iron's instead: Relic attributes map to Iron's schools, see [Iron's Spells 'n Spellbooks](Irons-Spells-Compat).

---

## ❄️ Monarch's Frost Staff
* With Spell Engine, the staff gets a spell choice from a pool: Frostbolt (only if `wizards` is installed) and Icicle Barrage. Icicle Barrage is Loot & Explore's own spell here. Glacial Curse is added as an extra spell.
* With Spell Power and without Iron's, the staff adds +8 Frost Spell Power.
* The staff's own Loot & Explore ability is only used without Spell Engine and without Iron's.
* With Iron's instead: see [Iron's Spells 'n Spellbooks](Irons-Spells-Compat).

---

## 🥤 Innkeeper Drinks
The drinks give these Spell Power attributes. They need Spell Power; they are not affected by Spell Engine's switches.

| Drink | Spell Power attribute | `effects_v2.json` key |
| --- | --- | --- |
| Orange Juice | Haste | `drinks_haste_t0_boost` |
| Sweet Chilli | Critical Damage | `drinks_crit_damage_t1_boost` |
| Fruit Icewater | Frost | `drinks_damage_t1_boost` |
| Chorus Extract | Arcane | `drinks_damage_t1_boost` |
| Hot Chilli | Fire | `drinks_damage_t1_boost` |
| Holy Water | Healing | `drinks_damage_t1_boost` |
| Enchanted Ale | Critical Chance | `drinks_crit_rate_t1_boost` |
| Wizard's Elixir | Generic, Haste | `drinks_damage_t2_boost`, `drinks_haste_t2_boost` |
| Merlin's Flask | Generic, Haste, Critical Damage | `drinks_damage_t3_boost`, `drinks_haste_t3_boost`, `drinks_crit_damage_t3_boost` |
| Crusader's Rest | Healing, Attack Damage, Max Health | `drinks_damage_t3_boost`, `drinks_health_t3_boost` |
| Watermelon Drink | Water | `drinks_damage_t1_boost` |
| Blueberry Punch | Air | `drinks_damage_t1_boost` |
| Green Chilli | Earth | `drinks_damage_t1_boost` |
| Mossflower Tea | Nature | `drinks_damage_t1_boost` |
| Scarlet Essence | Lifesteal, Generic | `drinks_lifesteal_t3_boost`, `drinks_damage_t3_boost` |

* With Iron's instead: the same drinks give Iron's effects, see [Iron's Spells 'n Spellbooks](Irons-Spells-Compat).

---

## 👹 Mobs
* Spells need Spell Engine's abilities on, `disable_mob_spell_casting` off and Player Animator.
* Spell tags are `loot_n_explore:mob/<mob>/primary` and `secondary`, generated by the mod.
* Frost Spell Power is the `spell_power:frost` attribute of the mob.

| Mob | Frost Spell Power | Spells | Cooldown (ticks) |
| --- | --- | --- | --- |
| Frozen Magician | 3.0 | Primary `wizards:frost_shard`; secondary `wizards:frost_nova`, `wizards:frost_spikes` | 40 primary, 100 secondary |
| General Frozen Magician | 4.5 | Primary `wizards:frostbolt`; secondary `wizards:frost_nova`, `wizards:frost_spikes`, `wizards:frost_shield` | 40 primary, 100 secondary |
| Frost Monarch | 5.25 (x1.25 Normal, x1.5 Hard) | Staff spells (Frostbolt and Icicle Barrage, see above); secondary `wizards:frost_lance` | 240 secondary |
| Frost Haunted | | Weapon skills of its Frost Haunt's Axe | |
| Monarch's Guard | | Weapon skills | |
| General Monarch's Guard | | Weapon skills; secondary `rogues:charge`, `rogues:throw_net` | 140 |
| Monarch's Soldier | | Weapon skills; secondary `rogues:charge` | 200 |
| General Monarch's Soldier | | Weapon skills; secondary `rogues:charge`, `rogues:shout`, `rogues:mortal_strike` | 120 |
| Frozen Ranger | | Secondary `archers_expansion:arctic_volley`; 5 % Spell Engine evasion | 200 |
| General Frozen Ranger | | Secondary `archers_expansion:arctic_volley`, `archers_expansion:enchanted_crystal_arrow`, `archers:rain_of_arrows`; 5 % Spell Engine evasion | 140 |

* Cooldowns and toggles are custom values in `frozen_depths/entity_attributes_v1.json`.
* With Iron's instead: see [Iron's Spells 'n Spellbooks](Irons-Spells-Compat).

---

## 🔢 Frost Damage Scaling
* Frost damage of the Loot & Explore projectiles and mobs uses More RPG Library's spell damage formula: `max(minimum, flat + multiplier × base)`.
* `base` is `0.75 × Frost Spell Power + 0.25 × Attack Damage`, or `1 × Attack Damage` without Frost Spell Power.
* Frostball impact has no Attack Damage fallback.
* Without Iron's, no extra multiplier is applied.

| Damage source | Multiplier | Minimum | Flat |
| --- | --- | --- | --- |
| Straight icicles | 0.75 | 6 | 0 |
| Tracking icicles | 0.5 | 5 | 0 |
| Barrier icicle cloud | 0.5 | 4 | 0 |
| Frostball impact | 0.25 | 0 | 4 |
| Frostball cloud | 0.2 | 1 | 0 |
| General Frozen Magician decoy | 1.25 | 4 | 0 |

* With Iron's instead: the damage is also multiplied by Ice Spell Power and Spell Power, see [Iron's Spells 'n Spellbooks](Irons-Spells-Compat).

---

## ⚙️ Configuration
* `tweaks.json`: `disable_spell_engine_abilities`, `disable_weapon_abilities`, `disable_relic_abilities`, `disable_relic_attributes` and `disable_mob_spell_casting`.
* `loot_equipment_v1.json` and `loot_scrolls.json`: the loot pools above, with `rolls`, `bonus_rolls` and `entries`.
* `equipment_v1.json`: the attributes of the Loot & Explore weapons and armor for Spell Engine.
* `weapon_abilities_v2.json` and `relic_abilities_v2.json`: the Loot & Explore abilities used without Spell Engine.
* `relics_v2.json`: the attribute bonuses of every Relic.
* `effects_v2.json`: the drink buff values.
* `frozen_depths/entity_attributes_v1.json`: the mob Spell Power, cooldowns and toggles.
* Details for every option: [Configuration](Configuration).
