package mekanism.additions.common.loot;

import mekanism.additions.common.registries.AdditionsEntityTypes;
import mekanism.common.loot.table.BaseEntityLootTables;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.RaiderPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetOminousBottleAmplifierFunction;
import net.minecraft.world.level.storage.loot.functions.SetPotionFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public class AdditionsEntityLootTables extends BaseEntityLootTables {

    public AdditionsEntityLootTables(HolderLookup.Provider provider) {
        super(provider);
    }

    @Override
    public void generate() {
        //Copy of vanilla's blaze drops
        add(AdditionsEntityTypes.BABY_BLAZE, LootTable.lootTable()
              .withPool(LootPool.lootPool()
                    .name("rods")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.BLAZE_ROD)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                    ).when(LootItemKilledByPlayerCondition.killedByPlayer())
              )
        );
        //Copy of vanilla's bogged drops
        add(AdditionsEntityTypes.BABY_BOGGED, skeletonDrops()
              .withPool(LootPool.lootPool()
                    .name("tipped_arrows")
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(LootItem.lootTableItem(Items.TIPPED_ARROW)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)).setLimit(1))
                          .apply(SetPotionFunction.setPotion(Potions.POISON))
                    ).when(LootItemKilledByPlayerCondition.killedByPlayer())
              )
        );
        //Copy of vanilla's breeze drops
        add(AdditionsEntityTypes.BABY_BREEZE, LootTable.lootTable()
              .withPool(LootPool.lootPool()
                    .name("rods")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.BREEZE_ROD)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(1.0F, 2.0F)))
                    ).when(LootItemKilledByPlayerCondition.killedByPlayer())
              )
        );
        //Copy of vanilla's creeper drops
        add(AdditionsEntityTypes.BABY_CREEPER, LootTable.lootTable()
              .withPool(
                    LootPool.lootPool()
                          .name("gunpowder")
                          .setRolls(ConstantValue.exactly(1))
                          .add(LootItem.lootTableItem(Items.GUNPOWDER)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                          )
              ).withPool(LootPool.lootPool()
                    .name("music_discs")
                    .add(TagEntry.expandTag(ItemTags.CREEPER_DROP_MUSIC_DISCS))
                    .when(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.ATTACKER, EntityPredicate.Builder.entity().of(this.registries.lookupOrThrow(Registries.ENTITY_TYPE), EntityTypeTags.SKELETONS)))
              )
        );
        //Copy of vanilla's enderman drops
        add(AdditionsEntityTypes.BABY_ENDERMAN, LootTable.lootTable()
              .withPool(LootPool.lootPool()
                    .name("pearls")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.ENDER_PEARL)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                    )
              )
        );
        //Copy of vanilla's evoker drops
        add(AdditionsEntityTypes.BABY_EVOKER, LootTable.lootTable()
              .withPool(LootPool.lootPool()
                    .name("totems")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.TOTEM_OF_UNDYING))
              ).withPool(LootPool.lootPool()
                    .name("emeralds")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.EMERALD)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                    ).when(LootItemKilledByPlayerCondition.killedByPlayer())
              )
        );
        //Copy of vanilla's illusioner drops (nothing)
        add(AdditionsEntityTypes.BABY_ILLUSIONER, LootTable.lootTable());
        //Copy of vanilla's parched drops
        add(AdditionsEntityTypes.BABY_PARCHED, skeletonDrops()
              .withPool(LootPool.lootPool()
                    .name("tipped_arrows")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.TIPPED_ARROW)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)).setLimit(1))
                          .apply(SetPotionFunction.setPotion(Potions.WEAKNESS))
                    ).when(LootItemKilledByPlayerCondition.killedByPlayer())
              )
        );
        //Copy of vanilla's pillager drops
        add(AdditionsEntityTypes.BABY_PILLAGER, LootTable.lootTable()
              .withPool(LootPool.lootPool()
                    .name("ominous_bottle")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.OMINOUS_BOTTLE)
                          .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)))
                          .apply(SetOminousBottleAmplifierFunction.setAmplifier(UniformGenerator.between(0.0F, 4.0F)))
                    ).when(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().subPredicate(RaiderPredicate.CAPTAIN_WITHOUT_RAID)))
              )
        );
        //Copy of vanilla's ravager drops
        add(AdditionsEntityTypes.BABY_RAVAGER, LootTable.lootTable()
              .withPool(LootPool.lootPool()
                    .name("saddle")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.SADDLE).apply(SetItemCountFunction.setCount(ConstantValue.exactly(1))))
              )
        );
        //Copy of vanilla's skeleton drops
        add(AdditionsEntityTypes.BABY_SKELETON, skeletonDrops());
        //Copy of vanilla's stray drops
        add(AdditionsEntityTypes.BABY_STRAY, skeletonDrops()
              .withPool(LootPool.lootPool()
                    .name("tipped_arrows")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.TIPPED_ARROW)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)).setLimit(1))
                          .apply(SetPotionFunction.setPotion(Potions.SLOWNESS))
                    ).when(LootItemKilledByPlayerCondition.killedByPlayer())
              )
        );
        //Copy of vanilla's vindicator drops
        add(AdditionsEntityTypes.BABY_VINDICATOR, LootTable.lootTable()
              .withPool(LootPool.lootPool()
                    .name("emeralds")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.EMERALD)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 1.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                    ).when(LootItemKilledByPlayerCondition.killedByPlayer())
              )
        );
        //Copy of vanilla's witch drops
        add(AdditionsEntityTypes.BABY_WITCH, LootTable.lootTable()
              .withPool(LootPool.lootPool()
                    .name("ingredients")
                    .setRolls(UniformGenerator.between(1.0F, 3.0F))
                    .add(witchIngredient(Items.GLOWSTONE_DUST, 1))
                    .add(witchIngredient(Items.SUGAR, 1))
                    .add(witchIngredient(Items.SPIDER_EYE, 1))
                    .add(witchIngredient(Items.GLASS_BOTTLE, 1))
                    .add(witchIngredient(Items.GUNPOWDER, 1))
                    .add(witchIngredient(Items.STICK, 2))
              ).withPool(LootPool.lootPool()
                    .name("redstone")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.REDSTONE)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 8.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                    )
              )
        );
        //Copy of vanilla's wither skeleton drops
        add(AdditionsEntityTypes.BABY_WITHER_SKELETON, LootTable.lootTable()
              .withPool(LootPool.lootPool()
                    .name("coal")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.COAL)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(-1.0F, 1.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F))))
              ).withPool(LootPool.lootPool()
                    .name("bones")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.BONE)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F))))
              ).withPool(LootPool.lootPool()
                    .name("skulls")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.WITHER_SKELETON_SKULL))
                    .when(LootItemKilledByPlayerCondition.killedByPlayer())
                    //Double vanilla's skull drop chance due to being "younger and less brittle"
                    .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(this.registries, 0.05F, 0.01F))
              )
        );
    }

    private LootPoolSingletonContainer.Builder<?> witchIngredient(Item item, int weight) {
        return LootItem.lootTableItem(item)
              .setWeight(weight)
              .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
              .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)));
    }

    /**
     * Copy of vanilla's skeleton drops
     */
    private LootTable.Builder skeletonDrops() {
        return LootTable.lootTable()
              .withPool(LootPool.lootPool()
                    .name("arrows")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.ARROW)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F))))
              ).withPool(LootPool.lootPool()
                    .name("bones")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.BONE)
                          .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                          .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                    )
              );
    }
}