package smartloc.truckphone.globals.configuration;

/**
 * String constants of the app. Static, need never to be replaced for tests.
 */
public class StringConstants {



    // CONSTRUCTOR
    //==============================================================================================
    private StringConstants() {}


    // APP'S PARAMS
    // ........................................................................
    public static final String MAIN_TAG = "SMARTLOC";


    // MESSAGE TO SERVER KEYS
    // ........................................................................
    /**
     * Klucz stosowany do oznaczania COMPOSITE_PACKET
     */
    public static final String COMPOSITE_PACKET_KEY = "w";

    /**
     * Klucz stosowany do oznaczenia hasła
     */
    public static final String PASSWORD_KEY = "p";

    /**
     * Klucz stosowany do oznaczania numeru telefonu
     */
    public static final String PHONE_NUMBER_KEY = "t";


    // REQUEST CODES
    // ........................................................................
//    /**
//     * Kod żądania RODO
//     */
//    public static final int RODO_AGREEMENT_REQUEST_CODE = 1000;
//
//    /**
//     * Kod odpowiedzi RODO
//     */
//    public static final String RODO_RESPONSE = "rodo_response";

    /**
     * Kod żądania uprawnień
     */
    public static final int PERMISSIONS_REQUEST_CODE = 12345;


    // UTILITY CONSTANTS
    // ........................................................................
    public static final String SAVED_LIST_SEPARATOR = "#";
}
