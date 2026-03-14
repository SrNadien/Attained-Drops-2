package nadiendev.attained.datagen.providers;

import nadiendev.attained.AttainedDrops;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.blocks.BlockPlant;
import nadiendev.attained.blocks.CustomBulbType;
import nadiendev.attained.blocks.DefaultTypes;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class AttainedBlockModelProvider extends BlockStateProvider {

    public AttainedBlockModelProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, AttainedDrops.MODID, exFileHelper);
    }

    private ModelFile unchecked(String loc) {
        return new ModelFile.UncheckedModelFile(loc);
    }

    @Override
    protected void registerStatesAndModels() {

        // ─────────────────────────────────────────────
        //  PLANT — AGE (0-7) × BULBS (0-4)
        //  Registry name: "plant"
        //  Blockstate: plant.json
        // ─────────────────────────────────────────────
        String[] plantTextures = {
                "attained_drops:block/plant/0",
                "attained_drops:block/plant/1",
                "attained_drops:block/plant/2",
                "attained_drops:block/plant/3",
                "attained_drops:block/plant/6", // stage 4 usa textura 6
                "attained_drops:block/plant/5",
                "attained_drops:block/plant/6",
                "attained_drops:block/plant/7"
        };

        ModelFile[] plantModels = new ModelFile[8];
        plantModels[0] = models().getBuilder("block/plant/0")
                .parent(unchecked("minecraft:block/cross"))
                .texture("cross", plantTextures[0]);
        for (int i = 1; i <= 7; i++) {
            plantModels[i] = models().getBuilder("block/plant/" + i)
                    .parent(unchecked("minecraft:block/crop"))
                    .texture("crop", plantTextures[i]);
        }

        VariantBlockStateBuilder variantBuilder = getVariantBuilder(AttainedDrops.PLANT.get());
        for (int age = 0; age <= 7; age++) {
            for (int bulbs = 0; bulbs <= 4; bulbs++) {
                variantBuilder
                        .partialState()
                        .with(CropBlock.AGE, age)
                        .with(BlockPlant.BULBS, bulbs)
                        .addModels(new ConfiguredModel(plantModels[age]));
            }
        }

        // ─────────────────────────────────────────────
        //  VITALITY SPREADER
        //  Registry name: "vitality_spreader"
        // ─────────────────────────────────────────────
        simpleBlock(AttainedDrops.VITALITY_SPREADER.get(),
                models().getBuilder("block/vitality_spreader")
                        .parent(unchecked("minecraft:block/cube_top"))
                        .texture("side", "minecraft:block/dirt")
                        .texture("top",  "attained_drops:block/spreader"));

        // ─────────────────────────────────────────────
        //  SOILS — registry: "soil_{type}" → blockstate: soil_{type}.json
        // ─────────────────────────────────────────────
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.NONE).get(),
                soilModel("block/soil_none",               "attained_drops:block/soil/0"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.BLAZE).get(),
                soilModel("block/soil_blaze",              "attained_drops:block/soil/1"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.PEARL).get(),
                soilModel("block/soil_pearl",              "attained_drops:block/soil/2"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.BONE).get(),
                soilModel("block/soil_bone",               "attained_drops:block/soil/3"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.SLIME).get(),
                soilModel("block/soil_slime",              "attained_drops:block/soil/4"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.FLESH).get(),
                soilModel("block/soil_flesh",              "attained_drops:block/soil/5"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.TEAR).get(),
                soilModel("block/soil_tear",               "attained_drops:block/soil/6"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.GUNPOWDER).get(),
                soilModel("block/soil_gunpowder",          "attained_drops:block/soil/7"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.STRING).get(),
                soilModel("block/soil_string",             "attained_drops:block/soil/8"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.EYE).get(),
                soilModel("block/soil_eye",                "attained_drops:block/soil/9"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.PRISMARINE).get(),
                soilModel("block/soil_prismarine",         "attained_drops:block/soil/10"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.WITHER).get(),
                soilModel("block/soil_wither",             "attained_drops:block/soil/11"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.SHULKER).get(),
                soilModel("block/soil_shulker",            "attained_drops:block/soil/12"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.LEATHER).get(),
                soilModel("block/soil_leather",            "attained_drops:block/soil/13"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.FEATHER).get(),
                soilModel("block/soil_feather",            "attained_drops:block/soil/14"));
        simpleBlock(PlantingRegistry.getSoilHolder(DefaultTypes.PRISMARINE_CRYSTAL).get(),
                soilModel("block/soil_prismarine_crystal", "attained_drops:block/soil/15"));

        // Custom soils
        PlantingRegistry.SOIL_HOLDERS.forEach((type, holder) -> {
            if (type instanceof CustomBulbType) {
                String name = type.name().toLowerCase();
                simpleBlock(holder.get(),
                        soilModel("block/soil_" + name, "attained_drops:block/soil/0"));
            }
        });

        // ─────────────────────────────────────────────
        //  BULBS — registry: "bulb_{type}" → blockstate: bulb_{type}.json
        // ─────────────────────────────────────────────
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.BLAZE).get(),
                bulbModel("block/bulb_blaze",              "attained_drops:block/bulbs/side0",  "attained_drops:block/bulbs/top0"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.PEARL).get(),
                bulbModel("block/bulb_pearl",              "attained_drops:block/bulbs/side1",  "attained_drops:block/bulbs/top1"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.BONE).get(),
                bulbModel("block/bulb_bone",               "attained_drops:block/bulbs/side2",  "attained_drops:block/bulbs/top2"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.SLIME).get(),
                bulbModel("block/bulb_slime",              "attained_drops:block/bulbs/side3",  "attained_drops:block/bulbs/top3"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.FLESH).get(),
                bulbModel("block/bulb_flesh",              "attained_drops:block/bulbs/side4",  "attained_drops:block/bulbs/top4"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.TEAR).get(),
                bulbModel("block/bulb_tear",               "attained_drops:block/bulbs/side5",  "attained_drops:block/bulbs/top5"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.GUNPOWDER).get(),
                bulbModel("block/bulb_gunpowder",          "attained_drops:block/bulbs/side6",  "attained_drops:block/bulbs/top6"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.STRING).get(),
                bulbModel("block/bulb_string",             "attained_drops:block/bulbs/side7",  "attained_drops:block/bulbs/top7"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.EYE).get(),
                bulbModel("block/bulb_eye",                "attained_drops:block/bulbs/side8",  "attained_drops:block/bulbs/top8"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.PRISMARINE).get(),
                bulbModel("block/bulb_prismarine",         "attained_drops:block/bulbs/side9",  "attained_drops:block/bulbs/top9"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.WITHER).get(),
                bulbModel("block/bulb_wither",             "attained_drops:block/bulbs/side10", "attained_drops:block/bulbs/top10"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.SHULKER).get(),
                bulbModel("block/bulb_shulker",            "attained_drops:block/bulbs/side11", "attained_drops:block/bulbs/top11"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.LEATHER).get(),
                bulbModel("block/bulb_leather",            "attained_drops:block/bulbs/side12", "attained_drops:block/bulbs/top12"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.FEATHER).get(),
                bulbModel("block/bulb_feather",            "attained_drops:block/bulbs/side13", "attained_drops:block/bulbs/top13"));
        simpleBlock(PlantingRegistry.getBulbHolder(DefaultTypes.PRISMARINE_CRYSTAL).get(),
                bulbModel("block/bulb_prismarine_crystal", "attained_drops:block/bulbs/side14", "attained_drops:block/bulbs/top14"));

        // Custom bulbs
        PlantingRegistry.BULB_HOLDERS.forEach((type, holder) -> {
            if (type instanceof CustomBulbType) {
                String name = type.name().toLowerCase();
                simpleBlock(holder.get(),
                        bulbModel("block/bulb_" + name,
                                "attained_drops:block/bulbs/side_colorless",
                                "attained_drops:block/bulbs/top_colorless"));
            }
        });
    }

    private BlockModelBuilder bulbModel(String path, String sideTex, String topTex) {
        return models().getBuilder(path)
                .parent(unchecked("attained_drops:block/bulb"))
                .texture("side", sideTex)
                .texture("top",  topTex);
    }

    private BlockModelBuilder soilModel(String path, String topTex) {
        return models().getBuilder(path)
                .parent(unchecked("minecraft:block/block"))
                .texture("particle", "minecraft:block/dirt")
                .texture("bottom",   "minecraft:block/dirt")
                .texture("top",      topTex)
                .texture("side",     "minecraft:block/dirt")
                .texture("overlay",  "minecraft:block/dirt")
                .element()
                    .from(0, 0, 0).to(16, 16, 16)
                    .face(Direction.DOWN)
                        .uvs(0, 0, 16, 16).texture("#bottom").cullface(Direction.DOWN).end()
                    .face(Direction.UP)
                        .uvs(0, 0, 16, 16).texture("#top").cullface(Direction.UP).tintindex(0).end()
                    .face(Direction.NORTH)
                        .uvs(0, 0, 16, 16).texture("#side").cullface(Direction.NORTH).end()
                    .face(Direction.SOUTH)
                        .uvs(0, 0, 16, 16).texture("#side").cullface(Direction.SOUTH).end()
                    .face(Direction.WEST)
                        .uvs(0, 0, 16, 16).texture("#side").cullface(Direction.WEST).end()
                    .face(Direction.EAST)
                        .uvs(0, 0, 16, 16).texture("#side").cullface(Direction.EAST).end()
                .end()
                .element()
                    .from(0, 0, 0).to(16, 16, 16)
                    .face(Direction.NORTH)
                        .uvs(0, 0, 16, 16).texture("#overlay").tintindex(0).cullface(Direction.NORTH).end()
                    .face(Direction.SOUTH)
                        .uvs(0, 0, 16, 16).texture("#overlay").tintindex(0).cullface(Direction.SOUTH).end()
                    .face(Direction.WEST)
                        .uvs(0, 0, 16, 16).texture("#overlay").tintindex(0).cullface(Direction.WEST).end()
                    .face(Direction.EAST)
                        .uvs(0, 0, 16, 16).texture("#overlay").tintindex(0).cullface(Direction.EAST).end()
                .end();
    }
}