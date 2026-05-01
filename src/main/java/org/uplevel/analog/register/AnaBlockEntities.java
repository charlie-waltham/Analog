package org.uplevel.analog.register;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import org.uplevel.analog.Analog;
import org.uplevel.analog.content.redstone.CalculatorBlockEntity;

public class AnaBlockEntities {
    private static final CreateRegistrate registrate = Analog.registrate.get();

    public static BlockEntityEntry<CalculatorBlockEntity> calculator = registrate
            .blockEntity("analog_calculator", CalculatorBlockEntity::new)
            .validBlock(AnaBlocks.calculator)
            .register();

    public static void register() {

    }
}
