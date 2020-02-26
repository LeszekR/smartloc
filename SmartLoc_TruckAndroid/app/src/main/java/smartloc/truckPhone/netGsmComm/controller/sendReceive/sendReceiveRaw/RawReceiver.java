package smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.Receiver;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacket;
import smartloc.truckPhone.netGsmComm.model.packet.CompositePacketFactory;
import smartloc.truckPhone.utils.debugTools.MyLog;


//==================================================================================================
@Singleton
public class RawReceiver {

    private static final String LOG_TAG = "RawReceiver";

    private Receiver receiver;
    private CompositePacketFactory compositePacketFactory;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public RawReceiver (
            @NonNull Receiver receiver,
            @NonNull CompositePacketFactory compositePacketFactory,
            @NonNull RawSenderHttp rawSenderHttp) {

        this.receiver = receiver;
        this.compositePacketFactory = compositePacketFactory;

        // This creates circular dependency.
        // It is necessary for RawSenderHttp to call RawReceiver.received() on sending success.
        rawSenderHttp.setRawReceiver(this);
    }


    // PUBLIC
    //==============================================================================================
    public void received(@NonNull String message) {
        MyLog.v(LOG_TAG, "Received message from server: " + message);

        CompositePacket compositePacket = compositePacketFactory.get(message, true);
        receiver.received(compositePacket);
    }
}
