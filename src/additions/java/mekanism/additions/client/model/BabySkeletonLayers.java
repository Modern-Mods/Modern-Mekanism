package mekanism.additions.client.model;

import mekanism.additions.common.MekanismAdditions;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.monster.skeleton.BoggedModel;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Vanilla's skeleton renderers no longer support babies, so we apply the baby transform to the layers ourselves
 */
public class BabySkeletonLayers {

    public static final ModelLayerLocation SKELETON = layer("baby_skeleton", "main");
    public static final ModelLayerLocation STRAY = layer("baby_stray", "main");
    public static final ModelLayerLocation STRAY_OUTER = layer("baby_stray", "outer");
    public static final ModelLayerLocation BOGGED = layer("baby_bogged", "main");
    public static final ModelLayerLocation BOGGED_OUTER = layer("baby_bogged", "outer");
    public static final ModelLayerLocation PARCHED = layer("baby_parched", "main");
    public static final ModelLayerLocation WITHER_SKELETON = layer("baby_wither_skeleton", "main");

    public static final ArmorModelSet<ModelLayerLocation> SKELETON_ARMOR = armor("baby_skeleton");
    public static final ArmorModelSet<ModelLayerLocation> STRAY_ARMOR = armor("baby_stray");
    public static final ArmorModelSet<ModelLayerLocation> BOGGED_ARMOR = armor("baby_bogged");
    public static final ArmorModelSet<ModelLayerLocation> PARCHED_ARMOR = armor("baby_parched");
    public static final ArmorModelSet<ModelLayerLocation> WITHER_SKELETON_ARMOR = armor("baby_wither_skeleton");

    private BabySkeletonLayers() {
    }

    private static ModelLayerLocation layer(String name, String layer) {
        return new ModelLayerLocation(MekanismAdditions.rl(name), layer);
    }

    private static ArmorModelSet<ModelLayerLocation> armor(String name) {
        return new ArmorModelSet<>(layer(name, "head"), layer(name, "chest"), layer(name, "legs"), layer(name, "feet"));
    }

    public static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        MeshTransformer baby = HumanoidModel.BABY_TRANSFORMER;
        MeshTransformer witherScale = MeshTransformer.scaling(1.2F);
        event.registerLayerDefinition(SKELETON, () -> SkeletonModel.createBodyLayer().apply(baby));
        event.registerLayerDefinition(STRAY, () -> SkeletonModel.createBodyLayer().apply(baby));
        event.registerLayerDefinition(STRAY_OUTER, () -> overlay(0.25F).apply(baby));
        event.registerLayerDefinition(BOGGED, () -> BoggedModel.createBodyLayer().apply(baby));
        event.registerLayerDefinition(BOGGED_OUTER, () -> overlay(0.2F).apply(baby));
        //Parched uses a single model that contains both the inner and outer layers
        event.registerLayerDefinition(PARCHED, () -> SkeletonModel.createSingleModelDualBodyLayer().apply(baby));
        event.registerLayerDefinition(WITHER_SKELETON, () -> SkeletonModel.createBodyLayer().apply(baby).apply(witherScale));
        registerArmor(event, SKELETON_ARMOR, baby, null);
        registerArmor(event, STRAY_ARMOR, baby, null);
        registerArmor(event, BOGGED_ARMOR, baby, null);
        registerArmor(event, PARCHED_ARMOR, baby, null);
        registerArmor(event, WITHER_SKELETON_ARMOR, baby, witherScale);
    }

    private static LayerDefinition overlay(float deformation) {
        return LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(deformation), 0.0F), 64, 32);
    }

    private static void registerArmor(EntityRenderersEvent.RegisterLayerDefinitions event, ArmorModelSet<ModelLayerLocation> locations, MeshTransformer baby,
          MeshTransformer scale) {
        ArmorModelSet<LayerDefinition> layers = HumanoidModel.createArmorMeshSet(new CubeDeformation(0.5F), new CubeDeformation(1.0F))
              .map(mesh -> {
                  LayerDefinition definition = LayerDefinition.create(mesh, 64, 32).apply(baby);
                  return scale == null ? definition : definition.apply(scale);
              });
        event.registerLayerDefinition(locations.head(), layers::head);
        event.registerLayerDefinition(locations.chest(), layers::chest);
        event.registerLayerDefinition(locations.legs(), layers::legs);
        event.registerLayerDefinition(locations.feet(), layers::feet);
    }
}
