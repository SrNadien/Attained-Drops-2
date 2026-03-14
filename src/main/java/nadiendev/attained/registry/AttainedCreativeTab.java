package nadiendev.attained.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.api.PlantingRegistry;

public class AttainedCreativeTab {

	public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = 
		DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AttainedDrops.MODID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ATTAINED_TAB = CREATIVE_TABS.register("attained_drops", () -> 
		CreativeModeTab.builder()
			.title(Component.translatable("itemGroup." + AttainedDrops.MODID))
			.icon(() -> new ItemStack(AttainedDrops.SEED.get()))
			.displayItems((parameters, output) -> {
                output.accept(AttainedDrops.SEED.get());
                output.accept(AttainedDrops.LIFE_ESSENCE.get());
                output.accept(AttainedDrops.VITALITY_SPREADER.get());
				PlantingRegistry.SOILS.values().forEach(b -> output.accept(b));
				PlantingRegistry.BULBS.values().forEach(b -> output.accept(b));
			})
			.build()
	);

}