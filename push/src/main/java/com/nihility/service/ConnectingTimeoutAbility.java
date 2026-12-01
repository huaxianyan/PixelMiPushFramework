package com.nihility.service;

import com.elvishew.xlog.Logger;
import com.elvishew.xlog.XLog;
import com.nihility.service.XMPushServiceListener.ConnectionStatus;
import com.xiaomi.push.service.XMPushService;

/**
 * Arms the SDK's own connecting-timeout watchdog, which the SDK ships but never starts.
 *
 * <p>{@link XMPushService#setConnectingTimeout()} is a mechanism the SDK already designed: 15 seconds
 * after entering connecting without completing the handshake it calls
 * {@code disconnect(ERROR_CONNECTIING_TIMEOUT, null)}, putting the state machine back into
 * disconnected and triggering the access point penalty (IP switch) through reason 18, after which
 * reconnectionFailed schedules one more connection. {@code Connection.setConnectionStatus} cancels
 * the watchdog with {@code removeJobs(10)} whenever the status turns connected or disconnected, so
 * the loop is complete — yet nothing in the whole SDK ever calls setConnectingTimeout(), so the
 * watchdog was never armed.
 *
 * <p>The consequence is that connecting can stay forever: {@code XMPushService.connect()} discards
 * every later reconnect with "try to connect while connecting.", and {@code networkChanged()} no
 * longer triggers a reconnect either because of {@code !isConnecting()}, until TCP reports an error
 * on its own. Device logs have shown a stall of 1 hour 52 minutes.
 *
 * <p>The connection status enters connecting in exactly one place ({@code SocketConnection.connect()}
 * calls {@code setConnectionStatus(0, 0, null)}), so re-arming the watchdog here on every status
 * change covers every connection attempt.
 */
public class ConnectingTimeoutAbility implements XMPushServiceListener {
    private static final Logger logger = XLog.tag(ConnectingTimeoutAbility.class.getSimpleName()).build();

    private final XMPushService pushService;

    public ConnectingTimeoutAbility(XMPushService pushService) {
        this.pushService = pushService;
    }

    @Override
    public void connectionStatusChanged(ConnectionStatus connectionStatus) {
        if (connectionStatus != ConnectionStatus.connecting) {
            return;
        }

        try {
            logger.d("arm the connecting timeout watchdog");
            pushService.setConnectingTimeout();
        } catch (Throwable e) {
            // This callback sits on a Connection.setConnectionStatus advice point; throwing out of it would break the SDK's own status update.
            logger.e("cannot arm the connecting timeout watchdog", e);
        }
    }
}
