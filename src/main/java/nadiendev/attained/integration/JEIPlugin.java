package nadiendev.attained.integration;

import java.util.ArrayList;
import java.util.List;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.AttainedRegistry;
import nadiendev.attained.api.IAttainedType;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.blocks.DefaultTypes;

@JeiPlugin
public class JEIPlugin implements IModPlugin {

	static ResourceLocation PLUGIN_ID = ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "plugin");

	@Override
	public ResourceLocation getPluginUid() {
		return PLUGIN_ID;
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		registration.addRecipeCategories(new AttainedCategory(registration.getJeiHelpers().getGuiHelper()));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		// Add ingredient info
		registration.addIngredientInfo(
			AttainedRegistry.LIFE_ESSENCE.get(),
			Component.translatable("jei.attained_drops.desc.essence")
		);
		
		registration.addIngredientInfo(
			PlantingRegistry.SOILS.get(DefaultTypes.NONE).asItem(),
			Component.translatable("jei.attained_drops.desc.vitalized")
		);
		
		registration.addIngredientInfo(
			AttainedRegistry.VITALITY_SPREADER.get(),
			Component.translatable("jei.attained_drops.desc.planter")
		);
		
		// Add recipes
		List<IAttainedType> recipes = new ArrayList<>(PlantingRegistry.BULBS.keySet());
		registration.addRecipes(AttainedCategory.RECIPE_TYPE, recipes);
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		registration.addRecipeCatalyst(
			new ItemStack(AttainedRegistry.SEED.get()),
			AttainedCategory.RECIPE_TYPE
		);
		
		registration.addRecipeCatalyst(
			new ItemStack(PlantingRegistry.SOILS.get(DefaultTypes.NONE)),
			AttainedCategory.RECIPE_TYPE
		);
	}

}