package com.wolfforge.nlb.config.loader;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wolfforge.nlb.config.model.*;
import com.wolfforge.nlb.config.model.*;
import com.wolfforge.nlb.config.validator.BasicConfigValidator;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.List;

/*
* Concrete Strategy
* */
public class JsonConfigLoader implements ConfigLoader{

    @Override
    public NLBConfig load(String configPath) {
        System.out.println("***** Started Loading Configurations *****");
        /*
          getResourceAsStream() is used as normal FileInputStream needs an absolute/relative filesystem
          path, but resources inside a JAR are not real files, so FileInputStream fails in production.
        */
        try(InputStream is = JsonConfigLoader.class.getClassLoader().getResourceAsStream(configPath)){
            if (is == null) {
                throw new FileNotFoundException(configPath+" not found.");
            }
            //ObjectMapper is Jackson’s main JSON engine.
            ObjectMapper mapper = new ObjectMapper();
            //Read the InputStream and build a tree of JsonNodes finally return root node.
            JsonNode root = mapper.readTree(is);

            //Extract JSON nodes
            JsonNode listenerNode = root.get("listener");
            JsonNode lbNode = root.get("loadBalancing");
            JsonNode backendsNode = root.get("backends");
            JsonNode healthNode = root.get("healthCheck");
            JsonNode connLimitNode = root.get("connectionLimits");
            JsonNode loggingNode = root.get("logging");


            //Map to POJO's
            Listener li = mapper.treeToValue(listenerNode, Listener.class);
            LoadBalancing lb = mapper.treeToValue(lbNode, LoadBalancing.class);
            List<Backend> be = mapper.readValue(
                    backendsNode.toString(),
                    new TypeReference<>() {}
            );
            HealthCheck hc = mapper.treeToValue(healthNode, HealthCheck.class);
            ConnectionLimit cl = mapper.treeToValue(connLimitNode, ConnectionLimit.class);
            Logging log = mapper.treeToValue(loggingNode, Logging.class);

            //Build NLBConfig
            NLBConfig result = new NLBConfig.Builder()
                                .backends(be)
                                .connectionLimits(cl)
                                .healthCheck(hc)
                                .loadBalancing(lb)
                                .listener(li)
                                .logging(log)
                                .build();

            //Validate NLBConfig
            BasicConfigValidator.validator(result);

            System.out.println("***** Completed Loading Configurations *****");

            return result;
        }
        catch(Exception ex){
            throw new RuntimeException("Failed to load config: " + ex.getMessage(), ex);
        }
    }

}
