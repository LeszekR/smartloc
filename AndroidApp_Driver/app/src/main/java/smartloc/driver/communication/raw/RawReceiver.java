package smartloc.driver.communication.raw;

import android.util.Log;

import smartloc.driver.Main;
import smartloc.driver.communication.CompositePacket;

public class RawReceiver {
    //Constants
    private static final String LOG_TAG = "RawReceiver";

    public void received(String message) {
        Log.v(LOG_TAG, "Received message from server: " + message);

        CompositePacket compositePacket = new CompositePacket(message, true);
        Main.getInstance().getReceiver().received(compositePacket);
    }
}
