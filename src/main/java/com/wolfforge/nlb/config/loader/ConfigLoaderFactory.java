package com.wolfforge.nlb.config.loader;


/*
* Factory Method Pattern:
*    To select the correct ConfigLoader strategy based on configType.
*    No if-else logic inside the engine.
*    New loading formats don’t change engine logic.
* */
public class ConfigLoaderFactory {

    public static ConfigLoader getLoader(String configType){
        ConfigLoader loader = null;
        if(configType.equals("json")){
            loader = new JsonConfigLoader();
        }
        //else if(){}...
        return loader;
    }

}
