package top.trumeet.common.utils;

import android.content.Context;
import androidx.test.InstrumentationRegistry;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class UtilsTest {
    private Context appContext;

    @Before
    public void prepareContext () {
        appContext = InstrumentationRegistry.getTargetContext();
        Utils.context = appContext;
    }

    @Test
    public void isAppInstalled() throws Exception {
        assertTrue(Utils.isAppInstalled(appContext.getPackageName()));
    }

    @Test
    public void getString() throws Exception {
        assertEquals(Utils.getString(android.R.string.ok, appContext).toString(),
                appContext.getString(android.R.string.ok));
    }

}