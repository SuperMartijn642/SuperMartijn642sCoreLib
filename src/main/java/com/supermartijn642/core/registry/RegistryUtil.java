package com.supermartijn642.core.registry;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLModContainer;
import org.jetbrains.annotations.ApiStatus;

/**
 * Created 14/07/2022 by SuperMartijn642
 */
public class RegistryUtil {

    /**
     * Checks whether the given namespace contains illegal characters
     * @param namespace namespace to be checked
     * @return {@code true} if the namespace is valid
     */
    public static boolean isValidNamespace(String namespace){
        return namespace != null && namespace.length() > 0 && namespace.matches("[a-z0-9_.-]*");
    }

    /**
     * Checks whether the given path contains illegal characters
     * @param path identifier path to be checked
     * @return {@code true} if the path is valid
     */
    public static boolean isValidPath(String path){
        return path != null && path.length() > 0 && path.matches("[a-z0-9_./-]*");
    }

    /**
     * Checks whether given identifier contains illegal characters
     * @param namespace identifier namespace to be checked
     * @param path      identifier path to be checked
     * @return {@code true} if the identifier is valid
     */
    public static boolean isValidIdentifier(String namespace, String path){
        return isValidNamespace(namespace) && isValidPath(path);
    }

    /**
     * Checks whether given identifier contains illegal characters
     * @param identifier identifier to be checked
     * @return {@code true} if the identifier is valid
     */
    public static boolean isValidIdentifier(String identifier){
        String[] parts = identifier.split(":");
        return (parts.length == 1 && isValidPath(parts[0])) || (parts.length == 2 && isValidIdentifier(parts[0], parts[1]));
    }

    /**
     * Gets the mod event bus group for the given modid. Falls back to Core Lib's own bus group if there is no mod with the given modid or if it uses a different language provider.
     * @param modid modid of the mod to get the bus group for
     * @return the bus group to register mod event listeners to
     */
    @ApiStatus.Internal
    public static BusGroup getModBusGroup(String modid){
        if(ModList.getModContainerById(modid).orElse(null) instanceof FMLModContainer container)
            return container.getModBusGroup();
        return ((FMLModContainer)ModList.getModContainerById("supermartijn642corelib").orElseThrow()).getModBusGroup();
    }
}
