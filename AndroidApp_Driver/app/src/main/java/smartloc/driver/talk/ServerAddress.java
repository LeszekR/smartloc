package smartloc.driver.talk;

public class ServerAddress {
    //Constants
    private static final String ServerURL = "http://31.179.162.230";
    private static final String PHPSubdirectory = "php";
    private static final String GetAddress = "0003_daj_adresy.php";
    private static final String GetGroups = "0003_daj_grupy.php";

    public static String AddressOf(MessageTypeToServer messageType) {
        switch(messageType) {
            // TODO
            default: throw new RuntimeException("Unknown message type.");
        }
    }

    private static String AddressOf_GetAddress() {
        return BuildAddress(GetAddress);
    }

    private static String AddressOf_GetGroups() {
        return BuildAddress(GetGroups);
    }

    private static String BuildAddress(String file) {
        return ServerURL + "/" + PHPSubdirectory + "/" + file;
    }
}
