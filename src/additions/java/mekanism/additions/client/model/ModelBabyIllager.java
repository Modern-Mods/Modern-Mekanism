package mekanism.additions.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's illager model sets the horizontal position of the arms to an absolute value when casting spells or celebrating, so we have to correct it to match our
 * smaller model.
 */
public class ModelBabyIllager<S extends IllagerRenderState> extends IllagerModel<S> {

    public ModelBabyIllager(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(@NotNull S state) {
        super.setupAnim(state);
        if (state.armPose == IllagerArmPose.SPELLCASTING || state.armPose == IllagerArmPose.CELEBRATING) {
            this.root.getChild("right_arm").x = -BabyMobLayers.ILLAGER_ARM_OFFSET;
            this.root.getChild("left_arm").x = BabyMobLayers.ILLAGER_ARM_OFFSET;
        }
    }
}
