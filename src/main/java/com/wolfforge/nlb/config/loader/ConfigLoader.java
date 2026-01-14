package com.wolfforge.nlb.config.loader;

import com.wolfforge.nlb.config.model.NLBConfig;

/*
* Strategy Pattern:
*   Helps the NLB to support multiple configuration formats(json, yaml, etc) without changing the engine code.
* */
public interface ConfigLoader {
    NLBConfig load(String configPath);
}
