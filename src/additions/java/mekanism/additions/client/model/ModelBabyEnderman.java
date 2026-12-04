package mekanism.additions.client.model;

import java.util.Set;
import mekanism.additions.common.MekanismAdditions;
import net.minecraft.client.model.BabyModelTransform;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import org.jetbrains.annotations.NotNull;

public class ModelBabyEnderman extends EndermanModel<EndermanRenderState> {

    public static final ModelLayerLocation ENDERMAN_LAYER = new ModelLayerLocation(MekanismAdditions.rl("baby_enderman"), "main");

    private static final float HEAD_SCALE = 0.75F;

    public static LayerDefinition createBabyLayer() {
        //Note: The "hat" (the jaw) is a child of the head so gets scaled with it
        return EndermanModel.createBodyLayer().apply(new BabyModelTransform(true, 16.0F, 0.0F, 2.0F, 2.0F, 24.0F, Set.of("head")));
    }

    public ModelBabyEnderman(ModelPart part) {
        super(part);
    }

    @Override
    public void setupAnim(@NotNull EndermanRenderState state) {
        super.setupAnim(state);
        //Shift the head and the "hat" (jaw) be in the proper place for baby endermen
        if (state.isCreepy) {
            //Undo the adult offset, and then shift the head when angry to only the third the distance it goes up when it is an adult
            head.y += 5.0F + 1.67F * HEAD_SCALE;
            hat.y = 3.33F;
        } else {
            head.y += 5.0F * HEAD_SCALE;
        }
    }
}
