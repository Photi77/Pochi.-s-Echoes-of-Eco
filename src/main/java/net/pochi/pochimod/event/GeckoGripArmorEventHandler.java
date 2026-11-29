package net.pochi.pochimod.event;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.ai.WallSurfaceHelper;
import net.pochi.pochimod.item.custom.armor.GeckoGripBoots;

@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class GeckoGripArmorEventHandler {

    private static boolean hasGeckoBoots(Player player) {
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        return boots.getItem() instanceof GeckoGripBoots;
    }

    /**
     * PlayerTickEvent.Pre はクライアント・サーバー両方で発火する。
     * エフェクト同期の遅延を避けるため、直接ブーツ装備をチェックする。
     *
     * 処理:
     *  1. travel() が後から加えるバニラ重力(0.08/tick↓)を相殺
     *  2. 検出した面へ向かう接着力を加算
     *  3. fallDistance をリセットして落下ダメージを防止
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (!hasGeckoBoots(player)) return;

        // ジャンプ入力中（Space）は壁から即座に離脱 → 接着力・重力相殺を一切行わない
        if (player.jumping) return;

        Direction face = WallSurfaceHelper.detectSurface(player);
        if (face == Direction.DOWN) return;

        Vec3 normal = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
        Vec3 motion = player.getDeltaMovement();

        // travel() が後で加えるバニラ重力(-0.08/tick)を先に打ち消す（全方向共通）
        motion = new Vec3(motion.x, motion.y + 0.08, motion.z);

        // 面へ向かう接着力を加算
        player.setDeltaMovement(motion.add(normal.scale(0.10)));
        player.fallDistance = 0;
    }

    /**
     * PlayerTickEvent.Post（travel() 実行後）で速度を壁面に射影する。
     *
     * 処理:
     *  - 壁から離れる方向（法線の外向き）の速度成分を除去
     *    → WASDが自然に壁面上の移動として機能する
     *  - fallDistance リセット（落下ダメージ防止）
     *
     * 壁面移動のコツ:
     *  - 視線を壁面に沿わせて W/S/A/D → 壁面上を水平移動
     *  - Space → 壁を上方向に登る
     *  - 視線を上に向けて W → 斜め上に移動（ピッチはXZ平面移動に反映されないが Spaceで補える）
     */
    @SubscribeEvent
    public static void onPlayerTickPost(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!hasGeckoBoots(player)) return;

        // ジャンプ中は射影しない（自然落下に移行させる）
        if (player.jumping) return;

        Direction face = WallSurfaceHelper.detectSurface(player);
        if (face == Direction.DOWN) return;

        Vec3 normal = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
        Vec3 motion = player.getDeltaMovement();

        // 法線方向の速度成分（正 = 壁へ向かう、負 = 壁から離れる）
        double normalComp = motion.dot(normal);

        // 壁から離れる向きの速度を除去（壁面から脱落しない）
        if (normalComp < 0) {
            motion = motion.subtract(normal.scale(normalComp));
        }

        player.setDeltaMovement(motion);
        player.fallDistance = 0;
    }

    /** 壁歩き中の落下ダメージキャンセル */
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && hasGeckoBoots(player)) {
            Direction face = WallSurfaceHelper.detectSurface(player);
            if (face != Direction.DOWN) event.setCanceled(true);
        }
    }
}
