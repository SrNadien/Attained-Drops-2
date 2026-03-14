package nadiendev.attained.registry;

import java.util.HashSet;
import java.util.Set;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.blocks.DefaultTypes;

public class AttainedConfig {

	public static int dropChance = 18;
	public static boolean allowBonemeal = true;
	public static int spreaderRadius = 2;
	public static boolean revertToDirt = false;
	public static boolean rightClickFarm = true;
	public static Set<DefaultTypes> disabledBulbs = new HashSet<>();

	public static ModConfigSpec.IntValue DROP_CHANCE;
	public static ModConfigSpec.BooleanValue ALLOW_BONEMEAL;
	public static ModConfigSpec.IntValue SPREADER_RADIUS;
	public static ModConfigSpec.BooleanValue REVERT_TO_DIRT;
	public static ModConfigSpec.BooleanValue RIGHT_CLICK_FARM;
	public static ModConfigSpec.ConfigValue<java.util.List<? extends String>> DISABLED_BULBS;

	public static ModConfigSpec SPEC;

	static {
		ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

		builder.push("general");
		
		DROP_CHANCE = builder
			.comment("The 1/n chance for life essence to drop from a monster.")
			.defineInRange("dropChance", 18, 1, Integer.MAX_VALUE);
		
		ALLOW_BONEMEAL = builder
			.comment("If bonemeal works on vitalized plants")
			.define("allowBonemeal", true);
		
		SPREADER_RADIUS = builder
			.comment("The radius of the Vitality Spreader.")
			.defineInRange("spreaderRadius", 2, 0, 5);
		
		REVERT_TO_DIRT = builder
			.comment("If vitalized soil has a chance to revert to dirt on bulb growth.")
			.define("revertToDirt", false);
		
		RIGHT_CLICK_FARM = builder
			.comment("If bulbs are harvested by a right click.")
			.define("rightClickFarm", true);
		
		DISABLED_BULBS = builder
			.comment("A list of disabled default bulb types.")
			.defineList("disabledBulbs", java.util.Collections.emptyList(), obj -> obj instanceof String);
		
		builder.pop();
		
		SPEC = builder.build();
	}

	public static void register(ModContainer container) {
		container.registerConfig(ModConfig.Type.COMMON, SPEC);
	}

	public static void reload() {
		dropChance = DROP_CHANCE.get();
		allowBonemeal = ALLOW_BONEMEAL.get();
		spreaderRadius = SPREADER_RADIUS.get();
		revertToDirt = REVERT_TO_DIRT.get();
		rightClickFarm = RIGHT_CLICK_FARM.get();
		
		disabledBulbs.clear();
		for (String s : DISABLED_BULBS.get()) {
			try {
				DefaultTypes t = DefaultTypes.valueOf(s.toUpperCase());
				if (t != DefaultTypes.NONE) disabledBulbs.add(t);
			} catch (Exception e) {
				AttainedDrops.LOGGER.error("Error disabling bulb type " + s + " as it does not exist!");
				e.printStackTrace();
			}
		}
	}

}