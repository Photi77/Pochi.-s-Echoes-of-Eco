package net.pochi.pochimod.bestiary;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.advancement.ModCriteriaTriggers;
import net.pochi.pochimod.attachment.ModAttachments;
import net.pochi.pochimod.entity.custom.HermitCrab;
import net.pochi.pochimod.item.ModItems;

import java.util.Optional;

/**
 * 図鑑の登録。
 * <p>
 * 図鑑をオフハンドに持ち、望遠鏡をのぞいて動物を見ると、その動物が図鑑に載る。
 * サーバーで数 tick ごとに視線の先を調べる。ブロックに隠れた動物は見えない（水は透ける）。
 * ヤドカリをのぞいたときは、図鑑がなくても背負えるブロックをアクションバーに出す。
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public final class BestiaryEvents {

    /** 望遠鏡で見分けられる距離（ブロック） */
    private static final double SCAN_RANGE = 64.0;
    /** 調べる間隔（tick） */
    private static final int SCAN_INTERVAL = 4;
    /** 小さい動物（ハエなど）でも当てやすいよう、当たり判定を広げる量 */
    private static final double HIT_MARGIN = 0.3;

    private BestiaryEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % SCAN_INTERVAL != 0) return;
        if (!player.isScoping()) return;

        LivingEntity target = findLookedAt(player);
        if (target == null) return;

        if (player.getOffhandItem().is(ModItems.BESTIARY.get())) {
            BestiaryEntry entry = BestiaryRegistry.find(target.getType());
            // 登録できた tick は「図鑑に登録した」を見せたいので、下の表示で上書きしない
            if (entry != null && discover(player, entry)) return;
        }

        // ヤドカリは、図鑑がなくても望遠鏡でのぞくと背負えるブロックがわかる
        if (target instanceof HermitCrab crab) {
            player.sendOverlayMessage(crab.carriableInfo());
        }
    }

    /** ログインしたとき、実績を今の登録数で調べ直す（図鑑に動物が増えた・減ったとき用） */
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModCriteriaTriggers.BESTIARY.get().trigger(player, player.getData(ModAttachments.BESTIARY));
        }
    }

    /** 図鑑に載せる。新しく載ったら true */
    public static boolean discover(ServerPlayer player, BestiaryEntry entry) {
        BestiaryData data = player.getData(ModAttachments.BESTIARY);
        if (!data.discover(entry.id())) return false;

        player.syncData(ModAttachments.BESTIARY);
        player.sendOverlayMessage(Component.translatable("bestiary.pochimod.registered",
                entry.type().get().getDescription()).withStyle(ChatFormatting.GREEN));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
        ModCriteriaTriggers.BESTIARY.get().trigger(player, data);
        return true;
    }

    /** 視線の先にいるいちばん近い生き物。ブロックの向こうは見ない */
    private static LivingEntity findLookedAt(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(SCAN_RANGE));

        // 水の中の生き物も見えるよう、液体は無視してブロックだけで遮る
        var blockHit = player.level().clip(new ClipContext(eye, end,
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        if (blockHit.getType() != HitResult.Type.MISS) end = blockHit.getLocation();

        AABB searchBox = new AABB(eye, end).inflate(1.0);
        LivingEntity nearest = null;
        double nearestDist = Double.MAX_VALUE;
        for (Entity entity : player.level().getEntities(player, searchBox,
                e -> e instanceof LivingEntity && e.isAlive() && !(e instanceof Player))) {
            AABB box = entity.getBoundingBox().inflate(HIT_MARGIN + entity.getPickRadius());
            Optional<Vec3> hit = box.contains(eye) ? Optional.of(eye) : box.clip(eye, end);
            if (hit.isEmpty()) continue;
            double dist = eye.distanceToSqr(hit.get());
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = (LivingEntity) entity;
            }
        }
        return nearest;
    }

    // ---- デバッグ用コマンド（OP のみ） ----

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("bestiary")
                .requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("unlockall").executes(BestiaryEvents::unlockAll))
                .then(Commands.literal("reset").executes(BestiaryEvents::reset)));
    }

    private static int unlockAll(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        BestiaryData data = player.getData(ModAttachments.BESTIARY);
        int added = 0;
        for (BestiaryEntry entry : BestiaryRegistry.entries()) {
            if (data.discover(entry.id())) added++;
        }
        player.syncData(ModAttachments.BESTIARY);
        ModCriteriaTriggers.BESTIARY.get().trigger(player, data);
        int count = added;
        ctx.getSource().sendSuccess(() -> Component.literal("図鑑に " + count + " 種を登録しました"), false);
        return count;
    }

    private static int reset(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        player.getData(ModAttachments.BESTIARY).clear();
        player.syncData(ModAttachments.BESTIARY);
        ctx.getSource().sendSuccess(() -> Component.literal("図鑑の登録を消しました（実績はそのまま）"), false);
        return 1;
    }
}
