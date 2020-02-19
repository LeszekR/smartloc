package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
public class RawReceiver {

    //Constants
    private static final String LOG_TAG = "RawReceiver";



    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public RawReceiver () {}


    // PUBLIC
    //==============================================================================================
    public void received(@NonNull String message) {
        MyLog.v(LOG_TAG, "Received message from server: " + message);

        CompositePacket compositePacket = new CompositePacket(message, true);
        Main.getInstance().getReceiver().received(compositePacket);
    }
}
