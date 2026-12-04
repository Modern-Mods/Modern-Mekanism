package mekanism.common.integration.computer;

import java.util.function.BooleanSupplier;
import mekanism.common.registration.impl.TileEntityTypeDeferredRegister.BlockEntityTypeBuilder;
import mekanism.common.tile.base.CapabilityTileEntity;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class ComputerCapabilityHelper {

    public static <TILE extends CapabilityTileEntity & IComputerTile> void addComputerCapabilities(BlockEntityTypeBuilder<TILE> builder, BooleanSupplier supportsComputer) {
        //TODO(port26): CC: Tweaked, OpenComputers 1 and 2 have no 26.1.2 version. Add their capabilities back here once they do
    }

    public static void addBoundingComputerCapabilities(RegisterCapabilitiesEvent event) {
        //TODO(port26): Proxy the computer capabilities through bounding blocks once the computer mods exist
    }
}
