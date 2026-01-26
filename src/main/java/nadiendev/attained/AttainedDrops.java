package nadiendev.attained;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.integration.TOPPlugin;
import nadiendev.attained.util.ParticleMessage;

@Mod(AttainedDrops.MODID)
public class AttainedDrops {

	public static final String MODID = "attained_drops";
	public static final Logger LOGGER = LogManager.getLogger(MODID);
	
	public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = 
		DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
	
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("main", () -> 
		CreativeModeTab.builder()
			.title(Component.translatable("itemGroup." + MODID))
			.icon(() -> new ItemStack(AttainedRegistry.SEED.get()))
			.displayItems((params, output) -> {
				output.accept(AttainedRegistry.SEED.get());
				output.accept(AttainedRegistry.LIFE_ESSENCE.get());
				output.accept(AttainedRegistry.VITALITY_SPREADER.get());
				PlantingRegistry.SOILS.values().forEach(b -> output.accept(b));
				PlantingRegistry.BULBS.values().forEach(b -> output.accept(b));
			})
			.build()
	);

	public AttainedDrops(IEventBus modBus, ModContainer container) {
		modBus.addListener(this::setup);
		modBus.addListener(this::registerPayloads);
		modBus.addListener(this::enqueueIMC);
		modBus.addListener(this::onConfigLoad);
		
		AttainedRegistry.BLOCKS.register(modBus);
		AttainedRegistry.ITEMS.register(modBus);
		CREATIVE_TABS.register(modBus);
		
		// Register config
		container.registerConfig(ModConfig.Type.COMMON, AttainedConfig.COMMON_SPEC);
		
		NeoForge.EVENT_BUS.register(this);
	}

	public void onConfigLoad(ModConfigEvent event) {
		if (event.getConfig().getType() == ModConfig.Type.COMMON) {
			AttainedConfig.loadConfig();
		}
	}

	public void setup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			AttainedRegistry.initRecipes();
		});
	}

	public void enqueueIMC(InterModEnqueueEvent event) {
		if (ModList.get().isLoaded("theoneprobe")) {
			TOPPlugin.register();
		}
	}

	public void registerPayloads(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar("1.0.0");
		registrar.playToClient(
			ParticleMessage.TYPE,
			ParticleMessage.STREAM_CODEC,
			ParticleMessage::handle
		);
	}

	@SubscribeEvent
	public void onMobDrop(LivingDropsEvent event) {
		if (!(event.getEntity() instanceof Enemy)) return;
		if (!(event.getSource().getEntity() instanceof Player)) return;
		
		// En NeoForge 1.21.x, no hay método directo para looting, asumimos 0 o usamos random sin modificador
		int dropChance = AttainedConfig.DROP_CHANCE.get();
		
		if (event.getEntity().level().random.nextInt(Math.max(dropChance, 1)) == 0) {
			event.getDrops().add(new ItemEntity(
				event.getEntity().level(), 
				event.getEntity().getX(), 
				event.getEntity().getY(), 
				event.getEntity().getZ(), 
				new ItemStack(AttainedRegistry.LIFE_ESSENCE.get())
			));
		}
	}

}