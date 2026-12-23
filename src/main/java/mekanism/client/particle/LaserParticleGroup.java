package mekanism.client.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import mekanism.common.Mekanism;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;
import org.joml.Vector3f;

@EventBusSubscriber(modid = Mekanism.MODID, value = Dist.CLIENT)
public class LaserParticleGroup extends ParticleGroup<LaserParticle> {

    static final ParticleRenderType RENDER_TYPE = new ParticleRenderType("mekanism:laser", "ML");

    private static final Function<Identifier, RenderType> LASER = Util.memoize(atlas -> RenderType.create("mek_laser",
          RenderSetup.builder(RenderPipelines.TRANSLUCENT_PARTICLE)
                .withTexture("Sampler0", atlas)
                .useLightmap()
                .sortOnUpload()
                .createRenderSetup()));

    private LaserParticleGroup(ParticleEngine engine) {
        super(engine);
    }

    @SubscribeEvent
    public static void registerParticleGroups(RegisterParticleGroupsEvent event) {
        event.register(RENDER_TYPE, LaserParticleGroup::new);
    }

    @Override
    public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTickTime) {
        List<LaserState> states = new ArrayList<>(particles.size());
        for (LaserParticle particle : particles) {
            if (frustum.isVisible(particle.getBoundingBox())) {
                states.add(new LaserState(particle.getSprite(), particle.getComponents(camera, partialTickTime)));
            }
        }
        return new State(states);
    }

    private record LaserState(TextureAtlasSprite sprite, Vector3f[][] components) {
    }

    private record State(List<LaserState> states) implements ParticleGroupRenderState {

        @Override
        public void submit(SubmitNodeCollector collector, CameraRenderState camera) {
            for (LaserState state : states) {
                collector.submitCustomGeometry(new PoseStack(), LASER.apply(state.sprite().atlasLocation()), (pose, buffer) -> {
                    for (Vector3f[] component : state.components()) {
                        LaserParticle.drawComponent(pose, buffer, component, state.sprite());
                    }
                });
            }
        }
    }
}
