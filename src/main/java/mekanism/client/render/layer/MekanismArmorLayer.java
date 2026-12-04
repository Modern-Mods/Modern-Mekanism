package mekanism.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.ParametersAreNonnullByDefault;
import mekanism.client.render.armor.ICustomArmor;
import mekanism.client.render.armor.ISpecialGear;
import mekanism.client.render.lib.RecordingBufferSource;
import mekanism.common.Mekanism;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

@ParametersAreNonnullByDefault
public class MekanismArmorLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {

    public static final ContextKey<LivingEntity> ENTITY = new ContextKey<>(Mekanism.rl("entity"));

    public MekanismArmorLayer(RenderLayerParent<S, M> entityRenderer) {
        super(entityRenderer);
    }

    @Override
    public void submit(PoseStack matrix, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        LivingEntity entity = state.getRenderData(ENTITY);
        if (entity != null) {
            renderArmorPart(matrix, collector, state, entity, state.chestEquipment, light);
            renderArmorPart(matrix, collector, state, entity, state.legsEquipment, light);
            renderArmorPart(matrix, collector, state, entity, state.feetEquipment, light);
            renderArmorPart(matrix, collector, state, entity, state.headEquipment, light);
        }
    }

    private void renderArmorPart(PoseStack matrix, SubmitNodeCollector collector, S state, LivingEntity entity, ItemStack stack, int light) {
        if (!stack.isEmpty() && IClientItemExtensions.of(stack) instanceof ISpecialGear specialGear) {
            ICustomArmor armor = specialGear.gearModel();
            M model = getParentModel();
            model.setupAnim(state);
            RecordingBufferSource source = new RecordingBufferSource();
            float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
            armor.render(model, matrix, source, light, OverlayTexture.NO_OVERLAY, partialTicks, stack.hasFoil(), entity, stack);
            source.submit(collector);
        }
    }
}
