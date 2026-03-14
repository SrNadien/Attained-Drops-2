package nadiendev.attained.api;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.blocks.BlockBulb;
import nadiendev.attained.blocks.BlockSoil;
import nadiendev.attained.blocks.CustomBulbType;
import nadiendev.attained.blocks.DefaultTypes;
import nadiendev.attained.registry.AttainedConfig;

public class PlantingRegistry {

	public static final Map<IAttainedType, BlockSoil> SOILS = new HashMap<>();
	public static final Map<IAttainedType, BlockBulb> BULBS = new HashMap<>();

	// Public para que los datagen providers puedan iterar custom types
	public static final Map<IAttainedType, DeferredHolder<Block, BlockSoil>> SOIL_HOLDERS = new HashMap<>();
	public static final Map<IAttainedType, DeferredHolder<Block, BlockBulb>> BULB_HOLDERS = new HashMap<>();

	private static DeferredRegister<Block> blockRegistry;
	private static DeferredRegister<net.minecraft.world.item.Item> itemRegistry;

	public static IAttainedType byStack(ItemStack stack) {
		for (IAttainedType s : SOILS.keySet()) {
			if (stack.getItem() == s.getDrop().getItem()) return s;
		}
		return null;
	}

	// ─── Datagen accessors ───────────────────────────────────────────────────

	/** Exposes soil DeferredHolder for datagen providers. */
	public static DeferredHolder<Block, BlockSoil> getSoilHolder(IAttainedType type) {
		return SOIL_HOLDERS.get(type);
	}

	/** Exposes bulb DeferredHolder for datagen providers. */
	public static DeferredHolder<Block, BlockBulb> getBulbHolder(IAttainedType type) {
		return BULB_HOLDERS.get(type);
	}

	// ─────────────────────────────────────────────────────────────────────────

	public static void init(DeferredRegister<Block> blocks, DeferredRegister<net.minecraft.world.item.Item> items) {
		blockRegistry = blocks;
		itemRegistry = items;

		for (DefaultTypes t : DefaultTypes.VALUES) {
			registerType(t);
		}

		loadCustomTypes();
	}

	private static void registerType(IAttainedType type) {
		if (blockRegistry == null || itemRegistry == null) {
			throw new IllegalStateException("PlantingRegistry must be initialized with init() before registering types!");
		}

		String name = type.name().toLowerCase();

		DeferredHolder<Block, BlockSoil> soilHolder = blockRegistry.register(
			"soil_" + name,
			() -> new BlockSoil(type)
		);
		itemRegistry.register(
			"soil_" + name,
			() -> new BlockItem(soilHolder.get(), new net.minecraft.world.item.Item.Properties())
		);
		SOIL_HOLDERS.put(type, soilHolder);

		if (type != DefaultTypes.NONE) {
			DeferredHolder<Block, BlockBulb> bulbHolder = blockRegistry.register(
				"bulb_" + name,
				() -> new BlockBulb(type)
			);
			itemRegistry.register(
				"bulb_" + name,
				() -> new BlockItem(bulbHolder.get(), new net.minecraft.world.item.Item.Properties()) {
					@Override
					public Component getName(ItemStack stack) {
						return Component.translatable("block.attained_drops.bulb_" + name);
					}
				}
			);
			BULB_HOLDERS.put(type, bulbHolder);
		}
	}

	private static void loadCustomTypes() {
		File f = new File(FMLPaths.CONFIGDIR.get().toFile(), "attained_drops_custom.properties");
		if (!f.exists()) {
			try {
				f.createNewFile();
				Properties props = new Properties();
				String comment = "In this file, each new line entry is a new bulb type. A line must contain the following information: name=item|color\r\n" +
					"Name: This is the internal name of this bulb type. It may only use lowercase letters and numbers, and must be unique.\r\n" +
					"Item: This is the relevant item, used to vitalize soil and the item dropped by the bulb. Must be an item registry name, such as minecraft:diamond\r\n" +
					"Color: This is a hex integer that represents the color of this soil/bulb combo. It must be six digits long, and requires the 0x prefix. Ex: 0xFFFFFF\r\n" +
					"An example definition for redstone is redstone=minecraft:redstone|0xAA0F01";
				props.store(new FileOutputStream(f), comment);
			} catch (IOException e) {
				e.printStackTrace();
				return;
			}
		}

		Properties props = new Properties();
		try (FileInputStream stream = new FileInputStream(f)) {
			props.load(stream);
		} catch (IOException e) {
			AttainedDrops.LOGGER.error("Failed to load custom block properties file!");
			e.printStackTrace();
		}

		for (Object o : props.keySet()) {
			String name = (String) o;
			String unparsed = props.getProperty(name);
			try {
				String[] split = unparsed.split("\\|");
				int color = Integer.parseInt(split[1].contains("0x") ? split[1].substring(2) : split[1], split[1].contains("0x") ? 16 : 10);
				CustomBulbType type = new CustomBulbType(name, color, () -> {
					var item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(split[0]));
					return new ItemStack(item);
				});
				registerType(type);
			} catch (Exception e) {
				AttainedDrops.LOGGER.error("Error loading custom block definition for: " + name);
				e.printStackTrace();
			}
		}
	}

	public static void populateMaps() {
		SOILS.clear();
		BULBS.clear();

		for (Map.Entry<IAttainedType, DeferredHolder<Block, BlockSoil>> entry : SOIL_HOLDERS.entrySet()) {
			IAttainedType type = entry.getKey();
			if (type instanceof DefaultTypes && type != DefaultTypes.NONE && AttainedConfig.disabledBulbs.contains(type)) {
				continue;
			}
			SOILS.put(type, entry.getValue().get());
		}

		for (Map.Entry<IAttainedType, DeferredHolder<Block, BlockBulb>> entry : BULB_HOLDERS.entrySet()) {
			IAttainedType type = entry.getKey();
			if (type instanceof DefaultTypes && AttainedConfig.disabledBulbs.contains(type)) {
				continue;
			}
			BULBS.put(type, entry.getValue().get());
		}
	}

	@Deprecated
	public static void load() {
		// No-op
	}
}