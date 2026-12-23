package mekanism.common.advancements.triggers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import mekanism.api.SerializationConstants;
import mekanism.common.advancements.MekanismCriteriaTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.predicates.ContextAwarePredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.predicates.entity.EntityTypePredicate;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.NotNull;

public class SPSExperimentTrigger extends SimpleCriterionTrigger<SPSExperimentTrigger.TriggerInstance> {

    @NotNull
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, EntityType<?> experimentedUpon) {
        this.trigger(player, instance -> instance.entityType.matches(experimentedUpon.builtInRegistryHolder()));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, EntityTypePredicate entityType) implements SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf(SerializationConstants.PLAYER).forGetter(TriggerInstance::player),
                    EntityTypePredicate.CODEC.fieldOf(SerializationConstants.TYPE).forGetter(TriggerInstance::entityType)
              ).apply(instance, TriggerInstance::new)
        );

        public static Criterion<TriggerInstance> create(EntityType<?> entityType) {
            return MekanismCriteriaTriggers.SPS_EXPERIMENT.createCriterion(new TriggerInstance(Optional.empty(), EntityTypePredicate.of(BuiltInRegistries.ENTITY_TYPE, entityType)));
        }

        public static Criterion<TriggerInstance> create(TagKey<EntityType<?>> entityType) {
            return MekanismCriteriaTriggers.SPS_EXPERIMENT.createCriterion(new TriggerInstance(Optional.empty(), EntityTypePredicate.of(BuiltInRegistries.ENTITY_TYPE, entityType)));
        }

        //Used by datagen, as tags are only available through the datagen lookup there
        public static Criterion<TriggerInstance> create(HolderGetter<EntityType<?>> entityTypes, TagKey<EntityType<?>> entityType) {
            return MekanismCriteriaTriggers.SPS_EXPERIMENT.createCriterion(new TriggerInstance(Optional.empty(), EntityTypePredicate.of(entityTypes, entityType)));
        }
    }
}