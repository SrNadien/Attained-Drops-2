package nadiendev.attained;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nadiendev.attained.blocks.BlockPlant;
import nadiendev.attained.items.ItemSeed;

public class AttainedRegistry {

	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, AttainedDrops.MODID);
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, AttainedDrops.MODID);

	// Blocks
	public static final DeferredHolder<Block, BlockPlant> PLANT = BLOCKS.register("plant", 
		() -> new BlockPlant());

	// Items
	public static final DeferredHolder<Item, Item> SEED = ITEMS.register("seed", 
		() -> new ItemSeed(new Item.Properties()));
	
	public static final DeferredHolder<Item, Item> LIFE_ESSENCE = ITEMS.register("life_essence", 
		() -> new Item(new Item.Properties()));
	
	public static final DeferredHolder<Item, Item> VITALITY_SPREADER = ITEMS.register("vitality_spreader", 
		() -> new Item(new Item.Properties()));

	public static void initRecipes() {
		// Inicialización de recetas si es necesario
		AttainedDrops.LOGGER.info("Initializing Attained Drops recipes");
	}

}