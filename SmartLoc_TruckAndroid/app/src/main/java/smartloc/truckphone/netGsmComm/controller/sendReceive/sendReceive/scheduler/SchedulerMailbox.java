package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckphone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_PositionReport;


@Singleton
public class SchedulerMailbox {

    private final String TAG = getClass().getSimpleName();

    private final SchedulerOutbox schedulerOutbox;
    private final PacketToServerHandler_Activate packetToServerHandler_Activate;
    private final PacketToServerHandler_PositionReport packetToServerHandler_PositionReport;


    /** CONSTRUCTOR */
    // ==============================================================================================
    @Inject
    public SchedulerMailbox(
            @NonNull SchedulerOutbox schedulerOutbox,
            @NonNull PacketToServerHandler_Activate packetToServerHandler_Activate,
            @NonNull PacketToServerHandler_PositionReport packetToServerHandler_PositionReport) {

        this.schedulerOutbox = schedulerOutbox;
        this.packetToServerHandler_Activate = packetToServerHandler_Activate;
        this.packetToServerHandler_PositionReport = packetToServerHandler_PositionReport;
    }


    /** MAILBOX - FOR PACKETS WITH POSITION ALREADY PROVIDED */
    // ==============================================================================================
    public void savePosition(@NonNull Position position) {
        PacketToServer packet = packetToServerHandler_PositionReport.build(position);
        schedulerOutbox.schedule(packet, false);
    }

    public void schedulePasswordRequest(@NonNull String firebaseId) {
        PacketToServer packet = packetToServerHandler_Activate.build(firebaseId);
//        scheduleWithPosition(packet);
        schedulerOutbox.schedule(packet, true);
    }

}
