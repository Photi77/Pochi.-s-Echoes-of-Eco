package net.pochi.pochimod.item.custom.armor;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * 装備している間、毎 tick 働く効果。防具のアイテムに実装すると、{@link ArmorEffectHandler} がサーバー側で呼ぶ。
 */
public interface ArmorEffect {

    /**
     * 効果を働かせるかどうか。装備している部位ごとに呼ばれる。
     * 4部位そろえる効果は、1部位だけで true を返し、二重に働かないようにする。
     */
    default boolean isActive(ServerPlayer player, EquipmentSlot slot) {
        return true;
    }

    void tick(ServerPlayer player, State state);

    /** プレイヤーごとの状態 */
    final class State {
        private boolean jumpHeld;
        private boolean jumpPressed;
        /** 効果の残り時間 */
        public int effectTime;
        /** 空中で跳んだかどうかなど、効果ごとの回数 */
        public int count;

        void updateInput(ServerPlayer player) {
            boolean held = player.getLastClientInput().jump();
            this.jumpPressed = held && !this.jumpHeld;
            this.jumpHeld = held;
        }

        /** ジャンプキーを押している */
        public boolean isJumpHeld() {
            return jumpHeld;
        }

        /** この tick でジャンプキーを押した */
        public boolean isJumpPressed() {
            return jumpPressed;
        }
    }
}
