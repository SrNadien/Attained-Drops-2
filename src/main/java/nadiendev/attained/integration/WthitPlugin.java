package nadiendev.attained.integration;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IRegistrar;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaPlugin;
import mcp.mobius.waila.api.TooltipPosition;
import mcp.mobius.waila.api.WailaPlugin;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.blocks.BlockBulb;
import nadiendev.attained.blocks.BlockPlant;
import nadiendev.attained.blocks.BlockSoil;
import nadiendev.attained.blocks.BlockVitalitySpreader;
import nadiendev.attained.blocks.DefaultTypes;

@WailaPlugin(id = "attained_drops")
public class WthitPlugin implements IWailaPlugin {

	@Override
	public void register(IRegistrar registrar) {
		registrar.addComponent(new PlantProvider(), TooltipPosition.BODY, BlockPlant.class);
		registrar.addComponent(new SoilProvider(), TooltipPosition.BODY, BlockSoil.class);
		registrar.addComponent(new SpreaderProvider(), TooltipPosition.BODY, BlockVitalitySpreader.class);
	}

	public static class PlantProvider implements IBlockComponentProvider {

		@Override
		public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
			BlockPos pos = accessor.getPosition();
			Level world = accessor.getLevel();
			BlockState state = world.getBlockState(pos);
			Block block = state.getBlock();
			
			if (block instanceof BlockPlant) {
				BlockState down = world.getBlockState(pos.below());
				if (down.getBlock() instanceof BlockSoil soil) {
					BlockBulb bulb = PlantingRegistry.BULBS.get(soil.type);
					if (bulb != null) {
						Component name = bulb.getName();
						tooltip.addLine(Component.translatable("tooltip.attained_drops.growing", name));
					}
				}
			}
		}
	}

	public static class SoilProvider implements IBlockComponentProvider {

		@Override
		public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
			BlockPos pos = accessor.getPosition();
			Level world = accessor.getLevel();
			BlockState state = world.getBlockState(pos);
			Block block = state.getBlock();
			
			if (block instanceof BlockSoil soil) {
				if (soil.type != DefaultTypes.NONE) {
					tooltip.addLine(Component.translatable("tooltip.attained_drops.enrichedwith", 
						soil.type.getDrop().getHoverName()));
				}
			}
		}
	}

	public static class SpreaderProvider implements IBlockComponentProvider {

		@Override
		public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
			BlockPos pos = accessor.getPosition();
			Level world = accessor.getLevel();
			BlockState state = world.getBlockState(pos);
			Block block = state.getBlock();
			
			if (block instanceof BlockVitalitySpreader) {
				tooltip.addLine(Component.translatable("tooltip.attained_drops.creatorcharge", 
					state.getValue(BlockVitalitySpreader.CHARGE)));
			}
		}
	}

}