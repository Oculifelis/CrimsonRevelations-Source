package com.sanguinerevelations.entity;

import com.sanguinerevelations.SanguineRevelations;
import com.leclowndu93150.thaumaturge.content.entity.EntityCultist;
import com.leclowndu93150.thaumaturge.content.entity.EntityEldritchGuardian;
import com.leclowndu93150.thaumaturge.content.entity.ai.CultistHurtByTargetGoal;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;

/**
 * The Crimson Archer: a cultist with a bow that keeps its distance (NCR's EntityCultistArcher). 30 health; shoots every
 * second on hard and every two seconds otherwise, and closes to melee if it loses its bow. Each archer is born with one
 * of the six primal aspects and fires that kind of primal arrow: Thaumic Wonders' arrows when that mod is installed
 * (they live there, not here), plain arrows otherwise. Its gear comes from the equipment loot table
 * {@code sanguinerevelations:equipment/cultist_archer}.
 */
public class CultistArcher extends EntityCultist implements RangedAttackMob {
    /** Aer, aqua, ignis, ordo, perditio, terra as NCR numbers them, named as Thaumic Wonders names its arrows. */
    private static final String[] ARROWS = {"air", "water", "fire", "order", "entropy", "earth"};
    private static final EntityDataAccessor<Integer> ARROW_TYPE = SynchedEntityData.defineId(CultistArcher.class, EntityDataSerializers.INT);
    private static final ResourceKey<LootTable> EQUIPMENT = ResourceKey.create(Registries.LOOT_TABLE, SanguineRevelations.id("equipment/cultist_archer"));

    private final RangedBowAttackGoal<CultistArcher> bowGoal = new RangedBowAttackGoal<>(this, 1.0, 20, 15.0F);
    private final MeleeAttackGoal meleeGoal = new MeleeAttackGoal(this, 1.0, false);

    public CultistArcher(EntityType<? extends CultistArcher> type, Level level) {
        super(type, level);
        reassessWeaponGoal();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createCultistAttributes().add(Attributes.MAX_HEALTH, 30.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(5, new OpenDoorGoal(this, true));
        goalSelector.addGoal(6, new MoveTowardsRestrictionGoal(this, 0.8));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new CultistHurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, EntityEldritchGuardian.class, true));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, AbstractIllager.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ARROW_TYPE, 0);
    }

    @Override
    protected ResourceKey<LootTable> equipmentTable() {
        return EQUIPMENT;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
                                        @Nullable SpawnGroupData data) {
        SpawnGroupData out = super.finalizeSpawn(level, difficulty, reason, data);
        entityData.set(ARROW_TYPE, getRandom().nextInt(ARROWS.length));
        reassessWeaponGoal();
        return out;
    }

    /** Bow in hand: shoot (every 20 ticks on hard, 40 otherwise); anything else: fight in melee. */
    public void reassessWeaponGoal() {
        if (level() == null || level().isClientSide() || bowGoal == null) {
            return;
        }
        goalSelector.removeGoal(meleeGoal);
        goalSelector.removeGoal(bowGoal);
        if (getMainHandItem().getItem() instanceof BowItem) {
            bowGoal.setMinAttackInterval(level().getDifficulty() == Difficulty.HARD ? 20 : 40);
            goalSelector.addGoal(4, bowGoal);
        } else {
            goalSelector.addGoal(4, meleeGoal);
        }
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        ItemStack bow = getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, Items.BOW));
        ItemStack ammo = arrowStack();
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, ammo, power, bow);
        if (bow.getItem() instanceof BowItem bowItem) {
            arrow = bowItem.customArrow(arrow, ammo, bow);
        }
        double dx = target.getX() - getX();
        double dy = target.getY(1.0 / 3.0) - arrow.getY();
        double dz = target.getZ() - getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (level() instanceof ServerLevel server) {
            Projectile.spawnProjectileUsingShoot(arrow, server, ammo, dx, dy + flat * 0.2F, dz, 1.6F,
                    14 - server.getDifficulty().getId() * 4);
        }
        playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (getRandom().nextFloat() * 0.4F + 0.8F));
    }

    /** One of this archer's primal arrows if Thaumic Wonders is installed, else a plain arrow. */
    private ItemStack arrowStack() {
        int type = Mth.clamp(entityData.get(ARROW_TYPE), 0, ARROWS.length - 1);
        Item primal = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumicwonders", "primal_arrow_" + ARROWS[type]));
        return new ItemStack(primal == Items.AIR ? Items.ARROW : primal);
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        super.setItemSlot(slot, stack);
        if (!level().isClientSide()) {
            reassessWeaponGoal();
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("ArrowType", entityData.get(ARROW_TYPE));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        entityData.set(ARROW_TYPE, in.getIntOr("ArrowType", 0));
        reassessWeaponGoal();
    }
}
