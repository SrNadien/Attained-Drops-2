package nadiendev.attained;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import nadiendev.attained.api.ITypedBlock;
import nadiendev.attained.api.PlantingRegistry;

@EventBusSubscriber(modid = AttainedDrops.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class AttainedClient {

	@SubscribeEvent
	public static void clientSetup(FMLClientSetupEvent event) {
		setupRenderLayers();
	}

	@SubscribeEvent
	public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
		List<Item> items = new ArrayList<>();
		PlantingRegistry.BULBS.values().stream()
			.filter(b -> b.isCustom())
			.map(b -> b.asItem())
			.forEach(items::add);
		PlantingRegistry.SOILS.values().stream()
			.filter(b -> b.isCustom())
			.map(b -> b.asItem())
			.forEach(items::add);
		
		event.register((stack, tint) -> {
			if (tint == 1 && stack.getItem() instanceof BlockItem blockItem) {
				Block block = blockItem.getBlock();
				if (block instanceof ITypedBlock typedBlock) {
					return typedBlock.getColor();
				}
			}
			return -1;
		}, items.toArray(new Item[0]));
	}

	@SubscribeEvent
	public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
		List<Block> blocks = new ArrayList<>();
		PlantingRegistry.BULBS.values().stream()
			.filter(b -> b.isCustom())
			.forEach(blocks::add);
		PlantingRegistry.SOILS.values().stream()
			.filter(b -> b.isCustom())
			.forEach(blocks::add);
		
		event.register((state, level, pos, tint) -> {
			if (tint == 1 && state.getBlock() instanceof ITypedBlock typedBlock) {
				return typedBlock.getColor();
			}
			return -1;
		}, blocks.toArray(new Block[0]));
	}

	public static void setupRenderLayers() {
		ItemBlockRenderTypes.setRenderLayer(AttainedDrops.PLANT.get(), RenderType.cutout());
		PlantingRegistry.SOILS.values().forEach(b -> 
			ItemBlockRenderTypes.setRenderLayer(b, RenderType.cutout())
		);
	}

}