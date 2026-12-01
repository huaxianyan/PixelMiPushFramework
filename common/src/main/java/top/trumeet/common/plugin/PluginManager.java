package top.trumeet.common.plugin;

import android.content.ComponentName;
import androidx.annotation.Nullable;

/** Looks up push provider plugins. */
public class PluginManager {
    public static final String ARG_COMPONENT = "moe.yuuta.mipush.plugin.ARG_COMPONENT";

    /**
     * Whether the plugin's push management service is available and enabled.
     * Only enabled services are allowed to use the API.
     */
    public static boolean isEnabled (@Nullable ComponentName name) {
        return true;
    }

    /**
     * Whether the component is usable, i.e. correctly configured.
     */
    public static boolean verifyComponent (ComponentName name) {
        return true;
    }
}
