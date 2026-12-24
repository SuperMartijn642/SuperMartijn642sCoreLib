package com.supermartijn642.core.generator;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.supermartijn642.core.registry.Registries;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.EnchantmentPredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.world.level.storage.loot.functions.*;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.floats.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.FromInt;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Created 20/08/2022 by SuperMartijn642
 */
public abstract class LootTableGenerator extends ResourceGenerator {

    private final Map<Identifier,LootTableBuilder> lootTables = new HashMap<>();

    public LootTableGenerator(String modid, ResourceCache cache){
        super(modid, cache);
    }

    @Override
    public void save(){
        DynamicOps<JsonElement> ops = ResourceGenerator.registryAccess.createSerializationContext(JsonOps.INSTANCE);
        // Loop over all loot tables
        for(LootTableBuilder lootTableBuilder : this.lootTables.values()){
            JsonObject json = new JsonObject();
            // Type
            if(lootTableBuilder.parameters != LootContextParamSets.ALL_PARAMS)
                json.add("type", LootContextParamSets.CODEC.encodeStart(ops, lootTableBuilder.parameters).getOrThrow());
            // Functions
            if(!lootTableBuilder.functions.isEmpty())
                json.add("modifier", serializeFunctions(ops, lootTableBuilder.functions));
            // Pools
            if(!lootTableBuilder.pools.isEmpty()){
                JsonArray poolsJson = new JsonArray();
                // Loop over all pools
                for(LootPoolBuilder pool : lootTableBuilder.pools){
                    JsonObject poolJson = new JsonObject();
                    // Name
                    if(pool.name != null && !pool.name.isEmpty())
                        poolJson.addProperty("name", pool.name);
                    // Rolls
                    poolJson.add("rolls", ContextIntProviders.CODEC.encodeStart(ops, pool.rolls).getOrThrow());
                    // Bonus rolls
                    if(!(pool.bonusRolls.value() instanceof ConstantValue(float value)) || value != 0)
                        poolJson.add("bonus_rolls", ContextFloatProviders.CODEC.encodeStart(ops, pool.bonusRolls).getOrThrow());
                    // Conditions
                    if(!pool.conditions.isEmpty()){
                        List<Holder<LootItemCondition>> conditions = new ArrayList<>();
                        for(Supplier<LootItemCondition> supplier : pool.conditions){
                            LootItemCondition condition = supplier.get();
                            if(condition == null)
                                throw new RuntimeException("Condition supplier for loot pool '" + pool.name + "' in '" + lootTableBuilder.identifier + "' returned null!");
                            conditions.add(Holder.direct(condition));
                        }
                        LootItemCondition condition = conditions.size() == 1 ? conditions.get(0).value() : AllOfCondition.allOf(HolderSet.direct(conditions));
                        poolJson.add("condition", LootItemCondition.DIRECT_CODEC.encodeStart(ops, condition).getOrThrow());
                    }
                    // Functions
                    if(!pool.functions.isEmpty())
                        poolJson.add("modifier", serializeFunctions(ops, pool.functions));
                    // Entries
                    if(pool.entries.isEmpty())
                        throw new RuntimeException("Loot table '" + lootTableBuilder.identifier + "' has loot pool without any entries!");
                    JsonArray entriesJson = new JsonArray();
                    for(Supplier<LootPoolEntryContainer> supplier : pool.entries){
                        LootPoolEntryContainer entry = supplier.get();
                        if(entry == null)
                            throw new RuntimeException("Entry supplier for loot pool '" + pool.name + "' in '" + lootTableBuilder.identifier + "' returned null!");
                        entriesJson.add(LootPoolEntries.CODEC.encodeStart(ops, entry).getOrThrow());
                    }
                    poolJson.add("entries", entriesJson);

                    poolsJson.add(poolJson);
                }
                json.add("pools", poolsJson);
            }

            // Save the object to the cache
            Identifier identifier = lootTableBuilder.identifier;
            this.cache.saveJsonResource(ResourceType.DATA, json, identifier.getNamespace(), "loot_table", identifier.getPath());
        }
    }

    private static JsonElement serializeFunctions(DynamicOps<JsonElement> ops, List<LootItemFunction> functions){
        if(functions.size() == 1)
            return LootItemFunctions.DIRECT_CODEC.encodeStart(ops, functions.get(0)).getOrThrow();
        List<Holder<LootItemFunction>> holders = new ArrayList<>();
        for(LootItemFunction function : functions)
            holders.add(Holder.direct(function));
        return LootItemFunctions.DIRECT_CODEC.encodeStart(ops, SequenceFunction.of(holders)).getOrThrow();
    }

    /**
     * Gets a loot table builder for the given identifier. The returned loot table builder may be a new loot table builder or an existing one if requested before.
     * @param identifier resource location of the loot table
     */
    protected LootTableBuilder lootTable(Identifier identifier){
        this.cache.trackToBeGeneratedResource(ResourceType.DATA, identifier.getNamespace(), "loot_table", identifier.getPath(), ".json");
        return this.lootTables.computeIfAbsent(identifier, LootTableBuilder::new);
    }

    /**
     * Gets a loot table builder for the given namespace and path. The returned loot table builder may be a new loot table builder or an existing one if requested before.
     * @param namespace namespace of the loot table
     * @param path      path of the loot table
     */
    protected LootTableBuilder lootTable(String namespace, String path){
        return this.lootTable(Identifier.fromNamespaceAndPath(namespace, path));
    }

    /**
     * Gets a loot table builder for the given block. The returned loot table builder may be a new loot table builder or an existing one if requested before.
     * @param block block to create the loot table for
     */
    protected LootTableBuilder lootTable(Block block){
        Optional<ResourceKey<LootTable>> lootTable = block.getLootTable();
        if(lootTable.isPresent())
            return this.lootTable(lootTable.get().identifier());
        Identifier identifier = Registries.BLOCKS.getIdentifier(block);
        return this.lootTable(identifier.withPrefix("blocks/"));
    }

    /**
     * Creates a basic loot table for the given block to drop itself when broken.
     * @param block block to create the loot table for
     */
    protected LootTableBuilder dropSelf(Block block){
        return this.lootTable(block).blockParameters().pool(poolBuilder -> poolBuilder.survivesExplosionCondition().itemEntry(block));
    }

    /**
     * Creates a basic loot table for the given to drop itself when broken with a silk touch tool.
     * @param block block to create the loot table for
     */
    protected LootTableBuilder dropSelfWhenSilkTouch(Block block){
        return this.lootTable(block).blockParameters().pool(poolBuilder -> poolBuilder.hasEnchantmentCondition(Enchantments.SILK_TOUCH).itemEntry(block));
    }

    @Override
    public String getName(){
        return this.modName + " Loot Table Generator";
    }

    public static class LootTableBuilder {

        protected final Identifier identifier;
        private final List<LootPoolBuilder> pools = new ArrayList<>();
        private final List<LootItemFunction> functions = new ArrayList<>();
        private ContextKeySet parameters = LootContextParamSets.ALL_PARAMS;

        protected LootTableBuilder(Identifier identifier){
            this.identifier = identifier;
        }

        /**
         * Sets the loot table type to the given parameter set.
         */
        public LootTableBuilder parameters(ContextKeySet parameters){
            if(LootContextParamSets.CODEC.encodeStart(JsonOps.INSTANCE, parameters).error().isPresent())
                throw new IllegalArgumentException("Cannot use unregistered parameter set '" + parameters + "'!");

            this.parameters = parameters;
            return this;
        }

        /**
         * Sets the loot table type to the block parameter set.
         */
        public LootTableBuilder blockParameters(){
            return this.parameters(LootContextParamSets.BLOCK);
        }

        /**
         * Sets the loot table type to the chest parameter set.
         */
        public LootTableBuilder chestParameters(){
            return this.parameters(LootContextParamSets.CHEST);
        }

        /**
         * Constructs a new loot pool for this loot table.
         * @param poolBuilderConsumer consumer to build the loot pool
         */
        public LootTableBuilder pool(Consumer<LootPoolBuilder> poolBuilderConsumer){
            LootPoolBuilder poolBuilder = new LootPoolBuilder();
            poolBuilderConsumer.accept(poolBuilder);
            this.pools.add(poolBuilder);
            return this;
        }

        /**
         * Adds the given item function to this loot table.
         * @param function item function to be added
         */
        public LootTableBuilder function(LootItemFunction function){
            if(BuiltInRegistries.LOOT_FUNCTION_TYPE.getKey(function.codec()) == null)
                throw new IllegalArgumentException("Cannot use unregistered item function '" + function + "'!");

            this.functions.add(function);
            return this;
        }
    }

    public static class LootPoolBuilder {

        private final List<Supplier<LootItemCondition>> conditions = new ArrayList<>();
        private final List<LootItemFunction> functions = new ArrayList<>();
        private final List<Supplier<LootPoolEntryContainer>> entries = new ArrayList<>();
        private Holder<ContextIntProvider> rolls = ContextIntProviders.exactly(1);
        private Holder<ContextFloatProvider> bonusRolls = ContextFloatProviders.exactly(0);
        private String name;

        protected LootPoolBuilder(){
        }

        /**
         * Sets the number provider for the number of rolls for this loot pool.
         * @param provider number provider for number of rolls
         */
        public LootPoolBuilder rolls(Holder<ContextIntProvider> provider){
            this.rolls = provider;
            return this;
        }

        /**
         * Sets the number provider for the number of rolls to a constant with the given value.
         * @param rolls number of rolls
         */
        public LootPoolBuilder constantRolls(int rolls){
            return this.rolls(ContextIntProviders.exactly(rolls));
        }

        /**
         * Sets the number provider for the number of rolls to a uniform chance between the given minimum and maximum.
         * @param min minimum number of rolls
         * @param max maximum number of rolls
         */
        public LootPoolBuilder uniformRolls(int min, int max){
            return this.rolls(ContextIntProviders.between(min, max));
        }

        /**
         * Sets the number provider for the number of rolls to a binomial distribution with the given chance and attempts.
         * @param n number of attempts
         * @param p chance that an attempt succeeds
         */
        public LootPoolBuilder binomialRolls(int n, int p){
            return this.rolls(ContextIntProviders.binomial(n, p));
        }

        /**
         * Sets the number provider for the number of bonus rolls for this loot pool.
         * @param provider number provider for number of bonus rolls
         */
        public LootPoolBuilder bonusRolls(Holder<ContextFloatProvider> provider){
            this.bonusRolls = provider;
            return this;
        }

        /**
         * Sets the number provider for the number of bonus rolls to a constant with the given value.
         * @param rolls number of bonus rolls
         */
        public LootPoolBuilder constantBonusRolls(int rolls){
            return this.bonusRolls(ContextFloatProviders.exactly(rolls));
        }

        /**
         * Sets the number provider for the number of bonus rolls to a uniform chance between the given minimum and maximum.
         * @param min minimum number of bonus rolls
         * @param max maximum number of bonus rolls
         */
        public LootPoolBuilder uniformBonusRolls(int min, int max){
            return this.bonusRolls(ContextFloatProviders.between(min, max));
        }

        /**
         * Sets the number provider for the number of bonus rolls to a binomial distribution with the given chance and attempts.
         * @param n number of attempts
         * @param p chance that an attempt succeeds
         */
        public LootPoolBuilder binomialBonusRolls(int n, int p){
            return this.bonusRolls(Holder.direct(new FromInt(ContextIntProviders.binomial(n, p))));
        }

        /**
         * Sets the name for this loot pool.
         * @param name name for the pool
         */
        public LootPoolBuilder name(String name){
            this.name = name;
            return this;
        }

        /**
         * Adds the given item condition to this loot pool.
         * @param condition condition to be added
         */
        public LootPoolBuilder condition(LootItemCondition condition){
            if(BuiltInRegistries.LOOT_CONDITION_TYPE.getKey(condition.codec()) == null)
                throw new IllegalArgumentException("Cannot use unregistered loot pool condition '" + condition + "'!");

            return this.condition(() -> condition);
        }

        /**
         * Adds the condition obtained from the supplier to this loot pool.
         * @param condition condition supplier
         */
        public LootPoolBuilder condition(Supplier<LootItemCondition> condition){
            this.conditions.add(condition);
            return this;
        }

        /**
         * Adds a survives explosion condition to this loot pool
         */
        public LootPoolBuilder survivesExplosionCondition(){
            return this.condition(ExplosionCondition.survivesExplosion().build());
        }

        /**
         * Adds a condition for the used tool to have the given enchantment.
         * @param enchantment enchantment required
         * @param minLevel    minimum level of the enchantment (inclusive)
         * @param maxLevel    maximum level of the enchantment (inclusive)
         */
        public LootPoolBuilder hasEnchantmentCondition(ResourceKey<Enchantment> enchantment, int minLevel, int maxLevel){
            return this.condition(() -> MatchTool.toolMatches(ItemPredicate.Builder.item().withComponents(
                DataComponentMatchers.Builder.components().partial(
                    DataComponentPredicates.ENCHANTMENTS,
                    EnchantmentsPredicate.enchantments(List.of(new EnchantmentPredicate(
                        ResourceGenerator.registryAccess.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(enchantment),
                        MinMaxBounds.Ints.between(minLevel, maxLevel)
                    )))
                ).build()
            )).build());
        }

        /**
         * Adds a condition for the used tool to have the given enchantment.
         * @param enchantment enchantment required
         * @param minLevel    minimum level of the enchantment
         */
        public LootPoolBuilder hasEnchantmentCondition(ResourceKey<Enchantment> enchantment, int minLevel){
            return this.condition(() -> MatchTool.toolMatches(ItemPredicate.Builder.item().withComponents(
                DataComponentMatchers.Builder.components().partial(
                    DataComponentPredicates.ENCHANTMENTS,
                    EnchantmentsPredicate.enchantments(List.of(new EnchantmentPredicate(
                        ResourceGenerator.registryAccess.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(enchantment),
                        MinMaxBounds.Ints.atLeast(minLevel)
                    )))
                ).build()
            )).build());
        }

        /**
         * Adds a condition for the used tool to have the given enchantment.
         * @param enchantment enchantment required
         */
        public LootPoolBuilder hasEnchantmentCondition(ResourceKey<Enchantment> enchantment){
            return this.hasEnchantmentCondition(enchantment, 1);
        }

        /**
         * Adds an entry to this loot pool.
         * @param entry entry to be added
         */
        public LootPoolBuilder entry(LootPoolEntryContainer entry){
            if(BuiltInRegistries.LOOT_POOL_ENTRY_TYPE.getKey(entry.codec()) == null)
                throw new IllegalArgumentException("Cannot use unregistered loot pool entry '" + entry + "'!");

            return this.entry(() -> entry);
        }

        /**
         * Adds the entry obtained from the given supplier to this loot pool.
         * @param entry entry supplier
         */
        public LootPoolBuilder entry(Supplier<LootPoolEntryContainer> entry){
            this.entries.add(entry);
            return this;
        }

        private LootPoolBuilder entry(UniformContainerBase.Builder<?> entry, int weight){
            if(weight <= 0)
                throw new IllegalArgumentException("Loot entry weight must be greater than zero, not '" + weight + "'!");

            return this.entry(entry.setWeight(weight).build());
        }

        private LootPoolBuilder entry(Supplier<UniformContainerBase.Builder<?>> entry, int weight){
            if(weight <= 0)
                throw new IllegalArgumentException("Loot entry weight must be greater than zero, not '" + weight + "'!");

            return this.entry(() -> entry.get().setWeight(weight).build());
        }

        /**
         * Adds an empty entry to this loot pool.
         * @param weight weight of the entry
         */
        public LootPoolBuilder emptyEntry(int weight){
            return this.entry(EmptyLootItem.emptyItem(), weight);
        }

        /**
         * Adds an empty entry to this loot pool.
         */
        public LootPoolBuilder emptyEntry(){
            return this.emptyEntry(1);
        }

        /**
         * Adds an item entry to this loot pool.
         * @param item   item to be added as an entry
         * @param weight weight of the entry
         */
        public LootPoolBuilder itemEntry(ItemLike item, int weight){
            return this.entry(LootItem.lootTableItem(item), weight);
        }

        /**
         * Adds an item entry to this loot pool.
         * @param item item to be added as an entry
         */
        public LootPoolBuilder itemEntry(ItemLike item){
            return this.itemEntry(item, 1);
        }

        /**
         * Adds an item entry to this loot pool.
         * @param item   item to be added as an entry
         * @param count  the number of items in the item stack
         * @param weight weight of the entry
         */
        public LootPoolBuilder itemEntry(ItemLike item, int count, int weight){
            return this.entry(LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(count))), weight);
        }

        /**
         * Adds an item entry to this loot pool.
         * @param item   item to be added as an entry
         * @param min    the minimum size of the item stack
         * @param max    the maximum size of the item stack
         * @param weight weight of the entry
         */
        public LootPoolBuilder itemEntry(ItemLike item, int min, int max, int weight){
            return this.entry(LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(ContextIntProviders.between(min, max))), weight);
        }

        /**
         * Adds an item entry to this loot pool.
         * @param item item to be added as an entry
         */
        public LootPoolBuilder itemEntry(Identifier item){
            if(!Registries.ITEMS.hasIdentifier(item))
                throw new IllegalArgumentException("Could not find any item registered under '" + item + "'!");

            return this.itemEntry(Registries.ITEMS.getValue(item));
        }

        /**
         * Adds an item entry to this loot pool.
         * @param namespace  namespace of the item to be added as an entry
         * @param identifier path of the item to be added as an entry
         */
        public LootPoolBuilder itemEntry(String namespace, String identifier){
            return this.itemEntry(Identifier.fromNamespaceAndPath(namespace, identifier));
        }

        /**
         * Adds an item entry which will be enchanted.
         * @param item   item to be enchanted
         * @param levels the number of levels the item will be enchanted with
         * @param weight weight of the entry
         */
        public LootPoolBuilder enchantedItemEntry(ItemLike item, int levels, int weight){
            return this.entry(() -> {
                EnchantWithLevelsFunction.Builder builder = EnchantWithLevelsFunction.enchantWithLevels(
                    ResourceGenerator.registryAccess.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT),
                    ContextIntProviders.exactly(levels)
                );
                return LootItem.lootTableItem(item).apply(builder);
            }, weight);
        }

        /**
         * Adds an item entry which will be enchanted.
         * @param item      item to be enchanted
         * @param minLevels the minimum number of levels the item will be enchanted with
         * @param maxLevels the maximum number of levels the item will be enchanted with
         * @param weight    weight of the entry
         */
        public LootPoolBuilder enchantedItemEntry(ItemLike item, int minLevels, int maxLevels, int weight){
            return this.entry(() -> {
                EnchantWithLevelsFunction.Builder builder = EnchantWithLevelsFunction.enchantWithLevels(
                    ResourceGenerator.registryAccess.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT),
                    ContextIntProviders.between(minLevels, maxLevels)
                );
                return LootItem.lootTableItem(item).apply(builder);
            }, weight);
        }

        /**
         * Adds a tag entry to this loot pool.
         * @param tagKey tag to be added as an entry
         * @param weight weight of the entry
         */
        public LootPoolBuilder tagEntry(TagKey<Item> tagKey, int weight){

            return this.entry(
                TagEntry.tagContents(HolderSet.emptyNamed(ResourceGenerator.registryAccess.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), tagKey)),
                weight
            );
        }

        /**
         * Adds a tag entry to this loot pool.
         * @param tagKey tag to be added as an entry
         */
        public LootPoolBuilder tagEntry(TagKey<Item> tagKey){
            return this.tagEntry(tagKey, 1);
        }

        /**
         * Adds a tag entry to this loot pool.
         * @param tag    tag to be added as an entry
         * @param weight weight of the entry
         */
        public LootPoolBuilder tagEntry(Identifier tag, int weight){
            return this.tagEntry(TagKey.create(Registries.ITEMS.getVanillaRegistry().key(), tag), weight);
        }

        /**
         * Adds a tag entry to this loot pool.
         * @param tag tag to be added as an entry
         */
        public LootPoolBuilder tagEntry(Identifier tag){
            return this.tagEntry(TagKey.create(Registries.ITEMS.getForgeRegistry().getRegistryKey(), tag));
        }

        /**
         * Adds a tag entry to this loot pool.
         * @param namespace namespace of the tag to be added as an entry
         * @param path      path of the tag to be added as an entry
         * @param weight    weight of the entry
         */
        public LootPoolBuilder tagEntry(String namespace, String path, int weight){
            return this.tagEntry(Identifier.fromNamespaceAndPath(namespace, path), weight);
        }

        /**
         * Adds a tag entry to this loot pool.
         * @param namespace namespace of the tag to be added as an entry
         * @param path      path of the tag to be added as an entry
         */
        public LootPoolBuilder tagEntry(String namespace, String path){
            return this.tagEntry(Identifier.fromNamespaceAndPath(namespace, path));
        }

        /**
         * Adds a loot table entry to this loot pool.
         * @param lootTable loot table to be added as an entry
         * @param weight    weight of the entry
         */
        public LootPoolBuilder lootTableEntry(Identifier lootTable, int weight){
            return this.entry(
                NestedLootTable.lootTableReference(
                    Holder.Reference.createStandAlone(
                        ResourceGenerator.registryAccess.lookupOrThrow(net.minecraft.core.registries.Registries.LOOT_TABLE),
                        ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, lootTable)
                    )
                ),
                weight
            );
        }

        /**
         * Adds a loot table entry to this loot pool.
         * @param lootTable loot table to be added as an entry
         */
        public LootPoolBuilder lootTableEntry(Identifier lootTable){
            return this.lootTableEntry(lootTable, 1);
        }

        /**
         * Adds a loot table entry to this loot pool.
         * @param namespace namespace of the loot table to be added as an entry
         * @param path      path of the loot table to be added as an entry
         * @param weight    weight of the entry
         */
        public LootPoolBuilder lootTableEntry(String namespace, String path, int weight){
            return this.lootTableEntry(Identifier.fromNamespaceAndPath(namespace, path), weight);
        }

        /**
         * Adds a loot table entry to this loot pool.
         * @param namespace namespace of the loot table to be added as an entry
         * @param path      path of the loot table to be added as an entry
         */
        public LootPoolBuilder lootTableEntry(String namespace, String path){
            return this.lootTableEntry(Identifier.fromNamespaceAndPath(namespace, path));
        }

        /**
         * Adds an item function to this loot table.
         * @param function item function to be added
         */
        public LootPoolBuilder function(LootItemFunction function){
            if(BuiltInRegistries.LOOT_FUNCTION_TYPE.getKey(function.codec()) == null)
                throw new IllegalArgumentException("Cannot use unregistered item function '" + function + "'!");

            this.functions.add(function);
            return this;
        }
    }
}
