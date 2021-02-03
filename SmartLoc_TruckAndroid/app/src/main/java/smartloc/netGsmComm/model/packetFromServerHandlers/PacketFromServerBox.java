package smartloc.netGsmComm.model.packetFromServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.netGsmComm.model.packet.EPacketFromServer;
import smartloc.netGsmComm.model.packet.Packet;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Message;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_MessagePart;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_MissingSMSPartsRequest;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Order;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_SpecificRequest;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Unknown;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Activation;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_ConfirmedMessageReception;
import smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_ConfirmedMessageView;


// ==================================================================================================
@Singleton
public class PacketFromServerBox {


    private final String TAG = getClass().getSimpleName();

    private final PacketFromServerHandler_Activation packetFromServerHandler_Activation;
    private final PacketFromServerHandler_ConfirmedMessageReception packetFromServerHandler_ConfirmedMessageReception;
    private final PacketFromServerHandler_ConfirmedMessageView packetFromServerHandler_ConfirmedMessageView;
    private final PacketFromServerHandler_Message packetFromServerHandler_Message;
    private final PacketFromServerHandler_MessagePart packetFromServerHandler_MessagePart;
    private final PacketFromServerHandler_MissingSMSPartsRequest packetFromServerHandler_MissingSMSPartsRequest;
    private final PacketFromServerHandler_Order packetFromServerHandler_Order;
    private final PacketFromServerHandler_SpecificRequest packetFromServerHandler_SpecificRequest;
    private final PacketFromServerHandler_Unknown packetFromServerHandler_Unknown;
    

    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public PacketFromServerBox(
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


    // PUBLIC
    // ==============================================================================================
    public PacketFromServerHandler get(Packet packet) {
        switch (packet.getEPacketFromServer()) {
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


    @NonNull
    public EPacketFromServer ofSymbol(char symbol) {
        for (EPacketFromServer packetType : EPacketFromServer.values()) {
            if (packetType.getSymbol() == symbol)
                return packetType;
        }
        return EPacketFromServer.UNKNOWN;
    }
}