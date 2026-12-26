package com.possible_triangle.create_jetpack.flight;

public record FlightInputState(
    boolean engineActive,
    boolean hoverActive,
    boolean up,
    boolean down,
    boolean forward,
    boolean backward,
    boolean left,
    boolean right
) {
    public static final FlightInputState EMPTY = new FlightInputState(
        false, false, false, false, false, false, false, false
    );

    public byte toByte() {
        int mask = 0;
        if (engineActive) mask |= 1;
        if (hoverActive) mask |= 1 << 1;
        if (up) mask |= 1 << 2;
        if (down) mask |= 1 << 3;
        if (forward) mask |= 1 << 4;
        if (backward) mask |= 1 << 5;
        if (left) mask |= 1 << 6;
        if (right) mask |= 1 << 7;
        return (byte) mask;
    }

    public static FlightInputState fromByte(byte mask) {
        return new FlightInputState(
            (mask & 1) != 0,
            (mask & (1 << 1)) != 0,
            (mask & (1 << 2)) != 0,
            (mask & (1 << 3)) != 0,
            (mask & (1 << 4)) != 0,
            (mask & (1 << 5)) != 0,
            (mask & (1 << 6)) != 0,
            (mask & (1 << 7)) != 0
        );
    }
}
