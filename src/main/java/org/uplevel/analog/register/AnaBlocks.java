package org.uplevel.analog.register;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.Blocks;
import org.uplevel.analog.Analog;
import org.uplevel.analog.content.redstone.CalculatorBlock;
import org.uplevel.analog.content.redstone.CalculatorGenerator;

import static com.simibubi.create.foundation.data.ModelGen.customItemModel;

public class AnaBlocks {
    private static final CreateRegistrate registrate = Analog.registrate.get();
    static {
        registrate.setCreativeTab(Analog.BASE_CREATIVE_TAB);
    }

    public static BlockEntry<CalculatorBlock> calculator = registrate.block("analog_calculator", CalculatorBlock::new)
            .initialProperties(() -> Blocks.REPEATER)
            .lang("Analog Calculator")
            .blockstate(new CalculatorGenerator()::generate)
            .item()
            .transform(customItemModel("diodes", "analog_calculator"))
            .register();

    public static void register() {

    }
}
