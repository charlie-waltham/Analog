package org.uplevel.analog.content.redstone;

import com.tterrag.registrate.providers.DataGenContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;

import java.util.ArrayList;
import java.util.List;

public class CalculatorGenerator extends AbstractAnalogDiodeGenerator {
    @Override
    protected <T extends Block> List<ModelFile> createModels(DataGenContext<Block, T> ctx, BlockModelProvider prov) {
        List<ModelFile> models = new ArrayList<>(8);
        String name = ctx.getName();
        ResourceLocation base = existing(name);

        models.add(prov.withExistingParent(name + "_add", base));
        models.add(prov.withExistingParent(name + "_subtract", base)
                .texture("symbol", texture(ctx, "subtract")
        ));
        models.add(prov.withExistingParent(name + "_multiply", base)
                .texture("symbol", texture(ctx, "multiply")
        ));
        models.add(prov.withExistingParent(name + "_divide", base)
                .texture("symbol", texture(ctx, "divide")
        ));

        // Add powered variants
        for (int i = 0; i < 4; i++) {
            ResourceLocation unpowered = models.get(i).getLocation();
            models.add(prov.withExistingParent(unpowered + "_powered", unpowered)
                    .texture("torch", poweredTorch())
            );
        }

        return models;
    }

    @Override
    protected int getModelIndex(BlockState state) {
        return (state.getValue(CalculatorBlock.POWERED) ? 4 : 0) + state.getValue(CalculatorBlock.MODE).ordinal();
    }
}
