package com.wolfforge.nlb.netty;

import com.wolfforge.nlb.core.backend.BackendPoolManager;
import com.wolfforge.nlb.core.backend.model.BackendNodeRuntime;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.ReferenceCountUtil;

import java.net.InetSocketAddress;

/*
This handler is responsible for one direction only:
    Client → Backend
It:
    forwards inbound bytes from the client socket
    writes them to the backend socket
    enforces backpressure
    prevents ByteBuf leaks
    shuts down cleanly
*/
public final class ProxyFrontendHandler extends ChannelInboundHandlerAdapter {
    private final Channel backendChannel;
    private final BackendPoolManager backendPoolManager;
    private final BackendNodeRuntime backendNodeRuntime;

    public ProxyFrontendHandler(Channel backendChannel, BackendNodeRuntime backendNodeRuntime, BackendPoolManager backendPoolManager) {
        this.backendChannel = backendChannel;
        this.backendPoolManager = backendPoolManager;
        this.backendNodeRuntime = backendNodeRuntime;
    }

    //It executes when ClientSocket becomes readable
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (backendChannel.isActive()) {
            //backend is alive → forward ByteBuf to BackendChannel
            backendChannel.writeAndFlush(msg);
            System.out.println("TCP Bytes: "+((InetSocketAddress)ctx.channel().remoteAddress()).getHostString()+" ----> "+((InetSocketAddress)backendChannel.remoteAddress()).getHostString());
        } else {
            //Backend is dead → release ByteBuf. Prevents OutOfDirectMemoryError, Silent memory growth
            ReferenceCountUtil.release(msg);
        }
    }

    //It's important for backpressure control.
    @Override
    public void channelWritabilityChanged(ChannelHandlerContext ctx) {
        //If frontend channel is NOT writable → stop reading
        ctx.channel().config().setAutoRead(ctx.channel().isWritable());
    }

    //Executes when Client closed connection
    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        this.backendPoolManager.decrementConnection(this.backendNodeRuntime.getConfig().getId());
        closeOnFlush(ctx.channel());
    }

    //Executes when unexpected runtime exceptions
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        this.backendPoolManager.decrementConnection(this.backendNodeRuntime.getConfig().getId());
        closeOnFlush(ctx.channel());
    }

    private static void closeOnFlush(Channel ch) {
        if (ch.isActive()) {
            ch.writeAndFlush(Unpooled.EMPTY_BUFFER).addListener(ChannelFutureListener.CLOSE);
        }
    }

}
