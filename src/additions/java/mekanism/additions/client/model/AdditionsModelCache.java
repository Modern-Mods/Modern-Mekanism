package mekanism.additions.client.model;

import mekanism.additions.common.MekanismAdditions;
import net.minecraft.resources.Identifier;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

public class AdditionsModelCache {

    public static final Identifier BALLOON_MODEL = MekanismAdditions.rl("item/balloon_latched");
    public static final Identifier BALLOON_FREE_MODEL = MekanismAdditions.rl("item/balloon_free");

    public static final StandaloneModelKey<QuadCollection> BALLOON = new StandaloneModelKey<>(BALLOON_MODEL::toString);
    public static final StandaloneModelKey<QuadCollection> BALLOON_FREE = new StandaloneModelKey<>(BALLOON_FREE_MODEL::toString);

    private AdditionsModelCache() {
    }

    public static void register(ModelEvent.RegisterStandalone event) {
        event.register(BALLOON, SimpleUnbakedStandaloneModel.quadCollection(BALLOON_MODEL));
        event.register(BALLOON_FREE, SimpleUnbakedStandaloneModel.quadCollection(BALLOON_FREE_MODEL));
    }
}
