package com.moonwatch.slendytubbies.sanity;

public enum SanityThreshold {
    STABLE, TIRED, INSOMNIA, CRITICAL, COLLAPSE;

    public static SanityThreshold of(float v) {
        if (v >= 70) return STABLE;
        if (v >= 45) return TIRED;
        if (v >= 25) return INSOMNIA;
        if (v >= 10) return CRITICAL;
        return COLLAPSE;
    }
}
