package mekanism.client.render.armor;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import mekanism.common.item.gear.ItemMekaSuitArmor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/**
 * Hides the base parts of entity models that are covered by a MekaSuit. Rendering is deferred, so this has to be applied each time the model is posed for drawing.
 */
public class MekaSuitModelHider {

    /**
     * Only the models of entity renderers are affected, and not for example the models of other worn armor.
     */
    private static final Set<Object> MODELS = Collections.newSetFromMap(new IdentityHashMap<>());

    private MekaSuitModelHider() {
    }

    public static void track(Object model) {
        MODELS.add(model);
    }

    public static void apply(HumanoidModel<?> model, HumanoidRenderState state) {
        if (MODELS.contains(model)) {
            //Note: skipDraw is used instead of visible, as vanilla does not reset the visibility of all the parts
            boolean head = state.headEquipment.getItem() instanceof ItemMekaSuitArmor;
            model.head.skipDraw = head;
            model.hat.skipDraw = head;
            boolean chest = state.chestEquipment.getItem() instanceof ItemMekaSuitArmor;
            model.body.skipDraw = chest;
            model.leftArm.skipDraw = chest;
            model.rightArm.skipDraw = chest;
            boolean legs = state.legsEquipment.getItem() instanceof ItemMekaSuitArmor;
            model.leftLeg.skipDraw = legs;
            model.rightLeg.skipDraw = legs;
        }
    }
}
