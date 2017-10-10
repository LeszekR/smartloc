package smartloc.driver.tracking.LocationMonitorService;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import smartloc.driver.communication.SenderScheduler;


//==================================================================================================
/** Klasa rozszerzająca <b>BroadcastReceiver</b> mająca za zadanie odbieranie komunikatów
 * wysyłanych przez serwis <b>LocationSendService</b>
 * @author Dominik Kreński
 * @version 1.0
 * @since 19-09-2017
 */
public class LocationSendReceiver extends BroadcastReceiver {

    /** komunikat odbierany przez klasę */
    public final static String SECOND_RECEIVER_MESSAGE = "SECOND_BROADCAST_RECEIVER";

    /** tag dla logów */
    private final static String LOG_TAG = "SECOND_RECEIVER";


    // BROADCAST RECEIVER
    //==============================================================================================
    /**
     * Metoda wywoływana podczas otrzymywania komunikatów od LocationSendService
     * @param context przekazany kontekst wywołania
     * @param intent przekazana intencja
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        new SenderScheduler().trySendScheduledPackets();
    }
}
