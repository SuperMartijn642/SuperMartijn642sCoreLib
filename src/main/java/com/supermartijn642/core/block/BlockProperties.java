package com.supermartijn642.core.block;

import com.supermartijn642.core.util.TriPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/**
 * Created 24/07/2022 by SuperMartijn642
 */
public class BlockProperties {

    public static BlockProperties create(){
        return new BlockProperties();
    }

    public static BlockProperties fromVanilla(BlockBehaviour.Properties vanilla){
        BlockProperties properties = BlockProperties.create();
        properties.mapColor = vanilla.mapColor;
        properties.hasCollision = vanilla.hasCollision;
        properties.soundSet = vanilla.blockSoundSet;
        properties.lightLevel = vanilla.lightEmission;
        properties.explosionResistance = vanilla.explosionResistance;
        properties.destroyTime = vanilla.destroyTime;
        properties.requiresCorrectTool = vanilla.requiresCorrectToolForDrops;
        properties.ticksRandomly = vanilla.isRandomlyTicking;
        properties.friction = vanilla.friction;
        properties.speedFactor = vanilla.speedFactor;
        properties.jumpFactor = vanilla.jumpFactor;
        properties.canOcclude = vanilla.canOcclude;
        properties.isAir = vanilla.isAir;
        properties.ignitedByLava = vanilla.ignitedByLava;
        properties.pushReaction = vanilla.pushReaction;
        properties.spawnTerrainParticles = vanilla.spawnTerrainParticles;
        properties.instrument = vanilla.instrument;
        properties.replaceable = vanilla.replaceable;
        properties.isRedstoneConductor = vanilla.isRedstoneConductor::test;
        properties.isSuffocating = vanilla.isSuffocating::test;
        properties.hasDynamicShape = vanilla.dynamicShape;
        properties.lootTable = vanilla.drops::get;
        return properties;
    }

    public static BlockProperties copy(Block block){
        return fromVanilla(block.properties);
    }

    private Function<BlockState,MapColor> mapColor;
    private boolean hasCollision = true;
    private Optional<ResourceKey<BlockSoundSet>> soundSet = Optional.of(BlockSoundSets.STONE);
    private ToIntFunction<BlockState> lightLevel = state -> 0;
    private float explosionResistance;
    private float destroyTime;
    private boolean requiresCorrectTool = false;
    private boolean ticksRandomly = false;
    private float friction = 0.6f;
    private float speedFactor = 1.0f;
    private float jumpFactor = 1.0f;
    private boolean canOcclude = true;
    private boolean isAir = false;
    private boolean ignitedByLava = false;
    private PushReaction pushReaction = PushReaction.PUSH_PULL;
    private boolean spawnTerrainParticles = true;
    private NoteBlockInstrument instrument = NoteBlockInstrument.HARP;
    boolean replaceable = false;
    private TriPredicate<BlockState,BlockGetter,BlockPos> isRedstoneConductor = BlockBehaviour.BlockStateBase::isCollisionShapeFullBlock;
    private TriPredicate<BlockState,BlockGetter,BlockPos> isSuffocating = (state, level, pos) -> state.is(BlockTags.CAUSES_SUFFOCATION) && state.isCollisionShapeFullBlock(level, pos);
    private boolean hasDynamicShape = false;
    boolean noLootTable = false;
    Supplier<Block> lootTableBlock;
    Function<ResourceKey<Block>,Optional<ResourceKey<LootTable>>> lootTable;

    private BlockProperties(){
    }

    public BlockProperties mapColor(Function<BlockState,MapColor> colorFunction){
        this.mapColor = colorFunction;
        return this;
    }

    public BlockProperties mapColor(MapColor color){
        return this.mapColor(state -> color);
    }

    public BlockProperties collision(boolean hasCollision){
        this.hasCollision = hasCollision;
        if(!hasCollision)
            this.canOcclude = false;
        return this;
    }

    public BlockProperties noCollision(){
        return this.collision(false);
    }

    public BlockProperties sound(ResourceKey<BlockSoundSet> soundSet){
        this.soundSet = Optional.of(soundSet);
        return this;
    }

    public BlockProperties noSound(){
        this.soundSet = Optional.empty();
        return this;
    }

    public BlockProperties lightLevel(ToIntFunction<BlockState> stateLightFunction){
        this.lightLevel = stateLightFunction;
        return this;
    }

    public BlockProperties lightLevel(int light){
        this.lightLevel = state -> light;
        return this;
    }

    public BlockProperties explosionResistance(float resistance){
        this.explosionResistance = Math.max(0, resistance);
        return this;
    }

    public BlockProperties destroyTime(float destroyTime){
        this.destroyTime = destroyTime;
        return this;
    }

    /**
     * Sets both explosion resistance and destroy time.
     */
    public BlockProperties strength(float strength){
        return this.explosionResistance(strength).destroyTime(strength);
    }

    public BlockProperties requiresCorrectTool(boolean requiresCorrectTool){
        this.requiresCorrectTool = requiresCorrectTool;
        return this;
    }

    public BlockProperties requiresCorrectTool(){
        return this.requiresCorrectTool(true);
    }

    public BlockProperties randomTicks(boolean receiveRandomTicks){
        this.ticksRandomly = receiveRandomTicks;
        return this;
    }

    public BlockProperties randomTicks(){
        return this.randomTicks(true);
    }

    public BlockProperties friction(float friction){
        this.friction = friction;
        return this;
    }

    public BlockProperties speedFactor(float factor){
        this.speedFactor = factor;
        return this;
    }

    public BlockProperties jumpFactor(float factor){
        this.jumpFactor = factor;
        return this;
    }

    public BlockProperties canOcclude(boolean canOcclude){
        this.canOcclude = canOcclude;
        return this;
    }

    public BlockProperties noOcclusion(){
        return this.canOcclude(false);
    }

    public BlockProperties air(boolean isAir){
        this.isAir = isAir;
        return this;
    }

    public BlockProperties air(){
        return this.air(true);
    }

    public BlockProperties ignitedByLava(boolean getsIgnitedByLava){
        this.ignitedByLava = getsIgnitedByLava;
        return this;
    }

    public BlockProperties ignitedByLava(){
        return this.ignitedByLava(true);
    }

    public BlockProperties pushReaction(PushReaction pushReaction){
        this.pushReaction = pushReaction;
        return this;
    }

    public BlockProperties spawnTerrainParticles(boolean spawnTerrainParticles){
        this.spawnTerrainParticles = spawnTerrainParticles;
        return this;
    }

    public BlockProperties noTerrainParticles(){
        return this.spawnTerrainParticles(false);
    }

    public BlockProperties instrument(NoteBlockInstrument instrument){
        this.instrument = instrument;
        return this;
    }

    public BlockProperties replaceable(boolean isReplaceable){
        this.replaceable = isReplaceable;
        return this;
    }

    public BlockProperties replaceable(){
        return this.replaceable(true);
    }

    public BlockProperties isRedstoneConductor(TriPredicate<BlockState,BlockGetter,BlockPos> isRedstoneConductor){
        this.isRedstoneConductor = isRedstoneConductor;
        return this;
    }

    public BlockProperties isRedstoneConductor(boolean isRedstoneConductor){
        this.isRedstoneConductor = (state, blockGetter, pos) -> isRedstoneConductor;
        return this;
    }

    public BlockProperties isSuffocating(TriPredicate<BlockState,BlockGetter,BlockPos> isSuffocating){
        this.isSuffocating = isSuffocating;
        return this;
    }

    public BlockProperties isSuffocating(boolean isSuffocating){
        this.isSuffocating = (state, blockGetter, pos) -> isSuffocating;
        return this;
    }

    public BlockProperties dynamicShape(){
        this.hasDynamicShape = true;
        return this;
    }

    public BlockProperties noLootTable(){
        this.noLootTable = true;
        this.lootTableBlock = null;
        this.lootTable = null;
        return this;
    }

    public BlockProperties lootTable(ResourceKey<LootTable> lootTable){
        this.noLootTable = false;
        this.lootTableBlock = null;
        this.lootTable = key -> Optional.of(lootTable);
        return this;
    }

    public BlockProperties lootTable(Identifier lootTable){
        return this.lootTable(ResourceKey.create(Registries.LOOT_TABLE, lootTable));
    }

    public BlockProperties lootTableFrom(Supplier<Block> block){
        this.noLootTable = false;
        this.lootTableBlock = block;
        this.lootTable = null;
        return this;
    }

    /**
     * Converts the properties into {@link BlockBehaviour.Properties}.
     */
    @Deprecated
    public BlockBehaviour.Properties toUnderlying(){
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
        if(this.mapColor != null)
            properties.mapColor(this.mapColor);
        if(!this.hasCollision)
            properties.noCollision();
        if(this.soundSet.isPresent())
            properties.sound(this.soundSet.get());
        else
            properties.noSound();
        properties.lightLevel(this.lightLevel);
        properties.strength(this.explosionResistance);
        properties.destroyTime(this.destroyTime);
        if(this.requiresCorrectTool)
            properties.requiresCorrectToolForDrops();
        if(this.ticksRandomly)
            properties.randomTicks();
        properties.friction(this.friction);
        properties.speedFactor(this.speedFactor);
        properties.jumpFactor(this.jumpFactor);
        if(this.noLootTable)
            properties.noLootTable();
        else if(this.lootTable != null)
            properties.drops = this.lootTable::apply;
        if(!this.canOcclude)
            properties.noOcclusion();
        if(this.isAir)
            properties.air();
        if(this.ignitedByLava)
            properties.ignitedByLava();
        properties.pushReaction(this.pushReaction);
        if(!this.spawnTerrainParticles)
            properties.noTerrainParticles();
        properties.instrument(this.instrument);
        if(this.replaceable)
            properties.replaceable();
        properties.isRedstoneConductor(this.isRedstoneConductor::test);
        properties.isSuffocating(this.isSuffocating::test);
        properties.isViewBlocking((state, level, pos, _) -> this.isSuffocating.test(state, level, pos));
        if(this.hasDynamicShape)
            properties.dynamicShape();
        return properties;
    }
}
