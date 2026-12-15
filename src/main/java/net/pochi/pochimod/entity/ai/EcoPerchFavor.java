package net.pochi.pochimod.entity.ai;

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * 新しい AI（eco）で飛ぶ動物が、とまる・眠る場所を選ぶときに、近くを選びたい場所を持つ動物に付ける。
 * たとえばフクロウは、育てられる苗木の近くの木にとまる（とまっている間に、体の処理が苗木を育てる）。
 */
public interface EcoPerchFavor {
    /** 近くにとまりたい場所。無ければ null */
    @Nullable
    BlockPos favoredSpot();

    /** その場所から何ブロック以内にとまりたいか */
    int favoredRange();
}
