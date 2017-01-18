package smartloc.driver;

import android.content.Context;
import android.telephony.TelephonyManager;

public class Util {
    public static String translate(int id) {
        return Main.getInstance().getString(id);
    }

    public static String getPhoneNumber() {
        TelephonyManager tMgr = (TelephonyManager) Main.getInstance().getSystemService(Context.TELEPHONY_SERVICE);
        return tMgr.getLine1Number();
    }

    public static long getTimeEpoch() {
        return System.currentTimeMillis();
    }
}
