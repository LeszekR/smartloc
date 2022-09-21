package smartloc.truckphone.netGsmComm.model.packetFromServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.netGsmComm.model.packet.EPacketFromServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketFromServer;


@Singleton
public class PacketFromServerHandlerBox {


    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    private final PacketFromServerHandler_Activation packetFromServerHandler_Activation;
    private final PacketFromServerHandler_ConfirmedMessageReception packetFromServerHandler_ConfirmedMessageReception;
    private final PacketFromServerHandler_ConfirmedMessageView packetFromServerHandler_ConfirmedMessageView;
    private final PacketFromServerHandler_Message packetFromServerHandler_Message;
    private final PacketFromServerHandler_MessagePart packetFromServerHandler_MessagePart;
    private final PacketFromServerHandler_MissingSMSPartsRequest packetFromServerHandler_MissingSMSPartsRequest;
    private final PacketFromServerHandler_Order packetFromServerHandler_Order;
    private final PacketFromServerHandler_SpecificRequest packetFromServerHandler_SpecificRequest;
    private final PacketFromServerHandler_Unknown packetFromServerHandler_Unknown;
    

    @Inject
    public PacketFromServerHandlerBox(
            @NonNull PacketFromServerHandler_Activation packetFromServerHandler_activation,
            @NonNull PacketFromServerHandler_ConfirmedMessageReception packetFromServerHandler_ConfirmedMessageReception,
            @NonNull PacketFromServerHandler_ConfirmedMessageView packetFromServerHandler_ConfirmedMessageView,
            @NonNull PacketFromServerHandler_Message packetFromServerHandler_Message,
            @NonNull PacketFromServerHandler_MessagePart packetFromServerHandler_MessagePart,
            @NonNull PacketFromServerHandler_MissingSMSPartsRequest packetFromServerHandler_MissingSMSPartsRequestissingSMSPartsRequestissingSMSPartsRequest,
            @NonNull PacketFromServerHandler_Order packetFromServerHandler_Order,
            @NonNull PacketFromServerHandler_SpecificRequest packetFromServerHandler_SpecificRequest,
            @NonNull PacketFromServerHandler_Unknown packetFromServerHandler_Unknown) {

        this.packetFromServerHandler_Activation = packetFromServerHandler_activation;
        this.packetFromServerHandler_ConfirmedMessageReception = packetFromServerHandler_ConfirmedMessageReception;
        this.packetFromServerHandler_ConfirmedMessageView = packetFromServerHandler_ConfirmedMessageView;
        this.packetFromServerHandler_Message = packetFromServerHandler_Message;
        this.packetFromServerHandler_MessagePart = packetFromServerHandler_MessagePart;
        this.packetFromServerHandler_MissingSMSPartsRequest = packetFromServerHandler_MissingSMSPartsRequestissingSMSPartsRequestissingSMSPartsRequest;
        this.packetFromServerHandler_Order = packetFromServerHandler_Order;
        this.packetFromServerHandler_SpecificRequest = packetFromServerHandler_SpecificRequest;
        this.packetFromServerHandler_Unknown = packetFromServerHandler_Unknown;
    }


    public PacketFromServerHandler getHandlerFromServer(PacketFromServer packet) {
        return getHandlerFromServer(packet.getEPacketFromServer());
    }

    public PacketFromServerHandler getHandlerFromServer(EPacketFromServer ePacketFromServer) {
        switch (ePacketFromServer) {
            case ACTIVATION:
                return packetFromServerHandler_Activation;
            case CONFIRMED_MESSAGE_RECEPTION:
                return packetFromServerHandler_ConfirmedMessageReception;
            case CONFIRMED_TEXT_MESSAGE_VIEW:
                return packetFromServerHandler_ConfirmedMessageView;
            case MESSAGE:
                return packetFromServerHandler_Message;
            case MESSAGE_PART:
                return packetFromServerHandler_MessagePart;
            case MISSING_SMS_PARTS_REQUEST:
                return packetFromServerHandler_MissingSMSPartsRequest;
            case ORDER:
                return packetFromServerHandler_Order;
            case SPECIFIC_REQUEST:
                return packetFromServerHandler_SpecificRequest;
            case UNKNOWN:
                return packetFromServerHandler_Unknown;
            default:
                throw MException.get(EProdException.PACKET_TYPE_ERROR, TAG);
        }
    }
}