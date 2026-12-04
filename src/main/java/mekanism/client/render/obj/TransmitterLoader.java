package mekanism.client.render.obj;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import mekanism.api.SerializationConstants;
import net.neoforged.neoforge.client.model.StandardModelParameters;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import net.neoforged.neoforge.client.model.obj.ObjGeometry;
import net.neoforged.neoforge.client.model.obj.ObjLoader;
import org.jetbrains.annotations.NotNull;

public class TransmitterLoader implements UnbakedModelLoader<TransmitterModel> {

    public static final TransmitterLoader INSTANCE = new TransmitterLoader();

    private TransmitterLoader() {
    }

    @NotNull
    @Override
    public TransmitterModel read(@NotNull JsonObject modelContents, @NotNull JsonDeserializationContext deserializationContext) throws JsonParseException {
        //Wrap the Obj loader to read our file
        ObjGeometry model = (ObjGeometry) ObjLoader.INSTANCE.read(modelContents, deserializationContext).geometry();
        ObjGeometry glass = null;
        if (modelContents.has(SerializationConstants.GLASS)) {
            glass = (ObjGeometry) ObjLoader.INSTANCE.read(modelContents.getAsJsonObject(SerializationConstants.GLASS), deserializationContext).geometry();
        }
        return new TransmitterModel(StandardModelParameters.parse(modelContents, deserializationContext), model, glass);
    }
}
