package com.wolfforge.nlb;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() throws Exception {
        NLBEngine engine = NLBEngine.getInstance();
        /**
         * Register NLB shutdown hook by calling NLBEngine.stop()
         * This guarantees cleanup even if the process is killed externally.
        */
        Runtime.getRuntime().addShutdownHook(
                new Thread(() -> engine.Stop())
        );

        engine.Start();
    }
}
