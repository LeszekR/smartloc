package smartloc.driver;

import android.content.Context;
import android.telephony.TelephonyManager;

import smartloc.driver.debug.FakePhoneNumber;

public class Util {
    public static String translate(int id) {
        return Main.getInstance().getString(id);
    }

    public static String getPhoneNumber() {
        if(FakePhoneNumber.NUMBER != null)
            return FakePhoneNumber.NUMBER;

        TelephonyManager tMgr = (TelephonyManager) Main.getInstance().getSystemService(Context.TELEPHONY_SERVICE);
        return tMgr.getLine1Number();
    }

    public static long getTimeEpoch() {
        return System.currentTimeMillis();
    }
}
