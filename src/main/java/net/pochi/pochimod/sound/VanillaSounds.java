package net.pochi.pochimod.sound;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.chicken.ChickenSoundVariants;
import net.minecraft.world.entity.animal.cow.CowSoundVariants;
import net.minecraft.world.entity.animal.feline.CatSoundVariants;
import net.minecraft.world.entity.animal.pig.PigSoundVariants;

/**
 * 26.1 でサウンドバリアントに移ったバニラの鳴き声（大人・従来の音）。
 * 1.21.11 の SoundEvents.PIG_AMBIENT などと同じ音。
 */
public final class VanillaSounds {
    private VanillaSounds() {}

    public static final SoundEvent PIG_AMBIENT = SoundEvents.PIG_SOUNDS.get(PigSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().orElseThrow().value();
    public static final SoundEvent PIG_HURT = SoundEvents.PIG_SOUNDS.get(PigSoundVariants.SoundSet.CLASSIC).adultSounds().hurtSound().orElseThrow().value();
    public static final SoundEvent PIG_DEATH = SoundEvents.PIG_SOUNDS.get(PigSoundVariants.SoundSet.CLASSIC).adultSounds().deathSound().orElseThrow().value();
    public static final SoundEvent PIG_STEP = SoundEvents.PIG_SOUNDS.get(PigSoundVariants.SoundSet.CLASSIC).adultSounds().stepSound().orElseThrow().value();

    public static final SoundEvent COW_AMBIENT = SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).ambientSound().orElseThrow().value();
    public static final SoundEvent COW_HURT = SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).hurtSound().orElseThrow().value();
    public static final SoundEvent COW_DEATH = SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).deathSound().orElseThrow().value();

    public static final SoundEvent CAT_AMBIENT = SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().orElseThrow().value();
    public static final SoundEvent CAT_HURT = SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().hurtSound().orElseThrow().value();
    public static final SoundEvent CAT_DEATH = SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().deathSound().orElseThrow().value();

    public static final SoundEvent CHICKEN_HURT = SoundEvents.CHICKEN_SOUNDS.get(ChickenSoundVariants.SoundSet.CLASSIC).adultSounds().hurtSound().orElseThrow().value();
    public static final SoundEvent CHICKEN_DEATH = SoundEvents.CHICKEN_SOUNDS.get(ChickenSoundVariants.SoundSet.CLASSIC).adultSounds().deathSound().orElseThrow().value();
    public static final SoundEvent CHICKEN_STEP = SoundEvents.CHICKEN_SOUNDS.get(ChickenSoundVariants.SoundSet.CLASSIC).adultSounds().stepSound().orElseThrow().value();
}
