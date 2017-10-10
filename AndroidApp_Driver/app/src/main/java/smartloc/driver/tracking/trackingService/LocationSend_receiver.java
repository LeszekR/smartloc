package smartloc.driver.tracking.trackingService;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import smartloc.driver.communication.SenderScheduler;


//==================================================================================================
/** Klasa rozszerzająca <b>BroadcastReceiver</b> mająca za zadanie odbieranie komunikatów
 * wysyłanych przez serwis <b>LocationSend_service</b>
 * @author Dominik Kreński
 * @version 1.0
 * @since 19-09-2017
 */
public class LocationSend_receiver extends BroadcastReceiver {

    /** komunikat odbierany przez klasę */
    public final static String SECOND_RECEIVER_MESSAGE = "LOCATION_SEND_RECEIVER";

    /** tag dla logów */
    private final static String LOG_TAG = "SECOND_RECEIVER";


    // BROADCAST RECEIVER
    //==============================================================================================
    /**
     * Metoda wywoływana podczas otrzymywania komunikatów od LocationSend_service
     * @param context przekazany kontekst wywołania
     * @param intent przekazana intencja
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(LOG_TAG, "location_sender_receiver");
        new SenderScheduler().trySendScheduledPackets();
    }
}
