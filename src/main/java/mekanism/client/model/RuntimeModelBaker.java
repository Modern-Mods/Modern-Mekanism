package mekanism.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import org.joml.Vector3fc;

/**
 * Minimal model baker so that geometry can be baked after resource loading has finished.
 */
class RuntimeModelBaker implements ModelBaker, MaterialBaker, ModelBaker.Interner {

    private final MekanismGeometryConfig config;

    RuntimeModelBaker(MekanismGeometryConfig config) {
        this.config = config;
    }

    private Material.Baked sprite(Identifier texture) {
        TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
        return new Material.Baked(atlas.getSprite(texture), false);
    }

    @Override
    public Material.Baked resolveSlot(TextureSlots slots, String id, ModelDebugName name) {
        if (id == null) {
            //Materials of obj files that do not declare a diffuse texture, let the config provide one (like the transmitter contents)
            Identifier texture = config.getTexture("");
            return texture == null ? reportMissingReference("", name) : sprite(texture);
        }
        String slot = id.startsWith("#") ? id.substring(1) : id;
        Identifier texture = config.getTexture(slot);
        return sprite(texture == null ? Identifier.parse(slot) : texture);
    }

    @Override
    public Material.Baked get(Material material, ModelDebugName name) {
        return sprite(material.sprite());
    }

    @Override
    public Material.Baked reportMissingReference(String reference, ModelDebugName name) {
        return sprite(Identifier.withDefaultNamespace("missingno"));
    }

    @Override
    public MaterialBaker materials() {
        return this;
    }

    @Override
    public ResolvedModel getModel(Identifier location) {
        throw new UnsupportedOperationException("Models can not be looked up at runtime");
    }

    @Override
    public BlockStateModelPart missingBlockModelPart() {
        throw new UnsupportedOperationException("Models can not be looked up at runtime");
    }

    @Override
    public Interner interner() {
        return this;
    }

    @Override
    public Vector3fc vector(Vector3fc vector) {
        return vector;
    }

    @Override
    public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo material) {
        return material;
    }

    @Override
    public <T> T compute(SharedOperationKey<T> key) {
        return key.compute(this);
    }
}
