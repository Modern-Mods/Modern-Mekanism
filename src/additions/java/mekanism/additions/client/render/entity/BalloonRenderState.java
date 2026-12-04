package mekanism.additions.client.render.entity;

import mekanism.api.text.EnumColor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.phys.Vec3;

public class BalloonRenderState extends EntityRenderState {

    public boolean latched;
    public Vec3 latchedOffset = Vec3.ZERO;
    public EnumColor color = EnumColor.DARK_BLUE;
}
