package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Helpers shared by the baby variants of mobs that do not have a baby model in vanilla (blaze, breeze, witch, raiders...). The vanilla renderer and model are reused and
 * the whole mob is scaled down to match the baby hitbox, while the head is enlarged a bit so that they still look like babies.
 */
final class BabyRenderUtil {

    /**
     * Must match the scale used for the hitbox in {@link mekanism.additions.common.registries.AdditionsEntityTypes}.
     */
    static final float SCALE = 0.5625F;
    private static final float HEAD_SCALE = 1.35F;

    private BabyRenderUtil() {
    }

    static void scale(PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    /**
     * Enlarges the head of the model, by changing its initial pose, so that it persists after the model resets its pose each time it is animated.
     */
    static void enlargeHead(ModelPart head) {
        head.setInitialPose(head.getInitialPose().withScale(HEAD_SCALE));
        head.resetPose();
    }
}
