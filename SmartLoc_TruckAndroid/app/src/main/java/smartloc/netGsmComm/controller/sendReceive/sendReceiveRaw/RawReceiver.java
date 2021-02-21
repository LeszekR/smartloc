package smartloc.netGsmComm.controller.sendReceive.sendReceiveRaw;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.Receiver;
import smartloc.netGsmComm.controller.sendReceive.sendReceiveRaw.rawNetwork.RawSenderHttp;
import smartloc.netGsmComm.model.packet.CompositePacketFactory;
import smartloc.netGsmComm.model.packet.CompositePacketFromServer;
import smartloc.utils.debugTools.MyLog;


@Singleton
public class RawReceiver {

    private static final String LOG_TAG = "RawReceiver";

    private final Receiver receiver;
    private final CompositePacketFactory compositePacketFactory;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public RawReceiver (
            @NonNull Receiver receiver,
            @NonNull CompositePacketFactory compositePacketFactory,
            @NonNull RawSenderHttp rawSenderHttp) {

        this.receiver = receiver;
        this.compositePacketFactory = compositePacketFactory;

        // This creates circular dependency.
        // It enables RawSenderHttp to call RawReceiver.received() on sending hasSuccess.
        rawSenderHttp.setRawReceiver(this);
    }


    // PUBLIC
    //==============================================================================================
    public void received(@NonNull String message) {
        MyLog.v(LOG_TAG, "Received message from server: " + message);

        CompositePacketFromServer compositePacket = compositePacketFactory.getCompositeFrom(message);
        receiver.received(compositePacket);
    }
}
