package nadiendev.attained;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.neoforged.neoforge.common.ModConfigSpec;
import nadiendev.attained.blocks.DefaultTypes;

public class AttainedConfig {

	public static final ModConfigSpec COMMON_SPEC;
	
	public static final ModConfigSpec.IntValue DROP_CHANCE;
	public static final ModConfigSpec.BooleanValue ALLOW_BONEMEAL;
	public static final ModConfigSpec.IntValue SPREADER_RADIUS;
	public static final ModConfigSpec.BooleanValue REVERT_TO_DIRT;
	public static final ModConfigSpec.BooleanValue RIGHT_CLICK_FARM;
	public static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_BULBS;
	
	public static Set<DefaultTypes> disabledBulbs = new HashSet<>();

	static {
		ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
		
		builder.comment("General settings").push("general");
		
		DROP_CHANCE = builder
			.comment("The 1/n chance for life essence to drop from a monster.")
			.defineInRange("essenceDropChance", 18, 1, Integer.MAX_VALUE);
		
		ALLOW_BONEMEAL = builder
			.comment("If bonemeal works on vitalized plants")
			.define("allowBonemeal", false);
		
		SPREADER_RADIUS = builder
			.comment("The radius of the Vitality Spreader.")
			.defineInRange("vitalitySpreaderRadius", 2, 0, 5);
		
		REVERT_TO_DIRT = builder
			.comment("If vitalized soil has a chance to revert to dirt on bulb growth.")
			.define("dirtReversion", true);
		
		RIGHT_CLICK_FARM = builder
			.comment("If bulbs are harvested by a right click.")
			.define("rightClickHarvest", true);
		
		DISABLED_BULBS = builder
			.comment("A list of disabled default bulb types. Names must match the enum types listed at https://github.com/Shadows-of-Fire/Attained-Drops-2/blob/master/src/main/java/shadows/attained/blocks/DefaultTypes.java")
			.defineList("disabledBulbs", List.of(), obj -> obj instanceof String);
		
		builder.pop();
		
		COMMON_SPEC = builder.build();
	}

	public static void loadConfig() {
		disabledBulbs.clear();
		for (String s : DISABLED_BULBS.get()) {
			try {
				DefaultTypes t = DefaultTypes.valueOf(s);
				if (t != DefaultTypes.NONE) {
					disabledBulbs.add(t);
				}
			} catch (Exception e) {
				AttainedDrops.LOGGER.error("Error disabling bulb type " + s + " as it does not exist!");
				e.printStackTrace();
			}
		}
	}

}