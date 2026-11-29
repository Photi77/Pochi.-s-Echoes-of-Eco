package net.pochi.pochimod.event;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.ai.WallSurfaceHelper;
import net.pochi.pochimod.item.custom.armor.GeckoGripBoots;

@EventBusSubscriber(modid = PochiMod.MOD_ID, value = Dist.CLIENT)
public class GeckoGripClientEvents {

    private static boolean hasGeckoBoots(Player player) {
        return player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof GeckoGripBoots;
    }

    /**
     * 垂直壁面上での WASD 入力を「視線方向を基準にした壁面ローカル移動」に変換する（クライアント専用）。
     *
     * アルゴリズム:
     *  1. getLookAngle() を壁面に射影して "壁上の前方向 (wallForward)" を計算
     *       wallForward = lookAngle - normal * (lookAngle・normal)
     *  2. "壁上の右方向 (wallRight)" = normal × wallForward
     *  3. WASD 入力 (zza, xxa) から移動方向ベクトルを合成
     *       moveDir = wallForward * forward + wallRight * (-strafe)
     *  4. 法線方向成分（接着力）を保持したまま接線方向速度をセット
     *  5. zza・xxa を 0 にして travel() の vanilla WASD 移動をキャンセル
     *
     * 結果: 地面と同じ感覚で「視線方向が前」として WASD 操作が可能。
     *   例: 壁を見上げながら W → 壁を上に登る
     *       横を向いて W → 壁面を横断
     *       A/D     → 視線に対して左右
     * 天井（UP/DOWN）は vanilla 挙動を維持。
     */
    @SubscribeEvent
    public static void onPlayerTickPre(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (!hasGeckoBoots(player)) return;

        Direction face = WallSurfaceHelper.detectSurface(player);
        // 垂直壁のみ対象（床・天井は vanilla の動きを維持）
        if (face == Direction.DOWN || face == Direction.UP) return;

        // ジャンプ（Space キー）で壁から即座に離脱
        if (net.minecraft.client.Minecraft.getInstance().options.keyJump.isDown()) return;

        float forward = player.zza; // +1 = W, -1 = S
        float strafe  = player.xxa; // +1 = A（左）, -1 = D（右）

        Vec3 normal = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());

        // 入力なし → 接線速度を即座にゼロ（慣性なし・ピタ止まり）
        if (forward == 0 && strafe == 0) {
            Vec3 cur = player.getDeltaMovement();
            double nc = cur.dot(normal);
            player.setDeltaMovement(normal.scale(nc)); // 法線成分（接着力）のみ保持
            return;
        }

        // 視線を壁面に射影 → 壁上の「前方向」
        Vec3 look = player.getLookAngle();
        Vec3 wallForward = look.subtract(normal.scale(look.dot(normal)));
        if (wallForward.lengthSqr() < 1e-4) {
            // 壁に真正面（視線が法線方向）の場合: 世界 +Y を前方向にフォールバック
            wallForward = new Vec3(0, 1, 0);
        } else {
            wallForward = wallForward.normalize();
        }

        // 右方向 = 法線 × 前方向（右手系で壁面上の右ベクトル）
        Vec3 wallRight = normal.cross(wallForward).normalize();

        // 移動方向を合成（-strafe: vanilla の xxa 正 = 左 を反転）
        Vec3 moveDir = wallForward.scale(forward).add(wallRight.scale(-strafe));
        if (moveDir.lengthSqr() < 1e-4) return;
        moveDir = moveDir.normalize();

        double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        if (player.isSprinting()) speed *= 1.3;

        // 現在の deltaMovement から法線成分（接着力）を取り出し、
        // 接線成分のみを新しい移動方向に置き換える（スムーズな速度設定）
        Vec3 current = player.getDeltaMovement();
        double normalComp = current.dot(normal);
        Vec3 newMotion = normal.scale(normalComp)          // 法線成分（接着）を保持
                .add(moveDir.scale(speed * 1.5));          // 接線成分を設定

        player.setDeltaMovement(newMotion);
        player.zza = 0; // travel() の前後移動をキャンセル
        player.xxa = 0; // travel() の左右移動をキャンセル
    }

    //@SubscribeEvent
    //public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
    //    Player player = event.getPlayer();
    //    if (!hasGeckoBoots(player)) return;
    //    Direction face = WallSurfaceHelper.detectSurface(player);
    //    if (face == Direction.DOWN) return;
    //    WallSurfaceHelper.applyFaceRotation(event.getPoseStack(), face);
    //}
}
