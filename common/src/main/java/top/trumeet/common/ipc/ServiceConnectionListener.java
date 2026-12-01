package top.trumeet.common.ipc;

import android.os.IBinder;

public abstract class ServiceConnectionListener {
    public abstract void onReady (IBinder binder);

    public void onDisconnected () {}
}
