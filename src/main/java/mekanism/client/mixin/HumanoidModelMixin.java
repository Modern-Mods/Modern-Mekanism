package mekanism.client.mixin;

import mekanism.client.render.armor.MekaSuitModelHider;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void mekanism$hideMekaSuitCoveredParts(HumanoidRenderState state, CallbackInfo ci) {
        MekaSuitModelHider.apply((HumanoidModel<?>) (Object) this, state);
    }
}
