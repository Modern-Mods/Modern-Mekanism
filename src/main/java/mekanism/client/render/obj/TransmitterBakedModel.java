package mekanism.client.render.obj;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.client.model.BaseModelCache;
import mekanism.client.model.QuadListPart;
import mekanism.client.model.data.TransmitterModelData;
import mekanism.client.render.obj.TransmitterModelConfiguration.IconStatus;
import mekanism.common.lib.transmitter.ConnectionType;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import mekanism.common.util.EnumUtils;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import com.mojang.math.Transformation;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.client.model.obj.ObjGeometry;
import net.neoforged.neoforge.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@NothingNullByDefault
public class TransmitterBakedModel extends DelegateBlockStateModel {

    /**
     * Information of the baked transmitter geometries, keyed by their first quad.
     */
    private static final Map<BakedQuad, BakeInfo> BAKED = new ConcurrentHashMap<>();

    static void capture(QuadCollection quads, BakeInfo info) {
        List<BakedQuad> all = quads.getAll();
        if (!all.isEmpty()) {
            BAKED.put(all.getFirst(), info);
        }
    }

    /**
     * @return The wrapped model if the given model was baked using the transmitter geometry, otherwise the original model.
     */
    public static BlockStateModel wrap(BlockStateModel model) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42), parts);
        for (BlockStateModelPart part : parts) {
            List<BakedQuad> quads = part.getQuads(null);
            if (!quads.isEmpty()) {
                BakeInfo info = BAKED.get(quads.getFirst());
                if (info != null) {
                    return new TransmitterBakedModel(model, info, part.useAmbientOcclusion());
                }
            }
        }
        return model;
    }

    private final BakeInfo info;
    private final boolean ambientOcclusion;
    private final Map<SidedConnection, List<BakedQuad>> internalPartsCache = new ConcurrentHashMap<>();
    private final Map<SidedConnection, List<BakedQuad>> glassPartsCache = new ConcurrentHashMap<>();

    private TransmitterBakedModel(BlockStateModel delegate, BakeInfo info, boolean ambientOcclusion) {
        super(delegate);
        this.info = info;
        this.ambientOcclusion = ambientOcclusion;
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        ModelData modelData = level.getModelData(pos);
        TransmitterModelData data = modelData.get(TileEntityTransmitter.TRANSMITTER_PROPERTY);
        if (data == null) {
            //Fallback to our "default" model arrangement
            super.collectParts(level, pos, state, random, parts);
            return;
        }
        List<BakedQuad> quads = new ArrayList<>();
        addQuads(quads, data, info.internal(), internalPartsCache);
        //Skip rendering the glass if we don't actually have any glass, or we don't have a color for it
        if (info.glass() != null && data.getHasColor()) {
            addQuads(quads, data, info.glass(), glassPartsCache);
        }
        parts.add(new QuadListPart(quads, ambientOcclusion, particleMaterial(level, pos, state)));
    }

    @Nullable
    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return null;
    }

    private void addQuads(List<BakedQuad> quads, TransmitterModelData data, ObjGeometry geometry, Map<SidedConnection, List<BakedQuad>> cache) {
        for (Direction side : EnumUtils.DIRECTIONS) {
            ConnectionType connectionType = data.getConnectionType(side);
            IconStatus iconStatus = TransmitterModelConfiguration.getIconStatus(data, side, connectionType);
            quads.addAll(cache.computeIfAbsent(new SidedConnection(side, connectionType, iconStatus), key -> bakePart(geometry, key)));
        }
    }

    private List<BakedQuad> bakePart(ObjGeometry geometry, SidedConnection key) {
        Direction side = key.side();
        ConnectionType connectionType = key.connection();
        String part = side.getSerializedName() + connectionType.name();
        if (!geometry.getRootComponentNames().contains(part)) {
            //Validate the model actually has the part (this should always be true but if for some reason it isn't short circuit)
            return List.of();
        }
        IconStatus iconStatus = key.status();
        ModelState transform = info.state();
        if (connectionType == ConnectionType.NONE && iconStatus.getAngle() > 0) {
            //If the part should be rotated, then we need to use a custom model state
            Vector3f vecForDirection = Vec3.atLowerCornerOf(side.getUnitVec3i()).toVector3f();
            vecForDirection.mul(-1);
            Quaternionf quaternion = new Quaternionf().setAngleAxis(iconStatus.getAngle(), vecForDirection.x, vecForDirection.y, vecForDirection.z);
            Transformation rotated = transform.transformation().compose(new Transformation(null, quaternion, null, null));
            transform = new ModelState() {
                @Override
                public Transformation transformation() {
                    return rotated;
                }
            };
        }
        return BaseModelCache.bake(geometry, new TransmitterModelConfiguration(info.textures(), part, iconStatus), transform);
    }

    record BakeInfo(ObjGeometry internal, @Nullable ObjGeometry glass, TextureSlots textures, ModelState state) {
    }

    private record SidedConnection(Direction side, ConnectionType connection, IconStatus status) {
    }
}
