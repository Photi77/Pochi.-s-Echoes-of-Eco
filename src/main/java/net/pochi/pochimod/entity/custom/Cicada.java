package net.pochi.pochimod.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.pochi.pochimod.entity.custom.base.RestingFlyer;
import net.pochi.pochimod.sound.ModSounds;

import javax.annotation.Nullable;

/** セミ。横の壁（木の幹など）にとまって鳴き、プレイヤーが近づくと飛び立つ。飛び方は {@link RestingFlyer} */
public class Cicada extends RestingFlyer {

    public Cicada(EntityType<? extends Cicada> type, Level level) {
        super(type, level);
    }

    @Override
    protected String animationPrefix() {
        return "animation.model";
    }

    /** 壁にとまるので、ブロックの上端に合わせる */
    @Override
    protected double restingY() {
        return (double) Mth.floor(this.getY()) + 1.0D - (double) this.getBbHeight();
    }

    @Nullable
    @Override
    public SoundEvent getAmbientSound() {
        if (this.isResting()) {
            return this.random.nextInt(4) != 0 ? null : ModSounds.CICADA_AMBIENT.get();
        }
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CICADA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CICADA_DEATH.get();
    }

    /** 東西南北のどれかが固いブロックなら休み、プレイヤーが 1 ブロック以内に来たら飛び立つ */
    @Override
    protected void restOrFly(ServerLevel level) {
        BlockPos blockpos = this.blockPosition();
        BlockPos blockpos1 = blockpos.east();
        BlockPos blockpos2 = blockpos.west();
        BlockPos blockpos3 = blockpos.south();
        BlockPos blockpos4 = blockpos.north();
        if (this.isResting()) {
            boolean silent = this.isSilent();
            if (this.level().getBlockState(blockpos1).isRedstoneConductor(this.level(), blockpos)
                    || this.level().getBlockState(blockpos2).isRedstoneConductor(this.level(), blockpos)
                    || this.level().getBlockState(blockpos3).isRedstoneConductor(this.level(), blockpos)
                    || this.level().getBlockState(blockpos4).isRedstoneConductor(this.level(), blockpos)) {
                if (level.getNearestPlayer(BAT_RESTING_TARGETING, this) != null) {
                    this.setResting(false);
                    if (silent) {
                        this.level().levelEvent((Player) null, 1025, blockpos, 0);
                    }
                }
            } else {
                this.setResting(false);
                if (silent) {
                    this.level().levelEvent((Player) null, 1025, blockpos, 0);
                }
            }
        } else {
            this.flyAround();
            if (this.random.nextInt(100) == 0 && this.level().getBlockState(blockpos1).isRedstoneConductor(this.level(), blockpos1)
                    || this.random.nextInt(100) == 0 && this.level().getBlockState(blockpos2).isRedstoneConductor(this.level(), blockpos2)
                    || this.random.nextInt(100) == 0 && this.level().getBlockState(blockpos3).isRedstoneConductor(this.level(), blockpos3)
                    || this.random.nextInt(100) == 0 && this.level().getBlockState(blockpos4).isRedstoneConductor(this.level(), blockpos4)) {
                this.setResting(true);
            }
        }
    }
}
