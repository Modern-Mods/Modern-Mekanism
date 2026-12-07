package mekanism.client.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import java.util.Map;
import java.util.Set;
import mekanism.api.gear.IModuleHelper;
import mekanism.client.render.armor.MekaSuitRenderer.ModuleOBJModelData;
import mekanism.client.render.transmitter.RenderTransmitterBase;
import mekanism.common.Mekanism;
import mekanism.common.registries.MekanismRobitSkins.SkinLookup;
import mekanism.common.tile.qio.TileEntityQIODriveArray.DriveStatus;
import mekanism.common.util.EnumUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.ModelEvent.BakingCompleted;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MekanismModelCache extends BaseModelCache {

    public static final MekanismModelCache INSTANCE = new MekanismModelCache();
    private final Set<Runnable> callbacks = new HashSet<>();

    public final OBJModelData MEKASUIT = registerOBJ("models/entity/mekasuit.obj");
    public final OBJModelData MEKATOOL_LEFT_HAND = registerOBJ("models/entity/mekatool_left.obj");
    public final OBJModelData MEKATOOL_RIGHT_HAND = registerOBJ("models/entity/mekatool_right.obj");
    private final Set<ModuleOBJModelData> mekaSuitModules = new HashSet<>();
    public final Set<ModuleOBJModelData> MEKASUIT_MODULES = Collections.unmodifiableSet(mekaSuitModules);

    public final OBJModelData TRANSMITTER_CONTENTS = register(RenderTransmitterBase.MODEL_LOCATION, rl -> new OBJModelData(rl) {
        @Override
        protected boolean useDiffuseLighting() {
            return false;
        }
    });
    public final JSONModelData LIQUIFIER_BLADE = registerJSON("block/liquifier_blade");
    public final JSONModelData VIBRATOR_SHAFT = registerJSON("block/vibrator_shaft");
    public final JSONModelData PIGMENT_MIXER_SHAFT = registerJSON("block/pigment_mixer_shaft");
    public final JSONModelData BASE_ROBIT = registerJSON("item/robit");
    public final JSONModelData[] QIO_DRIVES = new JSONModelData[EnumUtils.DRIVE_STATUSES.length];
    private final Map<Identifier, JSONModelData> CUSTOM_ROBIT_MODELS = new HashMap<>();
    private final Map<Identifier, JSONModelData> ROBIT_SKINS = new HashMap<>();

    private MekanismModelCache() {
        super(Mekanism.MODID);
        //Custom robit skin models have to be known before the models get baked
        CUSTOM_ROBIT_MODELS.put(Mekanism.rl("item/robit_allay"), registerJSON("item/robit_allay"));
        for (DriveStatus status : EnumUtils.DRIVE_STATUSES) {
            if (status != DriveStatus.NONE) {
                QIO_DRIVES[status.ordinal()] = registerJSON(status.getModel());
            }
        }
    }

    @Override
    public void onBake(BakingCompleted evt) {
        super.onBake(evt);
        callbacks.forEach(Runnable::run);
        //Clear old robit skin caches
        //Note: We don't clear the cached models as the old JSONModelDatas should be able to properly handle reloading,
        // and we only clear the skin cache in case the skin no longer has a custom model (even though this is highly unlikely)
        ROBIT_SKINS.clear();
    }

    public void reloadCallback(Runnable callback) {
        callbacks.add(callback);
    }

    //TODO(port26): custom models of datapack robit skins that are not built in can no longer be baked on demand, they use the base model
    public List<BakedQuad> getRobitSkin(@NotNull SkinLookup skinLookup) {
        Identifier customModel = skinLookup.skin().customModel();
        JSONModelData data = ROBIT_SKINS.computeIfAbsent(skinLookup.location(), name -> customModel == null ? BASE_ROBIT : CUSTOM_ROBIT_MODELS.getOrDefault(customModel, BASE_ROBIT));
        return data.getQuads();
    }

    /**
     * Call via {@link IModuleHelper#addMekaSuitModuleModels(Identifier)}.
     */
    public ModuleOBJModelData registerMekaSuitModuleModel(Identifier rl) {
        ModuleOBJModelData data = register(rl, ModuleOBJModelData::new);
        mekaSuitModules.add(data);
        return data;
    }
}
