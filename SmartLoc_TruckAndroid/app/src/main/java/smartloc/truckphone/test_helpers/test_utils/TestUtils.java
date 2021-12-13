package smartloc.truckphone.test_helpers.test_utils;

import android.os.Build;

public class TestUtils {

    /** check if app is being tested and with what runner
    * https://stackoverflow.com/questions/6776689/is-it-possible-to-find-out-if-an-android-application-runs-as-part-of-an-instrume
    */
    public static boolean isRobolectricTest() {
        String device = Build.DEVICE;
        String product = Build.PRODUCT;

        if (device == null)
            device = "";

        if (product == null)
            product = "";

        return device.equals("robolectric") && product.equals("robolectric");
    }

}
