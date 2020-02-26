package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeFromServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Activation;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_ConfirmedMessageReception;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_ConfirmedMessageView;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Message;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_MessagePart;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_MissingSMSPartsRequest;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Order;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_SpecificRequest;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers.PacketFromServerHandler_Unknown;


// =================================================================================================
@Singleton
public class PacketFromServerBox {


    private final String TAG = getClass().getSimpleName();

    private PacketFromServerHandler_Activation packetFromServerHandler_Activation;
    private PacketFromServerHandler_ConfirmedMessageReception packetFromServerHandler_ConfirmedMessageReception;
    private PacketFromServerHandler_ConfirmedMessageView packetFromServerHandler_ConfirmedMessageView;
    private PacketFromServerHandler_Message packetFromServerHandler_Message;
    private PacketFromServerHandler_MessagePart packetFromServerHandler_MessagePart;
    private PacketFromServerHandler_MissingSMSPartsRequest packetFromServerHandler_MissingSMSPartsRequest;
    private PacketFromServerHandler_Order packetFromServerHandler_Order;
    private PacketFromServerHandler_SpecificRequest packetFromServerHandler_SpecificRequest;
    private PacketFromServerHandler_Unknown packetFromServerHandler_Unknown;
    

    // CONSTRUCTOR
    // =============================================================================================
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
    // =============================================================================================
    public PacketFromServerHandler get(Packet packet) {
        switch (packet.getEPacketTypeFromServer()) {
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

    // ---------------------------------------------------------------------------------------------
    @NonNull
    public EPacketTypeFromServer ofSymbol(char symbol) {
        for (EPacketTypeFromServer packetType : EPacketTypeFromServer.values()) {
            if (packetType.getSymbol() == symbol)
                return packetType;
        }
        return EPacketTypeFromServer.UNKNOWN;
    }
}