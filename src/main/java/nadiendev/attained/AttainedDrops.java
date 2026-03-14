package nadiendev.attained;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.blocks.BlockPlant;
import nadiendev.attained.blocks.BlockVitalitySpreader;
import nadiendev.attained.datagen.AttainedDataGenerator;
import nadiendev.attained.integration.TOPPlugin;
import nadiendev.attained.items.ItemSeed;
import nadiendev.attained.registry.AttainedConfig;
import nadiendev.attained.registry.AttainedCreativeTab;
import nadiendev.attained.util.ParticleMessage;

@Mod(AttainedDrops.MODID)
public class AttainedDrops {

	public static final String MODID = "attained_drops";
	public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

	// Registries
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MODID);
	public static final DeferredRegister<Item>  ITEMS  = DeferredRegister.create(Registries.ITEM,  MODID);

	// Blocks
	public static final DeferredHolder<Block, BlockVitalitySpreader> VITALITY_SPREADER = BLOCKS.register("vitality_spreader", () -> new BlockVitalitySpreader());
	public static final DeferredHolder<Block, BlockPlant>            PLANT             = BLOCKS.register("plant",             () -> new BlockPlant());

	// Items
	public static final DeferredHolder<Item, ItemSeed> SEED         = ITEMS.register("seed",         () -> new ItemSeed(new Item.Properties()));
	public static final DeferredHolder<Item, Item>     LIFE_ESSENCE = ITEMS.register("life_essence", () -> new Item(new Item.Properties()));

	// BlockItems
	public static final DeferredHolder<Item, BlockItem> VITALITY_SPREADER_ITEM = ITEMS.register("vitality_spreader",
		() -> new BlockItem(VITALITY_SPREADER.get(), new Item.Properties().durability(15)));

	// Static initializer — registra bloques dinámicos ANTES del constructor
	static {
		PlantingRegistry.init(BLOCKS, ITEMS);
	}

	public AttainedDrops(IEventBus modBus, ModContainer container) {
		AttainedConfig.register(container);

		modBus.addListener(this::setup);
		modBus.addListener(this::registerPackets);
		modBus.addListener(AttainedDataGenerator::gather);
		NeoForge.EVENT_BUS.register(this);

		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		AttainedCreativeTab.CREATIVE_TABS.register(modBus);
	}

	public void setup(FMLCommonSetupEvent event) {
		AttainedConfig.reload();
		PlantingRegistry.populateMaps();

		if (ModList.get().isLoaded("theoneprobe")) TOPPlugin.register(event);
	}

	public void registerPackets(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar("1");
		registrar.playToClient(
			ParticleMessage.TYPE,
			ParticleMessage.STREAM_CODEC,
			ParticleMessage::handle
		);
	}

	@SubscribeEvent
	public void onMobDrop(LivingDropsEvent event) {
		int lootingLevel = 0;
		if (event.getSource().getEntity() instanceof Player player) {
			ItemStack weapon = player.getMainHandItem();
			lootingLevel = weapon.getEnchantmentLevel(
				player.level().holderOrThrow(net.minecraft.world.item.enchantment.Enchantments.LOOTING));
		}

		if (event.getEntity() instanceof Enemy &&
			event.getSource().getEntity() instanceof Player &&
			event.getEntity().level().random.nextInt(Math.max(AttainedConfig.dropChance - lootingLevel, 1)) == 0) {
			event.getDrops().add(new ItemEntity(
				event.getEntity().level(),
				event.getEntity().getX(),
				event.getEntity().getY(),
				event.getEntity().getZ(),
				new ItemStack(LIFE_ESSENCE.get())
			));
		}
	}
}