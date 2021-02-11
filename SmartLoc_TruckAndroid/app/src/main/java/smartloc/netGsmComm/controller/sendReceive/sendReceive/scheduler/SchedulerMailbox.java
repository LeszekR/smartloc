package smartloc.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.features.tracking.model.Position;
import smartloc.netGsmComm.model.packet.Packet;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_PositionReport;


// ==================================================================================================
@Singleton
public class SchedulerMailbox {


    private final String TAG = getClass().getSimpleName();

    private final SchedulerOutbox schedulerOutbox;
    private final PacketToServerHandler_PositionReport packetToServerHandler_PositionReport;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public SchedulerMailbox(
            @NonNull SchedulerOutbox schedulerOutbox,
            @NonNull PacketToServerHandler_PositionReport packetToServerHandler_PositionReport) {

        this.schedulerOutbox = schedulerOutbox;
        this.packetToServerHandler_PositionReport = packetToServerHandler_PositionReport;
    }



    // MAILBOX - FOR PACKETS WITH POSITION ALREADY PROVIDED
    // ==============================================================================================
    public void savePosition(@NonNull Position position) {
        Packet packet = packetToServerHandler_PositionReport.build(position);
        schedulerOutbox.schedule(packet, false);
    }
}
