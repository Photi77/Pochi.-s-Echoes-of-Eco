package net.pochi.pochimod.entity.projectile;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.entity.ModEntityTypes;

public class WebHookProjectile extends ThrowableItemProjectile {

    private static final EntityDataAccessor<Boolean> IS_ATTACHED =
            SynchedEntityData.defineId(WebHookProjectile.class, EntityDataSerializers.BOOLEAN);
    // Synced so the client can read rope length for client-side physics
    private static final EntityDataAccessor<Float> ROPE_LENGTH =
            SynchedEntityData.defineId(WebHookProjectile.class, EntityDataSerializers.FLOAT);

    private int flightTicks = 0;

    private static final int MAX_FLIGHT_TICKS = 50;
    public static final float PUMP_STRENGTH = 0.06F;
    public static final float MAX_SWING_SPEED = 1.8F;
    private static final float REEL_SPEED = 0.3F;    // rope length shrink per tick (server)
    public static final float REEL_PULL_SPEED = 0.5F; // inward velocity per tick (client)
    public static final float MIN_ROPE = 2.5F;

    public WebHookProjectile(EntityType<? extends WebHookProjectile> type, Level level) {
        super(type, level);
    }

    public WebHookProjectile(Level level, LivingEntity shooter) {
        super(ModEntityTypes.WEB_HOOK.get(), shooter, level, new net.minecraft.world.item.ItemStack(Items.STRING));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_ATTACHED, false);
        builder.define(ROPE_LENGTH, 10.0F);
    }

    public boolean isAttached() {
        return this.entityData.get(IS_ATTACHED);
    }

    public float getRopeLength() {
        return this.entityData.get(ROPE_LENGTH);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.STRING;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    // Override to prevent ThrowableProjectile from auto-discarding on hit
    @Override
    protected void onHit(HitResult hitResult) {
        HitResult.Type type = hitResult.getType();
        if (type == HitResult.Type.ENTITY) {
            this.onHitEntity((EntityHitResult) hitResult);
        } else if (type == HitResult.Type.BLOCK) {
            this.onHitBlock((BlockHitResult) hitResult);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (this.entityData.get(IS_ATTACHED)) return;

        Vec3 hitPos = result.getLocation();
        this.setPos(hitPos.x, hitPos.y, hitPos.z);
        this.setDeltaMovement(Vec3.ZERO);
        this.setNoGravity(true);
        this.entityData.set(IS_ATTACHED, true);

        Entity owner = getOwner();
        if (owner instanceof Player player) {
            Vec3 playerCenter = player.position().add(0, player.getBbHeight() / 2, 0);
            double dist = playerCenter.distanceTo(hitPos);
            this.entityData.set(ROPE_LENGTH, Math.max(MIN_ROPE, (float) dist));
        }

        this.level().playSound(null, hitPos.x, hitPos.y, hitPos.z,
                SoundEvents.ARROW_HIT, SoundSource.PLAYERS, 0.8F, 1.2F);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        // Pass through entities — do nothing
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) return;

        if (!this.entityData.get(IS_ATTACHED)) {
            flightTicks++;
            if (flightTicks > MAX_FLIGHT_TICKS) {
                this.discard();
            }
            return;
        }

        Entity ownerEntity = getOwner();
        if (!(ownerEntity instanceof Player player) || !player.isAlive()) {
            this.discard();
            return;
        }

        boolean dashRequested;
        if (this.level().isClientSide()) {
            dashRequested = net.minecraft.client.Minecraft.getInstance().options.keyJump.isDown();
        } else {
            dashRequested = player instanceof net.minecraft.server.level.ServerPlayer sp
                    && sp.getLastClientInput().jump();
        }

        // Reel in: decrease rope length when Shift held (synced to client)
        if (player instanceof ServerPlayer serverPlayer
                && dashRequested) {
            float newLen = Math.max(MIN_ROPE, this.entityData.get(ROPE_LENGTH) - REEL_SPEED);
            this.entityData.set(ROPE_LENGTH, newLen);
        }

        // Prevent fall damage server-side
        player.fallDistance = 0;
    }
}
