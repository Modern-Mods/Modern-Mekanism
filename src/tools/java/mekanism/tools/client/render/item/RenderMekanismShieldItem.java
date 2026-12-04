package mekanism.tools.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;

/**
 * Version of vanilla's ShieldSpecialRenderer that uses our textures
 */
public class RenderMekanismShieldItem implements SpecialModelRenderer<DataComponentMap> {

    private final SpriteGetter sprites;
    private final ShieldModel model;
    private final SpriteId base;

    private RenderMekanismShieldItem(SpriteGetter sprites, ShieldModel model, SpriteId base) {
        this.sprites = sprites;
        this.model = model;
        this.base = base;
    }

    @Override
    public DataComponentMap extractArgument(@NotNull ItemStack stack) {
        return stack.immutableComponents();
    }

    @Override
    public void submit(@Nullable DataComponentMap components, @NotNull PoseStack poseStack, @NotNull SubmitNodeCollector collector, int light, int overlayLight,
          boolean hasFoil, int outlineColor) {
        BannerPatternLayers patterns = components == null ? BannerPatternLayers.EMPTY : components.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        DyeColor color = components == null ? null : components.get(DataComponents.BASE_COLOR);
        collector.submitModel(model, Unit.INSTANCE, poseStack, light, overlayLight, -1, base, sprites, outlineColor, null);
        if (!patterns.layers().isEmpty() || color != null) {
            BannerRenderer.submitPatterns(sprites, poseStack, collector, light, overlayLight, model, Unit.INSTANCE, false,
                  Objects.requireNonNullElse(color, DyeColor.WHITE), patterns, null);
        }
        if (hasFoil) {
            collector.submitModel(model, Unit.INSTANCE, poseStack, RenderTypes.entityGlint(), light, overlayLight, -1, sprites.get(base), 0, null);
        }
    }

    @Override
    public void getExtents(@NotNull Consumer<Vector3fc> output) {
        model.root().getExtentsForGui(new PoseStack(), output);
    }

    public record Unbaked(Identifier texture) implements SpecialModelRenderer.Unbaked<DataComponentMap> {

        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
              Identifier.CODEC.fieldOf("texture").forGetter(Unbaked::texture)
        ).apply(instance, Unbaked::new));

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public RenderMekanismShieldItem bake(SpecialModelRenderer.BakingContext context) {
            return new RenderMekanismShieldItem(context.sprites(), new ShieldModel(context.entityModelSet().bakeLayer(ModelLayers.SHIELD)),
                  Sheets.SHIELD_MAPPER.apply(texture));
        }
    }
}
