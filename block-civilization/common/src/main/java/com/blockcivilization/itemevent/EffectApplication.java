package com.blockcivilization.itemevent;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

public class EffectApplication {
    public final Holder<MobEffect> effect;
    public final int duration;
    public final int amplifier;

    public EffectApplication(Holder<MobEffect> effect, int duration) {
        this(effect, duration, 0);
    }

    public EffectApplication(Holder<MobEffect> effect, int duration, int amplifier) {
        this.effect = effect;
        this.duration = duration;
        this.amplifier = amplifier;
    }
}
