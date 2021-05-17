package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork;

public class LastNetworkRequestStatus {

    //Data
    private final int statusCode;
    private final String response;
    private final String usedPassword;

    public LastNetworkRequestStatus(int statusCode, String response, String usedPassword) {
        this.statusCode = statusCode;
        this.response = response;
        this.usedPassword = usedPassword;
    }

    //Getters
    public int getStatusCode() {
        return statusCode;
    }
    public String getResponse() {
        return response;
    }
    public String getUsedPassword() {
        return usedPassword;
    }
}
