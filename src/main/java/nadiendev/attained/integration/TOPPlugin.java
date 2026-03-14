package nadiendev.attained.integration;

import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.ProbeMode;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.blocks.BlockBulb;
import nadiendev.attained.blocks.BlockPlant;
import nadiendev.attained.blocks.BlockSoil;
import nadiendev.attained.blocks.BlockVitalitySpreader;
import nadiendev.attained.blocks.DefaultTypes;

import java.util.function.Function;

public class TOPPlugin implements Function<ITheOneProbe, Void> {

	public static void register(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			InterModComms.sendTo("theoneprobe", "getTheOneProbe", TOPPlugin::new);
		});
	}

	@Override
	public Void apply(ITheOneProbe probe) {
		probe.registerProvider(new TOPInfoProvider());
		return null;
	}

	public static class TOPInfoProvider implements mcjty.theoneprobe.api.IProbeInfoProvider {

		@Override
		public ResourceLocation getID() {
			return ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "top_provider");
		}

		@Override
		public void addProbeInfo(ProbeMode mode, IProbeInfo info, Player player, Level level, BlockState state, IProbeHitData hitData) {
			if (state.getBlock() instanceof BlockPlant) {
				BlockState down = level.getBlockState(hitData.getPos().below());
				if (down.getBlock() instanceof BlockSoil) {
					BlockBulb bulb = PlantingRegistry.BULBS.get(((BlockSoil) down.getBlock()).type);
					if (bulb == null) return;
					info.text(Component.translatable("tooltip.attained_drops.growing", bulb.getName()));
				}
			} else if (state.getBlock() instanceof BlockSoil soil) {
				if (soil.type != DefaultTypes.NONE) {
					info.text(Component.translatable("tooltip.attained_drops.enrichedwith", soil.type.getDrop().getHoverName()));
				}
			} else if (state.getBlock() instanceof BlockVitalitySpreader) {
				info.text(Component.translatable("tooltip.attained_drops.creatorcharge", state.getValue(BlockVitalitySpreader.CHARGE)));
			}
		}

	}

}