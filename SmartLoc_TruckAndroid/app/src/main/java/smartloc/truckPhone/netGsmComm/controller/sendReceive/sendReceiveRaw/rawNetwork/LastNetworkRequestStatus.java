package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork;

//==================================================================================================
public class LastNetworkRequestStatus {

    //Data
    private int statusCode;
    private String response;
    private String usedPassword;

    //----------------------------------------------------------------------------------------------
    public LastNetworkRequestStatus(int statusCode, String response, String usedPassword) {
        this.statusCode = statusCode;
        this.response = response;
        this.usedPassword = usedPassword;
    }

    //Getters
    //----------------------------------------------------------------------------------------------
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
