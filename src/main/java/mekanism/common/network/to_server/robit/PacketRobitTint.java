package mekanism.common.network.to_server.robit;

import io.netty.buffer.ByteBuf;
import mekanism.api.security.IEntitySecurityUtils;
import mekanism.common.Mekanism;
import mekanism.common.entity.EntityRobit;
import mekanism.common.network.IMekanismPacket;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record PacketRobitTint(int entityId, boolean enabled, int color, boolean eyeEnabled, int eyeColor) implements IMekanismPacket {

    public static final CustomPacketPayload.Type<PacketRobitTint> TYPE = new CustomPacketPayload.Type<>(Mekanism.rl("robit_tint"));
    public static final StreamCodec<ByteBuf, PacketRobitTint> STREAM_CODEC = StreamCodec.composite(
          ByteBufCodecs.VAR_INT, PacketRobitTint::entityId,
          ByteBufCodecs.BOOL, PacketRobitTint::enabled,
          ByteBufCodecs.INT, PacketRobitTint::color,
          ByteBufCodecs.BOOL, PacketRobitTint::eyeEnabled,
          ByteBufCodecs.INT, PacketRobitTint::eyeColor,
          PacketRobitTint::new
    );

    public PacketRobitTint(EntityRobit robit, boolean enabled, int color, boolean eyeEnabled, int eyeColor) {
        this(robit.getId(), enabled, color, eyeEnabled, eyeColor);
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<PacketRobitTint> type() {
        return TYPE;
    }

    @Override
    public void handle(IPayloadContext context) {
        Player player = context.player();
        Entity entity = player.level().getEntity(entityId);
        //Validate the player can access the robit before changing its tint
        if (entity instanceof EntityRobit robit && IEntitySecurityUtils.INSTANCE.canAccess(player, robit)) {
            robit.setTint(enabled, color, eyeEnabled, eyeColor);
        }
    }
}
