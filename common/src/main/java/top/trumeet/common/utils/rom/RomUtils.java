package top.trumeet.common.utils.rom;

import androidx.annotation.IntDef;
import androidx.annotation.RestrictTo;

import top.trumeet.common.utils.rom.h2os.H2OSChecker;
import top.trumeet.common.utils.rom.miui.MiuiChecker;

public class RomUtils {
    // AOSP and near-AOSP builds, excluding CyanogenMod and LineageOS
    public static final int ROM_AOSP = 0;
    // Official MIUI (global and China) plus modified builds
    public static final int ROM_MIUI = 1;
    // HydrogenOS
    public static final int ROM_H2OS = 2;
    // CyanogenMod
    public static final int ROM_CYANOGEN_MOD = 3;
    // LineageOS
    public static final int ROM_LINEAGE_OS = 4;
    // Unknown; no code path returns this
    public static final int ROM_UNKNOWN = -1;

    @IntDef(value = {
            ROM_UNKNOWN,
            ROM_AOSP,
            ROM_MIUI,
            ROM_H2OS,
            ROM_CYANOGEN_MOD,
            ROM_LINEAGE_OS
    })
    @RestrictTo(RestrictTo.Scope.LIBRARY)
    private @interface RomType {
    }

    @RomType
    public static int getOs() {
        // Check vendor ROMs first: AOSP-likes are too similar to tell apart.
        if (new MiuiChecker().check()) {
            return ROM_MIUI;
        }
        if (new H2OSChecker().check()) {
            return ROM_H2OS;
        }
        if (new CyanogenModChecker().check()) {
            return ROM_CYANOGEN_MOD;
        }
        if (new LineageOSChecker().check()) {
            return ROM_LINEAGE_OS;
        }
        return ROM_UNKNOWN;
    }

    /**
     * @deprecated {@link #getOs()}
     */
    @Deprecated
    public static boolean isMiui () {
        return new MiuiChecker().check();
    }
}
