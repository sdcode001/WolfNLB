package com.wolfforge.nlb.netty;

import com.wolfforge.nlb.core.backend.BackendPoolManager;
import com.wolfforge.nlb.core.backend.BackendSelector;
import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import com.wolfforge.nlb.core.strategy.model.ClientContext;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpVersion;
import java.net.InetSocketAddress;


public final class RequestRouterHandler extends ChannelInboundHandlerAdapter {
    private final BackendSelector backendSelector;
    private final EventLoopGroup backendGroup;
    private final BackendPoolManager backendPoolManager;

    public RequestRouterHandler(BackendSelector backendSelector, EventLoopGroup backendGroup, BackendPoolManager backendPoolManager){
        this.backendGroup = backendGroup;
        this.backendSelector = backendSelector;
        this.backendPoolManager = backendPoolManager;
    }

    //Executes when TCP handshake completed and Client connection is fully established
    @Override
    public void channelActive(ChannelHandlerContext ctx){
        Channel clientChannel = ctx.channel();
        ClientContext clientContext = new ClientContext(
                ((InetSocketAddress)clientChannel.remoteAddress()).getHostString(),
                ((InetSocketAddress)clientChannel.remoteAddress()).getPort(),
                clientChannel.id().asLongText(),
                System.currentTimeMillis()
        );

        try{
            BackendNodeRuntime backendNodeRuntime = backendSelector.selectBackend(clientContext);

            connectToBackend(clientChannel, clientContext, backendNodeRuntime);
        } catch (Exception e) {
            //No backend found. Hence close the ClientChannel and send response before connection close.
            FullHttpResponse response = new DefaultFullHttpResponse(
                            HttpVersion.HTTP_1_1,
                            HttpResponseStatus.SERVICE_UNAVAILABLE
                    );
            clientChannel.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
            System.out.println(e.getMessage() + " for client - "+clientContext.getClientIp());
        }
    }

    private void connectToBackend(Channel clientChannel, ClientContext clientContext, BackendNodeRuntime backendNodeRuntime){
        //Used to open outbound TCP connection
        Bootstrap bootstrap = new Bootstrap();
        //Register new BackendClient to BackendGroup
        bootstrap.group(this.backendGroup)
                .channel(NioSocketChannel.class)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 3000) //Avoids hanging client sockets
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel socketChannel) throws Exception {
                        //No handlers yet for Backend connection
                    }
                });


        bootstrap.connect(backendNodeRuntime.getConfig().getHost(), backendNodeRuntime.getConfig().getPort())
                .addListener((ChannelFutureListener) future -> {
                    //If Backend connection failed, safely close ClientChannel
                    if(!future.isSuccess()){
                        FullHttpResponse response = new DefaultFullHttpResponse(
                                HttpVersion.HTTP_1_1,
                                HttpResponseStatus.SERVICE_UNAVAILABLE
                        );
                        clientChannel.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
                        return;
                    }

                    System.out.println("Client:"+clientContext.getClientIp()+" ---connected--- "+"Backend:"+backendNodeRuntime.getConfig().getHost()+":"+backendNodeRuntime.getConfig().getPort());

                    Channel backendChannel = future.channel();

                    //Wire bidirectional proxy
                    clientChannel.pipeline().addLast(new ProxyFrontendHandler(backendChannel, backendNodeRuntime, backendPoolManager));
                    backendChannel.pipeline().addLast(new ProxyBackendHandler(clientChannel, backendNodeRuntime, backendPoolManager));

                    //Now safe to read bytes
                    clientChannel.config().setAutoRead(true);
                    this.backendPoolManager.incrementConnection(backendNodeRuntime.getConfig().getId());
                });

    }
}
