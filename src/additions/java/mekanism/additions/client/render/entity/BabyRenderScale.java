package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Shared scaling used by the baby versions of mobs whose vanilla models do not support baby rendering (they do not extend {@link net.minecraft.client.model.AgeableListModel}).
 */
final class BabyRenderScale {

    /**
     * Must match the default baby scale used when registering the entity types (see {@code AdditionsEntityTypes#baby}).
     */
    static final float SCALE = 0.5625F;
    /**
     * Babies have proportionally larger heads than adults.
     */
    static final float HEAD_SCALE = 1.3F;

    private BabyRenderScale() {
    }

    static void scale(PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    static void enlargeHead(ModelPart head) {
        head.xScale = HEAD_SCALE;
        head.yScale = HEAD_SCALE;
        head.zScale = HEAD_SCALE;
    }
}
