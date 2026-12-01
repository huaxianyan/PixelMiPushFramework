package top.trumeet.common.ita;

import android.content.Context;


public interface ITopActivity {

    boolean isEnabled(Context context);

    void guideToEnable(Context context);

    boolean isAppForeground(Context context, String packageName);
}
