package com.xiaomi.push.service;

import android.content.Intent;

import com.elvishew.xlog.Logger;
import com.elvishew.xlog.XLog;
import com.xiaomi.slim.Blob;
import com.xiaomi.smack.packet.Packet;
import com.xiaomi.xmpush.thrift.ActionType;

import org.aspectj.lang.JoinPoint;

import top.trumeet.common.BuildConfig;

/**
 * Modified ClientEventDispatcher that hooks packet receive handling.
 * <p>
 * Message flow on the framework side:
 * <p>
 * Broadcast 1: {@link PushConstants#MIPUSH_ACTION_MESSAGE_ARRIVED}
 * {@link MIPushEventProcessor} serializes the message and either broadcasts it or posts a notification; see
 * {@link MIPushEventProcessor#postProcessMIPushMessage(XMPushService, String, byte[], Intent, boolean)}, which sends the
 * broadcast to clients.
 * <p>
 * Broadcast 2: {@link PushConstants#MIPUSH_ACTION_NEW_MESSAGE}, also sent by {@link MIPushEventProcessor}. The intent is built in
 * {@link MIPushEventProcessor#buildIntent(byte[], long)} and sent from
 * {@link MIPushEventProcessor#postProcessMIPushMessage(XMPushService, String, byte[], Intent, boolean)}.
 * <p>
 * Broadcast 3: {@link PushConstants#MIPUSH_ACTION_ERROR}, sent by {@link MIPushClientManager#notifyError}.
 * <p>
 * On the receiving side, message intents are all handled by
 * {@link com.xiaomi.mipush.sdk.PushMessageProcessor#processIntent}.
 * <p>
 * Note: this point relays messages from the server to the framework and on to the target app, so request-type actions such as
 * {@link ActionType#Subscription} have nothing to intercept here and are only logged.
 */

public class LogClientEventDispatcherAspect {
    private static final String TAG = LogClientEventDispatcherAspect.class.getSimpleName();
    private static final Logger logger = XLog.tag(TAG).build();

    public void notifyPacketArrival(final JoinPoint joinPoint,
                                    XMPushService pushService, String chid, Object data) {
        logger.d(joinPoint.getSignature());
        if (data instanceof Blob) {
            Blob blob = (Blob) data;
            if (BuildConfig.DEBUG) {
                logger.d("blob arrival: " + chid + "; " + blob);
            }
        } else {
            Packet packet = (Packet) data;
            if (BuildConfig.DEBUG) {
                logger.d("packet arrival: " + chid + "; " + packet.toXML());
            }
        }
    }

}
