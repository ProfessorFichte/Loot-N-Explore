package lne.item;

import lne.blocks.ModBlocks;
import lne.item.weapons.frozen_depths.FreezingWeapons;
import lne.blocks.FrozenDepthsBlocks;
import lne.internal.platform.LNEEvents;

import lne.effects.Effects;
import lne.item.consumables.InnkeeperBowlItem;
import lne.item.consumables.InnkeeperDrinkItem;
import lne.item.consumables.ModFoodComponents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.JukeboxPlayableComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import lne.util.LneLootTables;
import net.minecraft.loot.LootTable;

import java.util.ArrayList;
import java.util.List;

import static lne.LneMod.MOD_ID;

public class CommonItems {
    public record Entry(String name, Item item, String translation, String loreText, ItemModelType modelType) {
        public Entry(String name, Item item, String translation, ItemModelType modelType) {
            this(name, item, translation, "", modelType);
        }

        public Entry(String name, Item item, String translation) {
            this(name, item, translation, "", new ItemModelType.Generated());
        }

        public Entry(String name, Item item, String translation, String loreText, ItemModelType modelType) {
            this.name = name;
            this.item = item;
            this.translation = translation;
            this.loreText = loreText != null ? loreText : "";
            this.modelType = modelType;
        }
    }

    public static final ArrayList<Entry> all = new ArrayList<>();

    private static Entry entry(String name, Item item, String translation, ItemModelType modelType) {
        var entry = new Entry(name, item, translation, "", modelType);
        all.add(entry);
        return entry;
    }

    private static Entry entry(String name, Item item, String translation) {
        return entry(name, item, translation, new ItemModelType.Generated());
    }

    private static Entry entryWithLore(String name, Item item, String translation, String loreText, ItemModelType modelType) {
        var entry = new Entry(name, item, translation, loreText, modelType);
        all.add(entry);
        return entry;
    }

    private static AttributeModifiersComponent weaponAttributes(float attackDamage, float attackSpeed) {
        return AttributeModifiersComponent.builder()
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE,
                        new EntityAttributeModifier(Item.BASE_ATTACK_DAMAGE_MODIFIER_ID, attackDamage, EntityAttributeModifier.Operation.ADD_VALUE),
                        AttributeModifierSlot.MAINHAND)
                .add(EntityAttributes.GENERIC_ATTACK_SPEED,
                        new EntityAttributeModifier(Item.BASE_ATTACK_SPEED_MODIFIER_ID, attackSpeed, EntityAttributeModifier.Operation.ADD_VALUE),
                        AttributeModifierSlot.MAINHAND)
                .build();
    }

    private static Item beerMug() {
        return ModBlocks.EMPTY_BEER_MUG.item();
    }

    public static final Entry HOT_CHOCOLATE = entry("hot_chocolate",
            new InnkeeperDrinkItem(new Item.Settings().maxCount(16).rarity(Rarity.COMMON), Effects.HOT_CHOCOLATE.registryEntry, 0),
            "Hot Chocolate", new ItemModelType.Generated("item/consumables/generic/"));
    public static final Entry POTATO_SOUP = entry("potato_soup",
            new InnkeeperBowlItem(new Item.Settings().maxCount(16).food(ModFoodComponents.INN_BOWL).rarity(Rarity.COMMON), Effects.POTATO_SOUP.registryEntry, 0),
            "Potato Soup", new ItemModelType.Generated("item/consumables/generic/"));
    public static final Entry SWEET_BERRY_PUNCH = entry("sweet_berry_punch",
            new InnkeeperDrinkItem(new Item.Settings().maxCount(16).rarity(Rarity.COMMON), Effects.SWEET_BERRY_PUNCH.registryEntry, 0),
            "Sweet Berry Punch", new ItemModelType.Generated("item/consumables/generic/"));

    public static final Entry BEET_ROOTBEER = entry("beet_rootbeer",
            new InnkeeperDrinkItem(new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON), Effects.BEET_ROOTBEER.registryEntry, 1, CommonItems::beerMug),
            "Beet Rootbeer", new ItemModelType.Generated("item/consumables/generic/"));
    public static final Entry MALT_EXTRACT = entry("malt_extract",
            new InnkeeperDrinkItem(new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON), Effects.MALT_EXTRACT.registryEntry, 1, CommonItems::beerMug),
            "Malt Extract", new ItemModelType.Generated("item/consumables/generic/"));

    public static final Entry VITAL_DRINK = entry("vital_drink",
            new InnkeeperDrinkItem(new Item.Settings().maxCount(16).rarity(Rarity.RARE), Effects.VITAL_DRINK.registryEntry, 2),
            "Vital Drink", new ItemModelType.Generated("item/consumables/generic/"));
    public static final Entry ESPRESSO = entry("espresso",
            new InnkeeperDrinkItem(new Item.Settings().maxCount(16).rarity(Rarity.RARE), Effects.ESPRESSO.registryEntry, 2),
            "Espresso", new ItemModelType.Generated("item/consumables/generic/"));

    public static final Entry KNIGHTS_FAVOURITE = entryWithLore("knights_favourite",
            new InnkeeperBowlItem(new Item.Settings().maxCount(16).food(ModFoodComponents.INN_BOWL).rarity(Rarity.EPIC), Effects.KNIGHTS_FAVOURITE.registryEntry, 3),
            "Knight's Favourite", "A special dish with which no knight has ever lost.", new ItemModelType.Generated("item/consumables/generic/"));
    public static final Entry THE_UNSHAKABLE = entryWithLore("the_unshakable",
            new InnkeeperDrinkItem(new Item.Settings().maxCount(16).rarity(Rarity.EPIC), Effects.THE_UNSHAKABLE.registryEntry, 3),
            "The Unshakable", "For the knights of the front line, they cannot be stopped.", new ItemModelType.Generated("item/consumables/generic/"));

    public static final Entry FROSTBALL = entry("frostball",
            new FrostballItem(new Item.Settings().maxCount(16)),
            "Frostball", new ItemModelType.Generated("item/misc/frozen_depths/"));
    public static final Entry CRYO_ESSENCE = entry("cryo_essence",
            new Item(new Item.Settings()),
            "Cryo Essence", new ItemModelType.Generated("item/misc/frozen_depths/"));
    public static final Entry GLAZE_ROD = entry("glaze_rod",
            new Item(new Item.Settings()),
            "Glaze Rod", new ItemModelType.Handheld("item/misc/frozen_depths/"));
    public static final Entry FROZEN_KEY = entryWithLore("frozen_key",
            new LoreItem(new Item.Settings()),
            "Frozen Key", "This Key can only open a Frozen Vault.",
            new ItemModelType.Generated("item/misc/frozen_depths/"));
    public static final Entry MONARCHS_KEY = entryWithLore("monarchs_key",
            new LoreItem(new Item.Settings()),
            "Monarch's Key", "This Key can only open a Frozen Vault.",
            new ItemModelType.Generated("item/misc/frozen_depths/"));

    public static final Entry FROZEN_DEPTHS_DISC = entry("frozen_depths_disc",
            musicDisc("frozen_depths", Rarity.RARE),
            "Music Disc", new ItemModelType.Generated("item/misc/frozen_depths/"));
    public static final Entry THE_KING_CURSED_BY_WINTER_DISC = entry("the_king_cursed_by_winter_disc",
            musicDisc("the_king_cursed_by_winter", Rarity.EPIC),
            "Music Disc", new ItemModelType.Generated("item/misc/frozen_depths/"));
    public static final Entry JOLLY_TIME_DISC = entry("jolly_time_disc",
            musicDisc("jolly_time", Rarity.RARE),
            "Music Disc", new ItemModelType.Generated("item/misc/generic/"));

    public static final Entry FROST_HAUNTS_AXE = entry("frost_haunt_axe",
            new FreezingWeapons.Axe(ToolMaterials.STONE, new Item.Settings()
                    .attributeModifiers(AxeItem.createAttributeModifiers(ToolMaterials.STONE, 7.0F, -3.2F))),
            "Frost Haunt's Axe", new ItemModelType.Handheld("item/weapons/frozen_depths/"));
    public static final Entry MONARCHS_FROST_STAFF = entry("monarchs_frost_staff",
            new StaffItem(new Item.Settings().maxDamage(0)
                    .attributeModifiers(weaponAttributes(4.0F, -3.0F))),
            "Monarch's Frost Staff", new ItemModelType.Custom());
    public static final Entry GUARDS_FROST_LANCE = entry("guards_frost_lance",
            new FreezingWeapons.Sword(ToolMaterials.STONE, new Item.Settings()
                    .attributeModifiers(weaponAttributes(5.0F, -2.6F))),
            "Guard's Frost Lance", new ItemModelType.Custom());
    public static final Entry FROZEN_BOW = entry("frozen_bow",
            new FreezingWeapons.Bow(new Item.Settings().maxDamage(384)),
            "Frozen Bow", new ItemModelType.Bow("item/weapons/frozen_depths/"));


    public static final Entry FROSTSIEGE_BAG_T1 = lootBag("frostsiege_bag_t1", "Frostsiege Loot Bag I", Rarity.COMMON, LneLootTables.FROSTSIEGE_BAG_T1, 2);
    public static final Entry FROSTSIEGE_BAG_T2 = lootBag("frostsiege_bag_t2", "Frostsiege Loot Bag II", Rarity.UNCOMMON, LneLootTables.FROSTSIEGE_BAG_T2, 3);
    public static final Entry FROSTSIEGE_BAG_T3 = lootBag("frostsiege_bag_t3", "Frostsiege Loot Bag III", Rarity.RARE, LneLootTables.FROSTSIEGE_BAG_T3, 4);
    public static final Entry FROSTSIEGE_BAG_T4 = lootBag("frostsiege_bag_t4", "Frostsiege Loot Bag IV", Rarity.EPIC, LneLootTables.FROSTSIEGE_BAG_T4, 4);
    public static final List<Entry> FROSTSIEGE_BAGS = List.of(FROSTSIEGE_BAG_T1, FROSTSIEGE_BAG_T2, FROSTSIEGE_BAG_T3, FROSTSIEGE_BAG_T4);

    private static Entry lootBag(String name, String translation, Rarity rarity, RegistryKey<LootTable> table, int requiredSlots) {
        return entry(name, new LootBagItem(new Item.Settings().maxCount(64).rarity(rarity), table, requiredSlots),
                translation, new ItemModelType.Generated("item/misc/frozen_depths/"));
    }

    private static Item musicDisc(String song, Rarity rarity) {
        return new Item(new Item.Settings()
                .maxCount(1)
                .rarity(rarity)
                .component(DataComponentTypes.JUKEBOX_PLAYABLE,
                        new JukeboxPlayableComponent(new RegistryPair<>(RegistryKey.of(RegistryKeys.JUKEBOX_SONG, Identifier.of(MOD_ID, song))), true)));
    }

    public static void registerCommonItems(){
        for (var entry : all) {
            Registry.register(Registries.ITEM, Identifier.of(MOD_ID, entry.name()), entry.item());
        }

        LNEEvents.get().modifyItemGroup(Group.RPG_FOOD_KEY, (content) -> {
            content.add(SWEET_BERRY_PUNCH.item());
            content.add(HOT_CHOCOLATE.item());
            content.add(POTATO_SOUP.item());
            content.add(MALT_EXTRACT.item());
            content.add(BEET_ROOTBEER.item());
            content.add(VITAL_DRINK.item());
            content.add(ESPRESSO.item());
            content.add(KNIGHTS_FAVOURITE.item());
            content.add(THE_UNSHAKABLE.item());
        });

        LNEEvents.get().modifyItemGroup(Group.RPG_GENERIC_KEY, (content) -> content.add(JOLLY_TIME_DISC.item()));

        LNEEvents.get().modifyItemGroup(Group.RPG_FROZEN_DEPTHS_KEY, (content) -> {
            content.add(FROSTBALL.item());
            content.add(GLAZE_ROD.item());
            content.add(CRYO_ESSENCE.item());
            content.addAfter(FrozenDepthsBlocks.FROZEN_VAULT.block(), MONARCHS_KEY.item());
            content.addAfter(FrozenDepthsBlocks.FROZEN_VAULT.block(), FROZEN_KEY.item());
            content.add(FROZEN_DEPTHS_DISC.item());
            content.add(THE_KING_CURSED_BY_WINTER_DISC.item());
            content.add(FROST_HAUNTS_AXE.item());
            content.add(MONARCHS_FROST_STAFF.item());
            content.add(GUARDS_FROST_LANCE.item());
            content.add(FROZEN_BOW.item());
        });
    }
}
