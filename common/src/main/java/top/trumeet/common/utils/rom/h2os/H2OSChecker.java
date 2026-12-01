package top.trumeet.common.utils.rom.h2os;

import top.trumeet.common.utils.rom.RomChecker;

public class H2OSChecker implements RomChecker {
    @Override
    public boolean check() {
        try {
            // Only H2OS ships this class.
            Class opFeatures = Class.forName("com.oneplus.sdk.utils.OpFeatures");
            System.out.println(opFeatures);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }
}
