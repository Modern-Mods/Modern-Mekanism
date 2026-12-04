package mekanism.tools.client;

import mekanism.tools.client.render.item.RenderMekanismShieldItem;
import mekanism.tools.common.MekanismTools;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;

@EventBusSubscriber(modid = MekanismTools.MODID, value = Dist.CLIENT)
public class ToolsClientRegistration {

    private ToolsClientRegistration() {
    }

    //Note: The blocking property override of the shields is now part of their item definitions (assets/mekanismtools/items)
    //TODO(port26): PENDIENTE: refined glowstone armor rendered at full brightness (see GlowArmor)

    @SubscribeEvent
    public static void registerSpecialModelRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(MekanismTools.rl("shield"), RenderMekanismShieldItem.Unbaked.MAP_CODEC);
    }
}
