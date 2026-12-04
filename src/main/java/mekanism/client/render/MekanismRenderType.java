package mekanism.client.render;

import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public class MekanismRenderType {

    public static final RenderType MEK_LIGHTNING = RenderType.create("mek_lightning", RenderSetup.builder(RenderPipelines.LIGHTNING)
          .sortOnUpload()
          .bufferSize(256)
          .createRenderSetup());

    public static final Function<Identifier, RenderType> STANDARD = Util.memoize(texture -> createStandard("mek_standard", texture, false));
    //TODO(port26): the 1.21.1 TRANSLUCENT_TARGET output state no longer exists, so this is the same as STANDARD apart from sorting
    public static final Function<Identifier, RenderType> STANDARD_TRANSLUCENT_TARGET = Util.memoize(texture -> createStandard("mek_standard_translucent_target", texture, true));
    public static final Function<Identifier, RenderType> ALARM = Util.memoize(texture -> createStandard("mek_alarm", texture, true));
    //Similar to mekStandard but blurs the texture
    public static final Function<Identifier, RenderType> JETPACK_GLASS = Util.memoize(texture -> RenderType.create("mek_jetpack_glass", RenderSetup.builder(RenderPipelines.EYES)
          .withTexture("Sampler0", texture, () -> RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR))
          .useLightmap()
          .useOverlay()
          .affectsCrumbling()
          .bufferSize(256)
          .createRenderSetup()));

    private static RenderType createStandard(String name, Identifier texture, boolean sortOnUpload) {
        //Note: We use the eyes pipeline as it is effectively equivalent to NEW_ENTITY except takes fog into account for purposes of
        // things like blindness and darkness
        RenderSetup.RenderSetupBuilder builder = RenderSetup.builder(RenderPipelines.EYES)
              .withTexture("Sampler0", texture)
              .useLightmap()
              .useOverlay()
              .affectsCrumbling()
              .bufferSize(256);
        if (sortOnUpload) {
            builder.sortOnUpload();
        }
        return RenderType.create(name, builder.createRenderSetup());
    }

    public static final Function<Identifier, RenderType> BLADE = Util.memoize(texture -> RenderType.create("mek_blade", RenderSetup.builder(MekanismShaders.BLADE)
          .withTexture("Sampler0", texture)
          .useLightmap()
          .useOverlay()
          .affectsCrumbling()
          .bufferSize(256)
          .createRenderSetup()));

    public static final Function<Identifier, RenderType> FLAME = Util.memoize(texture -> RenderType.create("mek_flame", RenderSetup.builder(MekanismShaders.FLAME)
          .withTexture("Sampler0", texture)
          .affectsCrumbling()
          .bufferSize(256)
          .createRenderSetup()));

    //Replacements of Sheets#translucentCullBlockSheet and Sheets#solidBlockSheet from 1.21.1 (block atlas with the entity vertex format)
    public static final RenderType BLOCK_TRANSLUCENT = RenderType.create("mek_block_translucent", RenderSetup.builder(RenderPipelines.ENTITY_TRANSLUCENT_CULL)
          .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
          .useLightmap()
          .useOverlay()
          .sortOnUpload()
          .affectsCrumbling()
          .bufferSize(786_432)
          .createRenderSetup());
    public static final RenderType BLOCK_SOLID = RenderType.create("mek_block_solid", RenderSetup.builder(RenderPipelines.ENTITY_SOLID)
          .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
          .useLightmap()
          .useOverlay()
          .affectsCrumbling()
          .bufferSize(4_194_304)
          .createRenderSetup());

    public static final RenderType MEKASUIT = RenderType.create("mekasuit", RenderSetup.builder(MekanismShaders.MEKASUIT)
          .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
          .useLightmap()
          .useOverlay()
          .affectsCrumbling()
          .bufferSize(131_072)
          .createRenderSetup());

    public static final Function<Identifier, RenderType> SPS = Util.memoize(texture -> RenderType.create("mek_sps", RenderSetup.builder(MekanismShaders.SPS)
          .withTexture("Sampler0", texture)
          .sortOnUpload()
          .bufferSize(1_536)
          .createRenderSetup()));
}
