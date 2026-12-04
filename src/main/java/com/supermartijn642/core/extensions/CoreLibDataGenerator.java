package com.supermartijn642.core.extensions;

import com.supermartijn642.core.registry.GeneratorRegistrationHandler;

import java.util.List;

/**
 * Created 06/05/2023 by SuperMartijn642
 */
public interface CoreLibDataGenerator {

    void addGeneratorRegistrationHandler(GeneratorRegistrationHandler handler);

    List<GeneratorRegistrationHandler> getGeneratorRegistrationHandlers();
}
