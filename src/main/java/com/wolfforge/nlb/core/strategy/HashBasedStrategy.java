package com.wolfforge.nlb.core.strategy;

import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import com.wolfforge.nlb.core.strategy.model.ClientContext;
import net.jpountz.xxhash.XXHash32;
import net.jpountz.xxhash.XXHashFactory;
import java.nio.charset.StandardCharsets;
import java.util.List;

/*
*  Ensures client → backend stickiness
*  Same user always hits same backend
*  Use Cases:
*    Session-based systems
*    Game servers, Chat apps
* */
public class HashBasedStrategy implements LoadBalancingStrategy{

    public HashBasedStrategy(){

    }

    @Override
    public BackendNodeRuntime pickBackend(List<BackendNodeRuntime> activeBackends, ClientContext ctx) {
        int ipHash = this.hashIp(ctx.getClientIp());
        int position = Math.abs(ipHash % activeBackends.size());
        return activeBackends.get(position);
    }

    private int hashIp(String ip){
        XXHashFactory factory = XXHashFactory.fastestInstance();
        XXHash32 hash32 = factory.hash32();
        byte[] bytes = ip.getBytes(StandardCharsets.UTF_8);
        return hash32.hash(bytes, 0, bytes.length, 0);
    }

}
