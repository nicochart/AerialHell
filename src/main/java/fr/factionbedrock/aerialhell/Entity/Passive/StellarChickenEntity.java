package fr.factionbedrock.aerialhell.Entity.Passive;

import fr.factionbedrock.aerialhell.Entity.AerialHellAnimalEntity;
import fr.factionbedrock.aerialhell.Registry.AerialHellBlocksAndItems;
import fr.factionbedrock.aerialhell.Registry.Entities.AerialHellEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class StellarChickenEntity extends Chicken
{
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.<Integer>defineId(StellarChickenEntity.class, EntityDataSerializers.INT);
    private static final Ingredient FOOD_ITEMS = Ingredient.of(AerialHellBlocksAndItems.STELLAR_WHEAT_SEEDS.get(), AerialHellBlocksAndItems.AERIAL_BERRY_SEEDS.get(), AerialHellBlocksAndItems.VIBRANT_AERIAL_BERRY_SEEDS.get());

    public StellarChickenEntity(EntityType<? extends Chicken> entityType, Level level) {super(entityType, level);}

    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag compoundTag)
    {
        this.setColor(this.getBlockPositionGrassColor());
        return super.finalizeSpawn(level, difficulty, mobSpawnType, spawnGroupData, compoundTag);
    }

    @Override public void tick()
    {
        if (this.getColor() == 0 && !this.level().isClientSide())
        {
            int color = this.getBlockPositionGrassColor();
            this.setColor(color != 0 ? color : 1);
        }
        super.tick();
    }

    private int getBlockPositionGrassColor() {return this.level().getBiome(this.blockPosition()).value().getGrassColor(this.blockPosition().getX(), this.blockPosition().getZ());}

    @Override protected void defineSynchedData()
    {
        super.defineSynchedData();
        this.entityData.define(COLOR, 0);
    }

    @Override public void addAdditionalSaveData(CompoundTag valueOutput)
    {
        super.addAdditionalSaveData(valueOutput);
        valueOutput.putInt("Color", this.getColor());
    }

    @Override public void readAdditionalSaveData(CompoundTag valueInput)
    {
        super.readAdditionalSaveData(valueInput);
        this.setColor(valueInput.contains("Color") ? valueInput.getInt("Color") : 0);
    }

    public int getColor() {return this.entityData.get(COLOR);}
    public void setColor(int color) {this.entityData.set(COLOR, color);}

    protected void registerGoals()
    {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0D, FOOD_ITEMS, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 5.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override public boolean isFood(ItemStack stack) {return FOOD_ITEMS.test(stack);}

    @Nullable @Override public Chicken getBreedOffspring(ServerLevel world, AgeableMob mob)
    {
        StellarChickenEntity baby = AerialHellEntities.STELLAR_CHICKEN.get().create(this.level());
        baby.setColor(this.getColor());
        return baby;
    }

    public static AttributeSupplier.Builder registerAttributes()
    {
        return AerialHellAnimalEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    @Nullable @Override public ItemEntity spawnAtLocation(ItemStack itemStack)
    {
        if (itemStack.getItem() == Items.EGG) {return super.spawnAtLocation(AerialHellBlocksAndItems.STELLAR_EGG.get().getDefaultInstance());}
        else {return super.spawnAtLocation(itemStack);}
    }

    @Override public float getWalkTargetValue(BlockPos pos, LevelReader worldIn)
    {
        return worldIn.getBlockState(pos.below()).is(AerialHellBlocksAndItems.STELLAR_GRASS_BLOCK.get()) ? 10.0F : worldIn.getPathfindingCostFromLightLevels(pos) - 0.5F;
    }

    public static boolean canSpawn(EntityType<? extends Chicken> entityType, LevelAccessor worldIn, MobSpawnType spawnType, BlockPos pos, RandomSource random)
    {
        return worldIn.getBlockState(pos.below()).is(AerialHellBlocksAndItems.STELLAR_GRASS_BLOCK.get()) && isBrightEnoughToSpawn(worldIn, pos);
    }
}
