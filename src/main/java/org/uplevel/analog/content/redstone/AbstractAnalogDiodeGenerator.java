package org.uplevel.analog.content.redstone;

import com.simibubi.create.content.redstone.diodes.AbstractDiodeGenerator;
import com.tterrag.registrate.providers.DataGenContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.uplevel.analog.Analog;

/// Modifies AbstractDiodeGenerator to work for this mod namespace.
public abstract class AbstractAnalogDiodeGenerator extends AbstractDiodeGenerator {
    @Override
    protected ResourceLocation existing(String name) {
        return ResourceLocation.fromNamespaceAndPath(Analog.MODID, "block/diodes/" + name);
    }

    @Override
    protected <T extends Block> ResourceLocation texture(DataGenContext<Block, T> ctx, String name) {
        return ResourceLocation.fromNamespaceAndPath(Analog.MODID, "block/diodes/" + ctx.getName() + "/" + name);
    }
}
