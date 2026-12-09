package net.pochi.pochimod.item.custom.weapon;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.pochi.pochimod.entity.projectile.JawChainProjectileEntity;

public class CrocodileJawChainItem extends Item {

    private static final int COOLDOWN_TICKS = 100;
    private static final int DURABILITY_COST = 15;

    public CrocodileJawChainItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        // クールダウン中（getCooldowns() を使うことでクライアントにも正しく表示される）
        if (player.getCooldowns().isOnCooldown(itemStack)) {
            if (level.isClientSide()) {
                level.playSound(player, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.5F, 1.0F);
            }
            return InteractionResult.PASS;
        }

        // 耐久値チェック
        if (itemStack.getDamageValue() + DURABILITY_COST > itemStack.getMaxDamage()) {
            if (level.isClientSide()) {
                level.playSound(player, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 0.5F, 1.0F);
            }
            return InteractionResult.FAIL;
        }

        // サーバー側でのみ処理
        if (!level.isClientSide()) {
            JawChainProjectileEntity jawChain = new JawChainProjectileEntity(level, player);
            jawChain.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(jawChain);

            itemStack.hurtAndBreak(DURABILITY_COST, player, hand == InteractionHand.MAIN_HAND ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
            player.awardStat(Stats.ITEM_USED.get(this));
        }

        // クールダウン設定（両側で呼ぶことでクライアントのUIにも反映される）
        player.getCooldowns().addCooldown(itemStack, COOLDOWN_TICKS);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.IRON_GOLEM_ATTACK, SoundSource.PLAYERS,
                1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);

        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
