package com.xiaomi.push.service;

import android.content.Intent;

import com.nihility.Dependencies;
import com.nihility.service.XMPushServiceListener;
import com.nihility.service.XMPushServiceListener.ConnectionStatus;
import com.xiaomi.smack.packet.Message;
import com.xiaomi.xmpush.thrift.ActionType;
import com.xiaomi.xmpush.thrift.PushMetaInfo;

import org.apache.thrift.TBase;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

/**
 * Architecture notes for hooking XMPushService.
 * <p>
 * Payload handling lives in {@link com.xiaomi.mipush.sdk.PushServiceClient#sendMessage(TBase, ActionType, PushMetaInfo)} and its
 * overloads; the actual conversion happens in
 * {@link com.xiaomi.xmpush.thrift.XmPushThriftSerializeUtils#convertByteArrayToThriftObject(TBase, byte[])}.
 * <p>
 * 0. Intent entry point
 * Intents are handled by {@link XMPushService#handleIntent(Intent)}.
 * <p>
 * 1. Sending to the server
 * Messages reach the server through {@link XMPushService#sendMessage(Intent)}, which parses the Intent into a Packet.
 * Caller: {@link com.xiaomi.push.service.ServiceClient#sendMessage(Message, boolean)}
 * Action: {@link PushConstants#ACTION_SEND_MESSAGE}
 * Extras: {@link PushConstants#MIPUSH_EXTRA_PAYLOAD}, {@link PushConstants#MIPUSH_EXTRA_MESSAGE_CACHE}, {@link PushConstants#MIPUSH_EXTRA_APP_PACKAGE}
 * <p>
 * {@link XMPushService#sendMessage(String, byte[], boolean)} parses the payload byte array into an object of unknown type.
 * Caller: {@link com.xiaomi.mipush.sdk.PushServiceClient#sendMessage(TBase, ActionType, PushMetaInfo)}
 * Action: {@link PushConstants#MIPUSH_ACTION_SEND_MESSAGE}
 * <p>
 * {@link XMPushService#sendMessages(Intent)} is the batched form of the first path.
 * Caller: {@link com.xiaomi.push.service.ServiceClient#batchSendMessage(Message[], boolean)}
 * Action: {@link PushConstants#ACTION_BATCH_SEND_MESSAGE}
 * <p>
 * So XMPushService exposes three paths for sending to the server, driven by {@link com.xiaomi.push.service.ServiceClient} and
 * {@link com.xiaomi.mipush.sdk.PushServiceClient}. Each path starts a job ({@link com.xiaomi.push.service.SendMessageJob},
 * {@link com.xiaomi.push.service.BatchSendMessageJob}) that calls back into {@link XMPushService} to send a Packet / Blob,
 * which is how a message leaves the process.
 * <p>
 * 2. Local delivery
 * {@link XMPushService#connectBySlim} registers the packet listener {@link XMPushService#mPacketListener}, which starts
 * {@link BlobReceiveJob} and {@link PacketReceiveJob} for incoming Blobs and Packets. Both jobs hand the data to
 * {@link PacketSync}, and both eventually funnel it into {@link ClientEventDispatcher#notifyPacketArrival}.
 * <p>
 * 3. Other
 * Registration ({@link PushConstants#MIPUSH_ACTION_REGISTER_APP}) is also handled here and is not supported yet.
 * <p>
 * Why the hook is placed on ClientEventDispatcher:
 * every packet passes through {@link com.xiaomi.smack.PacketListener}, and the official handler (C00621) is held in the
 * non-static field {@link XMPushService#mPacketListener}. Creating our own {@link ClientEventDispatcher} via
 * {@link com.xiaomi.push.service.XMPushService#createClientEventDispatcher()} is therefore enough, with no reflection into
 * {@link com.xiaomi.smack.PacketListener}, while still reusing the official {@link PacketSync} processing so notification
 * packets are handled as usual.
 */

@Aspect
public class XMPushServiceAspect {
    XMPushServiceListener listener;

    @Around("execution(* com.xiaomi.push.service.XMPushService.onCreate(..)) && this(pushService)")
    public void onCreate(final ProceedingJoinPoint joinPoint, XMPushService pushService) throws Throwable {
        listener = Dependencies.instance().serviceListener(pushService);
        joinPoint.proceed();
        listener.created();
    }


    @Before("execution(* com.xiaomi.push.service.XMPushService.onStart(..)) && args(intent, startId)")
    public void onStart(final JoinPoint joinPoint, Intent intent, int startId) {
        listener.start(intent);
    }


    @Before("execution(* com.xiaomi.push.service.XMPushService.onDestroy(..))")
    public void onDestroy(final JoinPoint joinPoint) {
        listener.destroy();
    }

    @Before("execution(* com.xiaomi.smack.Connection.setConnectionStatus(..)) && args(newStatus, reason, e)")
    public void setConnectionStatus(final JoinPoint joinPoint,
                                    int newStatus, int reason, Exception e) {
        listener.connectionStatusChanged(ConnectionStatus.of(newStatus));
    }
}
