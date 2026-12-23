package mekanism.additions.client.render.entity;

import mekanism.additions.client.model.BabyMobLayers;
import mekanism.additions.common.entity.baby.EntityBabyWitch;
import net.minecraft.client.model.monster.witch.WitchModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.WitchItemLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

/**
 * Copy of {@link net.minecraft.client.renderer.entity.WitchRenderer} but with our baby model layer.
 */
public class RenderBabyWitch extends MobRenderer<EntityBabyWitch, WitchRenderState, WitchModel> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/witch/witch.png");

    public RenderBabyWitch(EntityRendererProvider.Context context) {
        super(context, new WitchModel(context.bakeLayer(BabyMobLayers.WITCH)), 0.5F * BabyMobLayers.RENDER_SCALE);
        this.addLayer(new WitchItemLayer(this));
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull WitchRenderState state) {
        return TEXTURE;
    }

    @NotNull
    @Override
    public WitchRenderState createRenderState() {
        return new WitchRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityBabyWitch entity, @NotNull WitchRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        HoldingEntityRenderState.extractHoldingEntityRenderState(entity, state, this.itemModelResolver);
        state.entityId = entity.getId();
        ItemStack mainHandItem = entity.getMainHandItem();
        state.isHoldingItem = !mainHandItem.isEmpty();
        state.isHoldingPotion = mainHandItem.is(Items.POTION);
    }
}
