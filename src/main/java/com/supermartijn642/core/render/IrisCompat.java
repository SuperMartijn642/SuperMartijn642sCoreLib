package com.supermartijn642.core.render;

import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;

public class IrisCompat {

    public static void assignPipelines(){
        IrisApi.getInstance().assignPipeline(RenderUtils.LINES_PIPELINE, IrisProgram.LINES);
        IrisApi.getInstance().assignPipeline(RenderUtils.LINES_NO_DEPTH_PIPELINE, IrisProgram.LINES);
        IrisApi.getInstance().assignPipeline(RenderUtils.QUADS_PIPELINE, IrisProgram.BASIC);
        IrisApi.getInstance().assignPipeline(RenderUtils.QUADS_NO_DEPTH_PIPELINE, IrisProgram.BASIC);
    }
}
