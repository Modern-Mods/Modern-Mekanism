package mekanism.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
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
class RuntimeModelBaker implements ModelBaker, ModelBaker.Interner {

    private final MekanismGeometryConfig config;
    private final MaterialBaker materials;

    RuntimeModelBaker(MekanismGeometryConfig config) {
        this.config = config;
        this.materials = new RuntimeMaterialBaker();
    }

    private static Material.Baked sprite(Identifier texture) {
        TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
        return new Material.Baked(atlas.getSprite(texture), false);
    }

    private static TextureAtlasSprite missingSprite() {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).missingSprite();
    }

    /**
     * Material baker that resolves the sprites straight from the block atlas (26.2 turned MaterialBaker into an abstract class).
     */
    private class RuntimeMaterialBaker extends MaterialBaker {

        private RuntimeMaterialBaker() {
            super(missingSprite());
        }

        @Override
        protected Material.Baked bake(Material material) {
            return sprite(material.sprite());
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
    }

    @Override
    public MaterialBaker materials() {
        return materials;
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
