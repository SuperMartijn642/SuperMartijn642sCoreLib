package com.supermartijn642.core;

import com.supermartijn642.core.gui.ArbitraryPictureInPictureRenderer;
import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.core.render.IrisCompat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;

/**
 * Created 18/03/2022 by SuperMartijn642
 */
public class CoreLibClient implements ClientModInitializer {

    @Override
    public void onInitializeClient(){
        // Register arbitrary picture in picture renderer
        ClientRegistrationHandler handler = ClientRegistrationHandler.get("supermartijn642corelib");
        handler.registerPictureInPictureRenderer(ArbitraryPictureInPictureRenderer::new);

        // Apply model overwrites through Fabric API's model loading hooks
        ModelLoadingPlugin.register(ClientRegistrationHandler::registerModelOverwritesInternal);

        // Give the render utils pipelines shader pack programs when Iris is installed
        if(CommonUtils.isModLoaded("iris"))
            IrisCompat.assignPipelines();
    }
}
