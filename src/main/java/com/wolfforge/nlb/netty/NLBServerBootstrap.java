package com.wolfforge.nlb.netty;

import com.wolfforge.nlb.config.model.Listener;
import com.wolfforge.nlb.core.backend.BackendPoolManager;
import com.wolfforge.nlb.core.backend.BackendSelector;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;

public class NLBServerBootstrap {
    private static NLBServerBootstrap instance = new NLBServerBootstrap();
    private final BackendPoolManager backendPoolManager = BackendPoolManager.getInstance();

    /**
     * Boss group:
     *  - Single-threaded event loop
     *  - Accepts incoming TCP connections from clients
     *  - Delegates accepted channels to the worker group
     *
     * Two thread is sufficient because accepting connections is lightweight.
     */
    private final EventLoopGroup bossGroup = new NioEventLoopGroup(2);
    /**
     * Worker group:
     *  - Handles all I/O (read/write) for connected client channels
     *  - Executes ChannelPipeline handlers for frontend traffic
     *
     * Thread count defaults to 2 * CPU cores for optimal throughput.
     */
    private final EventLoopGroup workerGroup = new NioEventLoopGroup();

    /**
     * Backend group:
     *  - Dedicated event loop group for outbound connections to backend servers
     *  - Prevents backend latency or blocking from impacting client I/O threads
     *
     * Separation of frontend and backend event loops improves isolation,
     * scalability, and tail-latency behavior.
     */
    private final EventLoopGroup backendGroup = new NioEventLoopGroup();

    private Channel serverChannel = null;

    private NLBServerBootstrap(){ }

    public static NLBServerBootstrap getInstance(){
        return instance;
    }

    public void bootstrapAndStart(Listener listener, BackendSelector backendSelector){
        //ServerBootstrap is Netty’s server builder
        ServerBootstrap bootstrap = new ServerBootstrap();

        bootstrap.group(bossGroup, workerGroup)
                 .channel(NioServerSocketChannel.class)
                 .childOption(ChannelOption.AUTO_READ, false) //Disables auto read from socket(Backpressure control)
                 .childHandler(new ChannelInitializer<SocketChannel>() { //Runs once per client connection
                    @Override
                    protected void initChannel(SocketChannel socketChannel) throws Exception {
                         //A chain of handlers
                         socketChannel.pipeline().addLast(
                                 new RequestRouterHandler(backendSelector, backendGroup, backendPoolManager)
                         );
                    }
                 });
        /**
         * Bind the server to the given port and block until binding completes.
         *
         * At this point:
         *  - The server socket is live
         *  - Boss group starts accepting connections
         *  - Worker group processes incoming traffic
         */
        try {
            this.serverChannel = bootstrap.bind(listener.getPort()).sync().channel();
            System.out.println("***** NLB Server listening on PORT - "+listener.getPort()+" *****");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void shutdownEventLoops(){
        if (this.workerGroup != null) {
            this.workerGroup.shutdownGracefully();
        }
        if (this.backendGroup != null) {
            this.backendGroup.shutdownGracefully();
        }
        if (this.bossGroup != null) {
            this.bossGroup.shutdownGracefully();
        }
        System.out.println("***** Stopped Netty Event Loops *****");
    }

    //Stop accepting new connections
    public void shutdownServerListener(){
        if(this.serverChannel != null){
            this.serverChannel.close();
            System.out.println("***** Stopped NLB Server Listener *****");
        }
    }

}
