package mekanism.additions.client.render.entity;

import mekanism.additions.client.model.BabyMobLayers;
import mekanism.additions.client.model.ModelBabyIllager;
import mekanism.additions.common.entity.baby.EntityBabyPillager;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Copy of {@link net.minecraft.client.renderer.entity.PillagerRenderer} but with our baby model layer.
 */
public class RenderBabyPillager extends IllagerRenderer<EntityBabyPillager, IllagerRenderState> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/illager/pillager.png");

    public RenderBabyPillager(EntityRendererProvider.Context context) {
        super(context, new ModelBabyIllager<>(context.bakeLayer(BabyMobLayers.ILLAGER)), 0.5F * BabyMobLayers.RENDER_SCALE);
        this.addLayer(new ItemInHandLayer<>(this));
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull IllagerRenderState state) {
        return TEXTURE;
    }

    @NotNull
    @Override
    public IllagerRenderState createRenderState() {
        return new IllagerRenderState();
    }
}
