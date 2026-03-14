package nadiendev.attained.datagen.providers;

import nadiendev.attained.AttainedDrops;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.blocks.CustomBulbType;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class AttainedItemModelProvider extends ItemModelProvider {

    public AttainedItemModelProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, AttainedDrops.MODID, exFileHelper);
    }

    private ModelFile unchecked(String loc) {
        return new ModelFile.UncheckedModelFile(loc);
    }

    private void bulbItem(String registryName, String sideTex, String topTex) {
        // El item se registra con el mismo nombre que el bloque: "bulb_{type}"
        getBuilder(registryName)
                .parent(unchecked("attained_drops:block/bulb"))
                .texture("side", sideTex)
                .texture("top",  topTex);
    }

    @Override
    protected void registerModels() {

        // ITEMS PLANOS
        getBuilder("seed")
                .parent(unchecked("minecraft:item/generated"))
                .texture("layer0", "attained_drops:item/seed");
        getBuilder("life_essence")
                .parent(unchecked("minecraft:item/generated"))
                .texture("layer0", "attained_drops:item/life_essence");

        // VITALITY SPREADER
        getBuilder("vitality_spreader")
                .parent(unchecked("attained_drops:block/vitality_spreader"));

        // SOILS — registry name: "soil_{type}"
        getBuilder("soil_none")               .parent(unchecked("attained_drops:block/soil_none"));
        getBuilder("soil_blaze")              .parent(unchecked("attained_drops:block/soil_blaze"));
        getBuilder("soil_pearl")              .parent(unchecked("attained_drops:block/soil_pearl"));
        getBuilder("soil_bone")               .parent(unchecked("attained_drops:block/soil_bone"));
        getBuilder("soil_slime")              .parent(unchecked("attained_drops:block/soil_slime"));
        getBuilder("soil_flesh")              .parent(unchecked("attained_drops:block/soil_flesh"));
        getBuilder("soil_tear")               .parent(unchecked("attained_drops:block/soil_tear"));
        getBuilder("soil_gunpowder")          .parent(unchecked("attained_drops:block/soil_gunpowder"));
        getBuilder("soil_string")             .parent(unchecked("attained_drops:block/soil_string"));
        getBuilder("soil_eye")                .parent(unchecked("attained_drops:block/soil_eye"));
        getBuilder("soil_prismarine")         .parent(unchecked("attained_drops:block/soil_prismarine"));
        getBuilder("soil_wither")             .parent(unchecked("attained_drops:block/soil_wither"));
        getBuilder("soil_shulker")            .parent(unchecked("attained_drops:block/soil_shulker"));
        getBuilder("soil_leather")            .parent(unchecked("attained_drops:block/soil_leather"));
        getBuilder("soil_feather")            .parent(unchecked("attained_drops:block/soil_feather"));
        getBuilder("soil_prismarine_crystal") .parent(unchecked("attained_drops:block/soil_prismarine_crystal"));

        // Custom soils
        PlantingRegistry.SOIL_HOLDERS.forEach((type, holder) -> {
            if (type instanceof CustomBulbType) {
                String name = type.name().toLowerCase();
                getBuilder("soil_" + name).parent(unchecked("attained_drops:block/soil_" + name));
            }
        });

        // BULBS — registry name: "bulb_{type}"
        bulbItem("bulb_blaze",              "attained_drops:block/bulbs/side0",  "attained_drops:block/bulbs/top0");
        bulbItem("bulb_pearl",              "attained_drops:block/bulbs/side1",  "attained_drops:block/bulbs/top1");
        bulbItem("bulb_bone",               "attained_drops:block/bulbs/side2",  "attained_drops:block/bulbs/top2");
        bulbItem("bulb_slime",              "attained_drops:block/bulbs/side3",  "attained_drops:block/bulbs/top3");
        bulbItem("bulb_flesh",              "attained_drops:block/bulbs/side4",  "attained_drops:block/bulbs/top4");
        bulbItem("bulb_tear",               "attained_drops:block/bulbs/side5",  "attained_drops:block/bulbs/top5");
        bulbItem("bulb_gunpowder",          "attained_drops:block/bulbs/side6",  "attained_drops:block/bulbs/top6");
        bulbItem("bulb_string",             "attained_drops:block/bulbs/side7",  "attained_drops:block/bulbs/top7");
        bulbItem("bulb_eye",                "attained_drops:block/bulbs/side8",  "attained_drops:block/bulbs/top8");
        bulbItem("bulb_prismarine",         "attained_drops:block/bulbs/side9",  "attained_drops:block/bulbs/top9");
        bulbItem("bulb_wither",             "attained_drops:block/bulbs/side10", "attained_drops:block/bulbs/top10");
        bulbItem("bulb_shulker",            "attained_drops:block/bulbs/side11", "attained_drops:block/bulbs/top11");
        bulbItem("bulb_leather",            "attained_drops:block/bulbs/side12", "attained_drops:block/bulbs/top12");
        bulbItem("bulb_feather",            "attained_drops:block/bulbs/side13", "attained_drops:block/bulbs/top13");
        bulbItem("bulb_prismarine_crystal", "attained_drops:block/bulbs/side14", "attained_drops:block/bulbs/top14");

        // Custom bulbs
        PlantingRegistry.BULB_HOLDERS.forEach((type, holder) -> {
            if (type instanceof CustomBulbType) {
                String name = type.name().toLowerCase();
                bulbItem("bulb_" + name,
                        "attained_drops:block/bulbs/side_colorless",
                        "attained_drops:block/bulbs/top_colorless");
            }
        });
    }
}