package nadiendev.attained.integration;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.blocks.BlockBulb;
import nadiendev.attained.blocks.BlockPlant;
import nadiendev.attained.blocks.BlockSoil;
import nadiendev.attained.blocks.BlockVitalitySpreader;
import nadiendev.attained.blocks.DefaultTypes;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class JadePlugin implements IWailaPlugin {

	@Override
	public void register(IWailaCommonRegistration registration) {
	}

	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerBlockComponent(new PlantProvider(), BlockPlant.class);
		registration.registerBlockComponent(new SoilProvider(), BlockSoil.class);
		registration.registerBlockComponent(new SpreaderProvider(), BlockVitalitySpreader.class);
		registration.registerBlockComponent(new BulbProvider(), BlockBulb.class);
	}

	public static class PlantProvider implements IBlockComponentProvider {

		@Override
		public void appendTooltip(ITooltip currenttip, BlockAccessor accessor, snownee.jade.api.config.IPluginConfig config) {
			if (accessor.getBlock() != null) {
				BlockPos pos = accessor.getPosition();
				Level world = accessor.getLevel();
				BlockState state = world.getBlockState(pos);
				Block block = state.getBlock();
				if (block instanceof BlockPlant) {
					//currenttip.add(Component.translatable("tooltip.attained_drops.growth", (int) (100 * ((float) state.getValue(BlockPlant.AGE) / AttainedRegistry.PLANT.getMaxAge())) + "%"));
					BlockState down = world.getBlockState(pos.below());
					if (down.getBlock() instanceof BlockSoil) {
						BlockBulb bulb = PlantingRegistry.BULBS.get(((BlockSoil) down.getBlock()).type);
						if (bulb == null) return;
						Component name = bulb.getName();
						currenttip.add(Component.translatable("tooltip.attained_drops.growing", name));
					}
				}
			}
		}

		@Override
		public ResourceLocation getUid() {
			return ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "plant_provider");
		}

	}

	public static class SoilProvider implements IBlockComponentProvider {

		@Override
		public void appendTooltip(ITooltip currenttip, BlockAccessor accessor, snownee.jade.api.config.IPluginConfig config) {
			if (accessor.getBlock() != null) {
				BlockPos pos = accessor.getPosition();
				Level world = accessor.getLevel();
				BlockState state = world.getBlockState(pos);
				Block block = state.getBlock();
				if (block instanceof BlockSoil) {
					if (((BlockSoil) block).type != DefaultTypes.NONE) {
						currenttip.add(Component.translatable("tooltip.attained_drops.enrichedwith", ((BlockSoil) block).type.getDrop().getHoverName()));
					}
				}
			}
		}

		@Override
		public ResourceLocation getUid() {
			return ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "soil_provider");
		}

	}

	public static class SpreaderProvider implements IBlockComponentProvider {

		@Override
		public void appendTooltip(ITooltip currenttip, BlockAccessor accessor, snownee.jade.api.config.IPluginConfig config) {
			if (accessor.getBlock() != null) {
				BlockPos pos = accessor.getPosition();
				Level world = accessor.getLevel();
				BlockState state = world.getBlockState(pos);
				Block block = state.getBlock();
				if (block instanceof BlockVitalitySpreader) {
					currenttip.add(Component.translatable("tooltip.attained_drops.creatorcharge", state.getValue(BlockVitalitySpreader.CHARGE)));
				}
			}
		}

		@Override
		public ResourceLocation getUid() {
			return ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "spreader_provider");
		}

	}

	public static class BulbProvider implements IBlockComponentProvider {

		@Override
		public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, snownee.jade.api.config.IPluginConfig config) {
		}

		@Override
		public ResourceLocation getUid() {
			return ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "bulb_provider");
		}

	}

}