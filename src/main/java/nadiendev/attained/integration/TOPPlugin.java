package nadiendev.attained.integration;

import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoProvider;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.ProbeMode;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.blocks.BlockBulb;
import nadiendev.attained.blocks.BlockPlant;
import nadiendev.attained.blocks.BlockSoil;
import nadiendev.attained.blocks.BlockVitalitySpreader;
import nadiendev.attained.blocks.DefaultTypes;

import java.util.function.Function;

public class TOPPlugin implements Function<ITheOneProbe, Void> {

	public static void register() {
		// This assumes you have InterModComms setup or direct TOP registration
		// For NeoForge, you might need to use InterModComms.sendTo during FMLCommonSetupEvent
	}

	@Override
	public Void apply(ITheOneProbe theOneProbe) {
		theOneProbe.registerProvider(new ProbeInfoProvider());
		return null;
	}

	public static class ProbeInfoProvider implements IProbeInfoProvider {

		@Override
		public ResourceLocation getID() {
			return ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "top_provider");
		}

		@Override
		public void addProbeInfo(ProbeMode mode, IProbeInfo probeInfo, Player player, Level level, BlockState blockState, IProbeHitData data) {
			if (blockState.getBlock() instanceof BlockPlant) {
				BlockState down = level.getBlockState(data.getPos().below());
				if (down.getBlock() instanceof BlockSoil soil) {
					BlockBulb bulb = PlantingRegistry.BULBS.get(soil.type);
					if (bulb != null) {
						probeInfo.text(Component.translatable("tooltip.attained_drops.growing", bulb.getName()));
					}
				}
			} else if (blockState.getBlock() instanceof BlockSoil soil) {
				if (soil.type != DefaultTypes.NONE) {
					probeInfo.text(Component.translatable("tooltip.attained_drops.enrichedwith", 
						soil.type.getDrop().getHoverName()));
				}
			} else if (blockState.getBlock() instanceof BlockVitalitySpreader) {
				probeInfo.text(Component.translatable("tooltip.attained_drops.creatorcharge", 
					blockState.getValue(BlockVitalitySpreader.CHARGE)));
			}
		}
	}

}