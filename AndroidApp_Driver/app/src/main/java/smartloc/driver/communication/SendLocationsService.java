package smartloc.driver.communication;

/**
 * Created by Leszek on 2017-09-29.
 * Service sending locations:
 * <p>
 * Locations to be sent are taken from PersistentData, where they are gathered by {@link LocationSender}
 * <p>
 * Sending procedure:
 * 1. creates compressed message from recorded locations,
 * 2. tries to send the compressed message to server via http
 * 3. if http is not accessible then tries every LOCS_SENDING_TRY_HTTP_INTERVAL
 * 4. if after LOCS_SENDING_WAIT_FOR_HTTP minutes http is still inaccessible then sends the locations via sms
 * (5. removes the sent locations from the scheduler if it does not do it - to be checked)
 * <p>
 * When it sends the locations:
 * - default : once LOCS_HISTORY_SENDING_INTERVAL
 * - additional : immediately when the server requests current location
 */
//==================================================================================================
public class SendLocationsService {

    // Constants
    // times in minutes
    // TODO: make them all global
    private static final int LOCS_SENDING_TRY_HTTP_INTERVAL = 5;
    private static final int LOCS_SENDING_WAIT_FOR_HTTP = 30;
    private static final int LOCS_HISTORY_SENDING_INTERVAL = 120;


    // CONSTRUCTOR
    //==============================================================================================


    //----------------------------------------------------------------------------------------------


    // SERVICE OVERRIDE
    //==============================================================================================


    // PUBLIC
    //==============================================================================================


    // PRIVATE
    //==============================================================================================
    // TODO: tu wstawić kompresję wiadomości pobranych z PersistentData
    // TODO: wywołać tę metodę przygotowując serię lokalizacji do wysłania
    private String locationsCompression(....) {

    }


    // GETTERS & SETTERS
    //==============================================================================================
}
