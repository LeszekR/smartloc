package smartloc.driver;

import android.webkit.JavascriptInterface;

public class GlobalJavascriptInterface {
    //Constants
    public static final String NAME_IN_JAVASCRIPT = "Android";

    @JavascriptInterface
    public void copyLocation(float latitude, float longitude)
    {
        Util.copyToClipboard(Util.latitudeToString(latitude) + " " + Util.longitudeToString(longitude));
    }
}
