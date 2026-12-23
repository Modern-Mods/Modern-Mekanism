package mekanism.common.advancements;

import net.minecraft.core.ClientAsset;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStackTemplate;
import java.util.Optional;
import java.util.function.Consumer;
import mekanism.api.datagen.recipe.RecipeCriterion;
import mekanism.common.registration.INamedEntry;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRequirements.Strategy;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

public class ExtendedAdvancementBuilder {

    private final Advancement.Builder internal = Advancement.Builder.advancement();
    private final MekanismAdvancement advancement;

    private ExtendedAdvancementBuilder(MekanismAdvancement advancement) {
        this.advancement = advancement;
        if (this.advancement.parent() != null) {
            internal.parent(this.advancement.parent().name());
        }
    }

    public static ExtendedAdvancementBuilder advancement(MekanismAdvancement advancement) {
        return new ExtendedAdvancementBuilder(advancement);
    }

    public ExtendedAdvancementBuilder display(ItemStack stack, @Nullable Identifier background, AdvancementType type, boolean showToast, boolean announceToChat,
          boolean hidden) {
        return display(ItemStackTemplate.fromNonEmptyStack(stack), background, type, showToast, announceToChat, hidden);
    }

    public ExtendedAdvancementBuilder display(ItemLike item, @Nullable Identifier background, AdvancementType type, boolean showToast, boolean announceToChat,
          boolean hidden) {
        return display(new ItemStackTemplate(item.asItem()), background, type, showToast, announceToChat, hidden);
    }

    private ExtendedAdvancementBuilder display(ItemStackTemplate icon, @Nullable Identifier background, AdvancementType type, boolean showToast, boolean announceToChat,
          boolean hidden) {
        return display(new DisplayInfo(icon, advancement.translateTitle(), advancement.translateDescription(),
              Optional.ofNullable(background).map(ExtendedAdvancementBuilder::backgroundAsset), type, showToast, announceToChat, hidden));
    }

    //Backgrounds are given as full texture paths, but vanilla now expects asset ids (without textures/ and .png)
    private static ClientAsset.ResourceTexture backgroundAsset(Identifier texture) {
        return new ClientAsset.ResourceTexture(texture.withPath(path -> path.replaceFirst("^textures/", "").replaceFirst("\\.png$", "")));
    }

    public ExtendedAdvancementBuilder display(ItemLike item, AdvancementType type, boolean announceToChat) {
        return display(item, null, type, true, announceToChat, false);
    }

    public <ITEM extends ItemLike & INamedEntry> ExtendedAdvancementBuilder displayAndCriterion(ITEM item, AdvancementType type, boolean announceToChat) {
        display(item, type, announceToChat);
        return addCriterion(item);
    }

    public ExtendedAdvancementBuilder display(DisplayInfo display) {
        return runInternal(builder -> builder.display(display));
    }

    public ExtendedAdvancementBuilder rewards(AdvancementRewards.Builder rewardsBuilder) {
        return runInternal(builder -> builder.rewards(rewardsBuilder));
    }

    public ExtendedAdvancementBuilder rewards(AdvancementRewards rewards) {
        return runInternal(builder -> builder.rewards(rewards));
    }

    public ExtendedAdvancementBuilder orCriteria(String key, ItemLike... items) {
        if (items.length == 0) {
            throw new IllegalArgumentException("No items specified");
        }
        return addCriterion(key, InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM, items).build()));
    }

    public ExtendedAdvancementBuilder orCriteria(RecipeCriterion... criteria) {
        if (criteria.length > 1) {
            internal.requirements(Strategy.OR);
        }
        return andCriteria(criteria);
    }

    public ExtendedAdvancementBuilder orCriteria(String key, Criterion<?> criterion) {
        internal.requirements(Strategy.OR);
        return addCriterion(key, criterion);
    }

    @SafeVarargs
    public final <ITEM extends ItemLike & INamedEntry> ExtendedAdvancementBuilder andCriteria(ITEM... items) {
        for (ITEM item : items) {
            addCriterion(item);
        }
        return this;
    }

    public ExtendedAdvancementBuilder andCriteria(RecipeCriterion... criteria) {
        if (criteria.length == 0) {
            throw new IllegalArgumentException("No criteria specified");
        }
        for (RecipeCriterion criterion : criteria) {
            internal.addCriterion(criterion.name(), criterion.criterion());
        }
        return this;
    }

    public ExtendedAdvancementBuilder addCriterion(String key, Criterion<?> criterion) {
        return runInternal(builder -> builder.addCriterion(key, criterion));
    }

    public <ITEM extends ItemLike & INamedEntry> ExtendedAdvancementBuilder addCriterion(ITEM item) {
        return addCriterion(item.getName(), InventoryChangeTrigger.TriggerInstance.hasItems(item));
    }

    public ExtendedAdvancementBuilder requirements(AdvancementRequirements requirements) {
        return runInternal(builder -> builder.requirements(requirements));
    }

    private ExtendedAdvancementBuilder runInternal(Consumer<Advancement.Builder> consumer) {
        consumer.accept(internal);
        return this;
    }

    public AdvancementHolder save(Consumer<AdvancementHolder> consumer) {
        return internal.save(consumer, advancement.name().toString());
    }
}