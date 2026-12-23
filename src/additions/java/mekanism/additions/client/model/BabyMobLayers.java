package mekanism.additions.client.model;

import java.util.Set;
import mekanism.additions.common.MekanismAdditions;
import net.minecraft.client.model.BabyModelTransform;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.monster.blaze.BlazeModel;
import net.minecraft.client.model.monster.breeze.BreezeModel;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.model.monster.ravager.RavagerModel;
import net.minecraft.client.model.monster.witch.WitchModel;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Model layers for the baby versions of the mobs that are not humanoid skeletons (blaze, breeze, witch, illagers and ravager).
 */
public class BabyMobLayers {

    /**
     * Scale applied by the renderer to the models that cannot be shrunk through the layer definition because their animations set absolute positions.
     */
    public static final float RENDER_SCALE = 0.5625F;
    /**
     * Scale vanilla applies to the villager like models, we have to apply it before the baby transform.
     */
    private static final float VILLAGER_LIKE_SCALE = 0.9375F;
    /**
     * Horizontal offset of the arms of the baby illagers, used when the vanilla animation sets the position of the arms to an absolute value.
     */
    public static final float ILLAGER_ARM_OFFSET = 5.0F * VILLAGER_LIKE_SCALE * 0.5F;

    public static final ModelLayerLocation BLAZE = layer("baby_blaze");
    public static final ModelLayerLocation BREEZE = layer("baby_breeze");
    public static final ModelLayerLocation ILLAGER = layer("baby_illager");
    public static final ModelLayerLocation RAVAGER = layer("baby_ravager");
    public static final ModelLayerLocation WITCH = layer("baby_witch");

    private BabyMobLayers() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(MekanismAdditions.rl(name), "main");
    }

    public static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        //Note: The blaze rods and the breeze/ravager parts have their position set by the animation, so for them we only make the head bigger (if possible)
        // and the renderer scales the whole model down
        event.registerLayerDefinition(BLAZE, () -> BlazeModel.createBodyLayer().apply(scaleParts(Set.of("head"), 1.35F)));
        event.registerLayerDefinition(BREEZE, BreezeModel::createBodyLayer);
        event.registerLayerDefinition(RAVAGER, RavagerModel::createBodyLayer);
        MeshTransformer villagerLikeScale = MeshTransformer.scaling(VILLAGER_LIKE_SCALE);
        MeshTransformer baby = HumanoidModel.BABY_TRANSFORMER;
        event.registerLayerDefinition(ILLAGER, () -> IllagerModel.createBodyLayer().apply(villagerLikeScale).apply(baby));
        event.registerLayerDefinition(WITCH, () -> WitchModel.createBodyLayer().apply(villagerLikeScale).apply(new BabyModelTransform(Set.of("head"))));
    }

    /**
     * Scales the given root parts around their pivot, without moving them.
     */
    private static MeshTransformer scaleParts(Set<String> parts, float factor) {
        return mesh -> {
            MeshDefinition scaled = new MeshDefinition();
            for (var entry : mesh.getRoot().getChildren()) {
                String name = entry.getKey();
                PartDefinition part = entry.getValue();
                scaled.getRoot().addOrReplaceChild(name, parts.contains(name) ? part.transformed(pose -> new PartPose(pose.x(), pose.y(), pose.z(),
                      pose.xRot(), pose.yRot(), pose.zRot(), pose.xScale() * factor, pose.yScale() * factor, pose.zScale() * factor)) : part);
            }
            return scaled;
        };
    }
}
