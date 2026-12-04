package mekanism.client;

import java.util.Collections;
import java.util.List;
import mekanism.common.Mekanism;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.AtlasManager.AtlasConfig;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterTextureAtlasesEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Holder of the robit skin atlas. The atlas itself is loaded by vanilla's atlas manager.
 */
public class RobitSpriteUploader {

    public static final Identifier ATLAS_LOCATION = Mekanism.rl("textures/atlas/robit.png");
    private static final Identifier ATLAS_DEFINITION = Mekanism.rl("entity/robit");
    public static final RenderType RENDER_TYPE = RenderTypes.entityCutout(ATLAS_LOCATION);
    public static final List<RenderType> RENDER_TYPES = Collections.singletonList(RENDER_TYPE);
    public static final RobitSpriteUploader UPLOADER = new RobitSpriteUploader();

    private RobitSpriteUploader() {
    }

    public static void registerAtlas(RegisterTextureAtlasesEvent event) {
        event.register(new AtlasConfig(ATLAS_LOCATION, ATLAS_DEFINITION, false));
    }

    @NotNull
    public TextureAtlasSprite getSprite(@NotNull Identifier location) {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(ATLAS_DEFINITION).getSprite(location);
    }
}
