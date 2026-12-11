package com.supermartijn642.core;

import com.google.common.collect.ImmutableMap;
import com.supermartijn642.core.block.BaseBlock;
import com.supermartijn642.core.data.condition.*;
import com.supermartijn642.core.data.recipe.ConditionalRecipeSerializer;
import com.supermartijn642.core.data.tag.CustomTagEntries;
import com.supermartijn642.core.data.tag.entries.NamespaceTagEntry;
import com.supermartijn642.core.generator.standard.CoreLibAccessWidenerGenerator;
import com.supermartijn642.core.generator.standard.CoreLibLanguageGenerator;
import com.supermartijn642.core.generator.standard.CoreLibMiningTagGenerator;
import com.supermartijn642.core.registry.*;
import com.supermartijn642.core.render.IrisCompat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.Services;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;

import java.util.*;

/**
 * Created 18/03/2022 by SuperMartijn642
 */
public class CoreLib implements ModInitializer {

    public static final Logger LOGGER = CommonUtils.getLogger("supermartijn642corelib");

    public static boolean isArchitecturyLoaded = false;

    public static Services services;

    @Override
    public void onInitialize(){
        isArchitecturyLoaded = CommonUtils.isModLoaded("architectury");
        CommonUtils.initialize();
        CustomTagEntries.init();

        // Register conditional recipe type
        RegistrationHandler handler = RegistrationHandler.get("supermartijn642corelib");
        handler.registerRecipeSerializer("conditional", ConditionalRecipeSerializer.INSTANCE);
        handler.registerResourceConditionSerializer("mod_loaded", ModLoadedResourceCondition.SERIALIZER);
        handler.registerResourceConditionSerializer("not", NotResourceCondition.SERIALIZER);
        handler.registerResourceConditionSerializer("or", OrResourceCondition.SERIALIZER);
        handler.registerResourceConditionSerializer("and", AndResourceCondition.SERIALIZER);
        handler.registerResourceConditionSerializer("tag_populated", TagPopulatedResourceCondition.SERIALIZER);

        // Register custom tag entry types
        handler.registerCustomTagEntrySerializer("namespace", NamespaceTagEntry.SERIALIZER);

        // Register base block tile data component
        handler.registerDataComponentType("tile_data", BaseBlock.TILE_DATA);

        // Register generator for default tags
        GeneratorRegistrationHandler.get("supermartijn642corelib").addGenerator(cache -> new CoreLibMiningTagGenerator("supermartijn642corelib", cache));
        // Register generator for access widener entries
        GeneratorRegistrationHandler.get("supermartijn642corelib").addGenerator(cache -> new CoreLibAccessWidenerGenerator("supermartijn642corelib", cache));
        // Register generator for translations
        GeneratorRegistrationHandler.get("supermartijn642corelib").addGenerator(cache -> new CoreLibLanguageGenerator("supermartijn642corelib", cache));

        // Add all BaseItem instances to their respective creative tabs
        ItemGroupEvents.MODIFY_ENTRIES_ALL.register(((group, entries) -> {
            finalizeItemsPerCreativeGroup();
            itemsPerCreativeGroup.getOrDefault(group, List.of()).forEach(entries::accept);
        }));

        // Load test mod stuff
        if(FabricLoader.getInstance().isDevelopmentEnvironment()){
            ModInitializer testMod = null;
            try{
                Class<?> testModClass = Class.forName("com.supermartijn642.core.test.TestMod");
                testMod = (ModInitializer)testModClass.getDeclaredConstructor().newInstance();
            }catch(Exception ignore){}
            if(testMod != null)
                testMod.onInitialize();
        }
    }

    /**
     * Called right before all {@link ModInitializer}s, {@link ClientModInitializer}'s, and {@link DedicatedServerModInitializer}s are initialized.
     */
    public static void beforeInitialize(){
        RegistryEntryAcceptor.Handler.gatherAnnotatedFields();
    }

    /**
     * Called right after all {@link ModInitializer}s have been initialized.
     */
    public static void afterInitialize(){
        RegistrationHandler.registerInternal();
        RegistryEntryAcceptor.Handler.reportMissing();
    }

    /**
     * Called right after all {@link ClientModInitializer}'s have been initialized.
     */
    public static void afterInitializeClient(){
        ClientRegistrationHandler.registerRenderersInternal();

        // Apply model overwrites through Fabric API's model loading hooks
        ModelLoadingPlugin.register(ClientRegistrationHandler::registerModelOverwritesInternal);

        // Give the render utils pipelines shader pack programs when Iris is installed
        if(CommonUtils.isModLoaded("iris"))
            IrisCompat.assignPipelines();
    }

    /**
     * Called right after all {@link ModInitializer}s, {@link ClientModInitializer}'s, and {@link DedicatedServerModInitializer}s have been initialized.
     */
    public static void afterInitializeAll(){
    }

    private static Map<CreativeModeTab,Collection<Item>> itemsPerCreativeGroup = new HashMap<>();
    private static boolean creativeGroupsInitialized = false;

    public static void addItemToCreativeGroup(CreativeModeTab group, Item item){
        if(creativeGroupsInitialized)
            throw new IllegalStateException("Creative mode tabs have already been initialized!");
        itemsPerCreativeGroup.computeIfAbsent(group, o -> new HashSet<>()).add(item);
    }

    private static void finalizeItemsPerCreativeGroup(){
        if(creativeGroupsInitialized)
            return;
        creativeGroupsInitialized = true;
        ImmutableMap.Builder<CreativeModeTab,Collection<Item>> builder = ImmutableMap.builder();
        itemsPerCreativeGroup.forEach((group, items) -> {
            List<Item> sorted = new ArrayList<>(items);
            sorted.sort(Comparator.comparing(Registries.ITEMS::getIdentifier));
            builder.put(group, List.copyOf(sorted));
        });
        itemsPerCreativeGroup = builder.build();
    }
}
