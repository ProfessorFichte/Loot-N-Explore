# Generic Content: Weapons

Beat a vanilla boss, take its Relic and forge a powerful weapon!

---

## The Special Weapons
* Every boss has its own Smithing Template and its own set of weapons.
* Upgrade a netherite weapon at the smithing table to turn it into a boss weapon.
* All weapons have powerful abilities to reward your efforts.

<div align="center" style="text-align:center">
<img src="https://raw.githubusercontent.com/ProfessorFichte/Loot-N-Explore/1.21.1/.media/images/generic/lne_loot_overview.png" alt="Weapons and relics">
</div>

| Boss | Sword | Axe | Mace | Bow | Crossbow | Shield |
| --- | --- | --- | --- | --- | --- | --- |
| Ender Dragon | Dragon Slayer | End Conqueror | Dragon's Maw | End-Crystal Bow | Dragon's Jaw | Dragon Bulwark |
| Wither | Withered Sword | Withered Axe | Withered Mace | Soulstorm Bow | Witherbolt Arbalest | The Mouth of the Wither |
| Elder Guardian | Leviathan | Nautilus | Sea Star | Nemo's Fury | Reefstriker | Coral Reef Guardian |

* The Frost Monarch has a set of his own, see [Frozen Depths: Items](Frozen-Depths-Items).
* With **LNE Archers** installed, the bows and crossbows come from LNE Archers instead. With **LNE Paladins**, the maces and shields do.

<div align="center" style="text-align:center">
<img src="https://raw.githubusercontent.com/ProfessorFichte/Loot-N-Explore/1.21.1/.media/images/generic/enderdragon_item_theme.png" alt="Ender Dragon weapons">
</div>

<div align="center" style="text-align:center">
<img src="https://raw.githubusercontent.com/ProfessorFichte/Loot-N-Explore/1.21.1/.media/images/generic/wither_item_theme.png" alt="Wither weapons">
</div>

<div align="center" style="text-align:center">
<img src="https://raw.githubusercontent.com/ProfessorFichte/Loot-N-Explore/1.21.1/.media/images/generic/ocean_item_theme.png" alt="Elder Guardian weapons">
</div>

---

## How to Make Them

### 1. Craft the Smithing Template
* Craft it from three Relics of the boss's theme:

| Template | Frame | Relics |
| --- | --- | --- |
| Ender Upgrade | End Stone | Charged Amethyst, Corrupted Ender Pearl, Ender Dragon Tooth |
| Withered Upgrade | Nether Bricks | Unknown Remains, Lost Soul, Withered Obsidian Shard |
| Deep Ocean Upgrade | Prismarine | Amphitrite's Diadem, Rainbow Coral, Poseidon's Amphora |

* Copy a template like a vanilla one: template + netherite ingot + frame blocks gives two templates.

### 2. Smith the Weapon
* Template + netherite weapon + the boss Relic:

| Template | Boss Relic |
| --- | --- |
| Ender Upgrade | Ender Dragon Scales |
| Withered Upgrade | Wither Spine |
| Deep Ocean Upgrade | Elder Guardian Eye |

* The shields don't have a smithing recipe yet.
* See [Relics](Generic-Relics) for where to find the Relics.

---

## Abilities
* Every weapon has an ability:
  * Melee weapons (sword, axe, mace) can trigger it when you hit.
  * Bows and crossbows can trigger it when you shoot.
  * Shields can trigger it when you block.
* After it triggers, the ability goes on cooldown. When it is ready again, you see particles and hear a sound.
* The damage grows with your own damage. The tooltip shows the exact numbers.

| Boss | Melee | Ranged | Block |
| --- | --- | --- | --- |
| Ender Dragon | **Draconic Drain:** drains magic damage from your target and heals you for the same amount | **Dragonfire Burst:** a dragon breath explosion at your target | **Wingbeat Repulse:** a dragon breath explosion around you that knocks enemies back |
| Wither | **Withering Aura:** an aura around your target that deals magic damage and inflicts Wither | **Blight Burst:** a withering explosion at your target that deals magic damage and stacks Wither | **Skull Guard:** wither skulls circle around you and explode on enemies |
| Elder Guardian | **Tidal Downpour:** a rain storm around your target that keeps dealing magic damage | **Bubble Barrage:** bubbles burst one after another around your target, dealing magic damage and slowing enemies | **Maelstrom:** a whirlpool around you that pushes enemies away and deals magic damage |

* With **Spell Engine** installed, the weapons use Spell Engine spells and weapon skills instead. Details: [Spell Engine Compat](Spell-Engine-Compat).

---

## ⚙️ Configuration
* `weapon_abilities_v2.json`: turn single abilities on or off and change their chance, cooldown, damage and size. `ready_particles` and `ready_sound` turn off the "ability ready" particles and sound.
* `equipment_v1.json` (Spell Engine only): change the attributes of the weapons.
* `tweaks.json`: turn off all weapon abilities or the Spell Engine versions.
* Details for every option: [Configuration](Configuration).
