package org.uplevel.analog.content.redstone;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum CalculatorMode implements StringRepresentable {
    ADD("add"),
    SUBTRACT("subtract"),
    MULTIPLY("multiply"),
    DIVIDE("divide");

    private final String name;

    CalculatorMode(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.name;
    }
}
