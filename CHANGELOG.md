# Changelog

All notable changes to Loot & Explore are documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.1.4+1.21.1]

### Added

- Iron's Spells 'n Spellbooks support on NeoForge (only when Iron's is installed and Spell Engine abilities are off): Iron's scrolls, inks, essences and mana potions in bookshelves, vaults, trial spawners, Frostsiege Loot Bags (T3/T4) and drops of the General mobs and the Frost Monarch
- Innkeeper drinks and food get Iron's effects, e.g. Orange Juice gives Casting Speed and Merlin's Flask gives Spell Power, Casting Speed and +100 Max Mana. Scarlet Essence has its own lore text
- Monarch's Frost Staff: +20 % Ice Spell Power and +35 % Mana Regeneration with Iron's. Its own L&E ability is only active when neither Spell Engine nor Iron's is active
- Two Iron's spells up to level 10: Icicle Barrage (Uncommon) and Frost Spikes (Rare, a growing X of ice spikes; from the Frost Monarch and Castle/Tomb vaults)
- Frost damage scales with Ice Spell Power and Spell Power; Relic attributes map to Iron's schools (Frost → Ice, Arcane → Evocation, Soul → Blood, Water → Nature)
- Frozen Magician, General Frozen Magician and Frost Monarch get Ice Spell Power 1.0 / 1.2 / 1.3 in `entity_attributes_v1.json` (only used with Iron's)
- With Iron's, Frozen Magicians cast Cone of Cold and Ice Block, General Frozen Magicians also Ice Spikes and Ice Tomb (below half health), and the Frost Monarch casts Cone of Cold and Icicle Barrage. Their spells never hit allied L&E mobs. Levels and cooldowns in `irons_v1.json` -> `mob_spells`; `disable_mob_spell_casting` turns them off
- New configs: `irons_loot_v1.json`, `irons_v1.json` and `disable_irons_content` in `tweaks.json`

### Changed

- Freezing now counts as a frost effect of More RPG Library: together with Frosted and the frost effects of other mods it turns into Frozen Solid at 10 levels
- Frost Resistance blocks every effect in the tag `mrpg_lib:frost`
- Requires More RPG Library 2.9.0
- Item frames in the inns now show random mugs, bottles, bread and other items

### Fixed

- Killing the Frost Monarch now counts as a kill, so the advancement 'The King Cursed by Winter', kill statistics and on-kill relics work
- A Frost Monarch summoned with the Monarch's Crown now uses the attribute config and scales with the difficulty like every other one
- Tidal Ward (Poseidon's Amphora) no longer stores damage you would not have taken anyway, e.g. lava counted every tick or fire damage with Fire Resistance
- Spectral arrows shot from Loot & Explore bows and crossbows make the target glow again
- Frostsiege rewards for players who were dead at victory are now saved with the world and no longer get lost on a restart
- Glacial Tombs no longer generate within 7 chunks of a village, so village paths no longer float over the cleared ground (new datapack field `avoid_structure_sets`)

## [1.1.3+1.21.1]

### Fixed

- Innkeeper food, drinks and bowls showed an effect duration 20 times too long in their tooltip (20 min to 1 h 20 min). The tooltip now shows the real duration of 1 to 4 minutes

## [1.1.2+1.21.1]

### Added

- Monarch's Soldiers can now spawn with different weapons when Better Combat is installed: Paladins adds the Iron Claymore, Iron Mace and Iron Great Hammer, Rogues & Warriors the Iron Glaive and Iron Double Axe, and some Soldiers fight with two swords.
- General Haldrec always keeps his shield. With Paladins installed it is an Iron Kite Shield, and he can also show up with an Iron Mace
- Mod weapons have a small chance to drop when a player kills the mob (Soldier 5 %, General 10 %, Kite Shield 10 %)
- Every Glacial Tomb now has exactly one boss room, and it always sits behind the set number of rooms (10 by default). Spots where the tomb can't fit that many rooms simply stay empty
- New fields for the Glacial Tomb: `guaranteed_room`, `surface_piece` (with `foundation`), `surface_check`, `max_pieces`, `max_stairway_segments` and `attempts`
- Frostsiege Loot Bags: every player who fought in an Eternal Frostsiege gets a bag when you win. Four tiers (I to IV) depending on the difficulty and Bad Omen, they stack to 64 and open with right-click or sneak-right-click for all of them

### Changed

- Soldiers and Generals only block with a shield in their offhand
- The Glacial Skull is now the entrance of the Glacial Tomb and generates together with it. `/locate structure loot_n_explore:frozen_depths/glacial_skull` doesn't find anything anymore, locate the Glacial Tomb instead
- The skull now blends into the landscape: the ground around it slopes smoothly up or down to the surrounding terrain, even on steep hillsides, instead of leaving a cliff or a step at the edge
- Frost Hounds only spawn around the skull, Monarch's Soldiers only down in the tomb
- The "Icy Mass Grave" advancement needs you to reach the tomb itself, the skull and the stairway don't count anymore
- The Eternal Frostsiege reward is now a Frostsiege Loot Bag instead of direct loot. XP is still given right when you win

### Fixed

- A Glacial Skull no longer generates without the Glacial Tomb below it
- Glacial Skulls no longer end up sunk into cave openings or holes in the ground
- The large icicle spell projectile model pointed at a texture that doesn't exist

## [1.1.1+1.21.1]

### Added

- Smithing recipes for the four themed Shields (shield + upgrade template + boss material), turned off when LNE Paladins is installed like the Maces

### Changed

- Monarch's Frost Staff is now always a Spell Engine spell container (unless Spell Engine content is disabled in the config): Icicle Barrage by default, with Wizards installed you can also pick Frostbolt
- Frozen trial spawner loot tables moved to `spawners/frozen_depths/` like all other Frozen Depths tables: `spawners/frozen_depths/key`, `spawners/frozen_depths/ominous/key` and `spawners/frozen_depths/traps/all`

### Fixed

- Frozen Trial Spawners drop Frozen Keys and Monarch's Keys again, so the Frozen Vaults can be opened
- The Glacial Tomb uses its own loot: its ominous vault rolls `glacial_tomb/reward_ominous` and its hidden chests `glacial_tomb/hidden` instead of the Frost Tower and Castle tables
- The chest in the desert village inn is no longer empty
- Fixed compatibility issue with Serene Seasons: the Eternal Frostsiege snow no longer stops Serene Seasons from changing the weather rendering (GH Issue #17)

## [1.1.0+1.21.1]

The 1.21.1 rewrite: NeoForge support, a much bigger Frozen Depths, the Eternal Frostsiege raid and a complete relic overhaul.
Huge thanks to AnolXD for the new models, animations and textures, and to KaktusDoesMusic for the music.

![Frozen Depths monsters](.media/images/frozen_depths/frozen_depths_monster.png)
![Monarch's Castle](.media/images/frozen_depths/castle_structure_preview.png)
![Suspicious Bookshelves](.media/images/generic/sus_bookshelf_showcase.png)
![Food and drinks](.media/images/generic/consumables_showcase.png)

### Added

- **NeoForge support** - relics use Curios on NeoForge and Trinkets on Fabric
- **Full themed arsenals** - the Ender Dragon, Wither, Glacial and Elder Guardian sets now each have a Sword, Axe, Mace, Shield, Bow and Crossbow with their own ability
  - Maces and Shields are skipped when LNE Paladins is installed, Bows and Crossbows when LNE Archers is installed
  - The Elder Guardian Bow and Crossbow shoot normally underwater (needs More RPG Library 2.8.3)
  - Small particles and a chime show when a weapon's ability is ready again (both can be turned off in the config)
- **Frozen Depths weapons** - Frost Haunt Axe, Frozen Bow, Guard's Frost Lance and the Monarch's Frost Staff, which shoots icicles and is crafted with the Monarch's Crown
  - With Spell Engine and Wizards you choose the staff's spell: Frostbolt or Icicle Barrage (icicles hover behind you and fly at the nearest enemies, more with projectile bonuses). It also has the Glacial Curse passive: spell hits can make icicles close in on the target from 4 sides
- **New Frozen Depths enemies** - Frozen Magician, Frozen Ranger, Monarch's Soldier, Monarch's Guard and Frost Hound
  - Four of them have a named **General** elite variant with extra abilities, for example General Ysmerith's Frost Blink and Frost Decoy
  - Magicians and Rangers kite you and look for open ground, Soldiers block with their shield
- **Monarch's Castle** - a new Frozen Depths structure with its own vaults and loot
- **Eternal Frostsiege** - a new raid in icy biomes
  - It starts by chance while you carry the Monarch's Crown, or right away when you throw Cryo Essence into a fire
  - Waves of Frozen Depths mobs pour out of Eternal Winter Portals that open around you. Higher difficulties add more waves and a General
  - Everyone who survives gets loot and experience
- **Music** by KaktusDoesMusic - the discs Frozen Depths, The King Cursed by Winter and Jolly Time, ambient music in the Glacial Tomb, Frost Towers and inns, and Frost Monarch battle music
- **New blocks**
  - Frozen decoration: Frozen Torch, Frozen Bones (a Frost Haunted can rise from them), Frozen Adventurer, Pointed Icicles, Icicle Bars, Fragile Ice and the Frozen Kingdom Flag
  - Crafting recipes for the frozen building blocks, like Blue Ice Bricks, Polished Ice, Frozen Chain and the Soulfrost Lantern
  - Sealed Monarch, Monarch's Crown and Frozen Soul Block for the Frost Monarch story
  - Cryotic Block, which lights into a freezing blue Frostflame
  - Deepslate and Icy Deepslate Bookshelves, Frozen Decorated Pots and Hanging Inn Signs in every wood type
  - Suspicious Bookshelves to brush, found in Frozen Depths structures, inns, strongholds, woodland mansions and village libraries
- **Empty Beer Mug** - left behind by the inn drinks, sold to Innkeepers and placeable as decoration
- **Cryo Essence** - dropped by Frozen Depths mobs, crafts into Cryotic Blocks
- **New consumables** - Mossflower Tea and Critical Strike support for Blackpepper Bread, Inferno Chilli Oil, Grilled Eel Sushi and the Phantomstrike Tonic
- **Explorer maps** - Expert Cartographers sell maps to the Monarch's Castle and the Glacial Tomb. Suspicious Bookshelves can hold maps to a Frost Tower (snowy villages, Outposts) or a Monarch's Castle (Frost Towers, Glacial Tombs)
- **New relic abilities** for every relic, with or without Spell Engine (for example Glacier Shard icicle bursts, Frozen Rib Frost Haunted allies and Poseidon's Amphora's last-stand ward)
- **Mod support** - Frozen Depths mobs cast Spell Engine spells, attack with Better Combat and roll with Combat Roll when those mods are installed, and are tagged for Frostiful
- **Config files** for weapon abilities, relic drops, relic bonuses and abilities, Frozen Depths mob stats and abilities, and the Frostsiege, plus `tweaks.json` to turn off relic bonuses, relic or weapon abilities, Spell Engine abilities, mob mod support, custom music and on-screen texts

### Changed

- **Frost Monarch** - fully remodeled with new abilities: ground icicles, Hailstorm, Ice Wall, Ice Barrier with Eternal Winter Portals and the Frost Screech
  - He now speaks, has a new awakening and death sequence and doesn't despawn mid-fight
  - His sounds, and the Glaze and Frozen Soul Block sounds, now come from their position and get quieter with distance
- **Icicles and frostballs** glow slightly in the dark, and the **Glaze** is surrounded by a small frost storm instead of a snowflake cloud
- **Ice sounds** - frostballs, ice walls, the Ice Barrier, portals and other ice effects use new ice sounds instead of breaking glass
- **Frost Haunted** (previously Frosthaunt) - remodeled with new animations and behavior. Existing Frosthaunts in old worlds are converted
- **Glacial Tomb** - larger, follows the terrain and is decorated with icicles
- **Frozen Depths structures** - each has its own placement and they spread out further. They stay away from villages, and the Glacial Tomb also from Ancient Cities
  - Every structure now has its own small set of naturally spawning Frozen Depths mobs
  - Bookshelves and pots inside them can hold extra loot
- **Frozen Vault and Frozen Trial Spawner** - ice themed particles. Ominous spawners now fire Frostballs, Slowness arrows and freezing clouds
- **Frost Resistance** - now also protects against Freezing and the other freezing effects
- **Relics**
  - No longer need Spell Engine
  - Work without a relic slot mod: bonuses apply in either hand, passive abilities work from the off hand (or the relic slot when Trinkets or Curios is installed), active abilities are used from the main hand
  - Tooltips show the real numbers for your current stats, and cooldowns show on the item
- **Creative menu** - the old tab is split into Generic Items & Blocks and Frozen Depths
- **On-screen texts** (boss lines, siege waves, relic zones) sit lower, closer to the hotbar. The height can be changed with `hud_text_height` in `config/loot_n_explore/client_v1.json`

### Removed

- `tweaks_v1.json` - relic drop chances now live in `relic_loot_v1.json`
