package smartloc.truckphone.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.netGsmComm.model.SendStorage;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;


@Singleton
public class PacketToServerHandlerBox {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    private final PacketToServerHandler_Activate packetToServerHandler_Activate;
    private final PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception;
    private final PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView;
    private final PacketToServerHandler_EventReport packetToServerHandler_EventReport;
    private final PacketToServerHandler_Message packetToServerHandler_Message;
    private final PacketToServerHandler_MessagePart packetToServerHandler_MessagePart;
    private final PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage;
    private final PacketToServerHandler_PositionReport packetToServerHandler_PositionReport;
    private final PacketToServerHandler_Unknown packetToServerHandler_Unknown;


    @Inject
    public PacketToServerHandlerBox(
            @NonNull SendStorage sendStorage,
            @NonNull PacketToServerHandler_Activate packetToServerHandler_Activate,
            @NonNull PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception,
            @NonNull PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView,
            @NonNull PacketToServerHandler_EventReport packetToServerHandler_EventReport,
            @NonNull PacketToServerHandler_Message packetToServerHandler_Message,
            @NonNull PacketToServerHandler_MessagePart packetToServerHandler_MessagePart,
            @NonNull PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage,
            @NonNull PacketToServerHandler_PositionReport packetToServerHandler_PositionReport,
            @NonNull PacketToServerHandler_Unknown packetToServerHandler_Unknown) {

        this.packetToServerHandler_Activate = packetToServerHandler_Activate;
        this.packetToServerHandler_ConfirmMessageReception = packetToServerHandler_ConfirmMessageReception;
        this.packetToServerHandler_ConfirmMessageView = packetToServerHandler_ConfirmMessageView;
        this.packetToServerHandler_EventReport = packetToServerHandler_EventReport;
        this.packetToServerHandler_Message = packetToServerHandler_Message;
        this.packetToServerHandler_MessagePart = packetToServerHandler_MessagePart;
        this.packetToServerHandler_MessageWithImage = packetToServerHandler_MessageWithImage;
        this.packetToServerHandler_PositionReport = packetToServerHandler_PositionReport;
        this.packetToServerHandler_Unknown = packetToServerHandler_Unknown;
    }

    public PacketToServerHandler get(PacketToServer packet) {
        return get(packet.getEPacketToServer());
    }

    public PacketToServerHandler get(EPacketToServer ePacketToServer) {
        switch (ePacketToServer) {
            case ACTIVATE:
                return packetToServerHandler_Activate;
            case CONFIRMED_MESSAGE_RECEPTION:
                return packetToServerHandler_ConfirmMessageReception;
            case CONFIRMED_MESSAGE_VIEW:
                return packetToServerHandler_ConfirmMessageView;
            case EVENT_REPORT:
                return packetToServerHandler_EventReport;
            case MESSAGE:
                return packetToServerHandler_Message;
            case MESSAGE_PART:
                return packetToServerHandler_MessagePart;
            case MESSAGE_WITH_IMAGE:
                return packetToServerHandler_MessageWithImage;
            case POSITION_REPORT:
                return packetToServerHandler_PositionReport;
            case UNKNOWN:
                return packetToServerHandler_Unknown;
            default:
                throw MException.get(EProdException.PACKET_TYPE_ERROR, TAG);
        }
    }
}