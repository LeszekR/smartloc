package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;


// =================================================================================================
@Singleton
public class PacketToServerHandlers {


    private final String TAG = getClass().getSimpleName();

    private PacketToServerHandler_Activate packetToServerHandler_Activate;
    private PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception;
    private PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView;
    private PacketToServerHandler_EventReport packetToServerHandler_EventReport;
    private PacketToServerHandler_Message packetToServerHandler_Message;
    private PacketToServerHandler_MessagePart packetToServerHandler_MessagePart;
    private PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage;
    private PacketToServerHandler_PositionReport packetToServerHandler_PositionReport;
    private PacketToServerHandler_Unknown packetToServerHandler_Unknown;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerHandlers(
            @NonNull PacketToServerHandler_Activate packetToServerHandler_Activate,
            @NonNull PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception,
            @NonNull PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView,
            @NonNull  PacketToServerHandler_EventReport packetToServerHandler_EventReport,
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


    // PUBLIC
    // =============================================================================================
    public PacketToServerHandler get(EPacketTypeToServer typeToServer) {
        switch (typeToServer) {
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

    // ---------------------------------------------------------------------------------------------
    @NonNull
    public EPacketTypeToServer ofSymbol(char symbol) {
        for (EPacketTypeToServer packetType : EPacketTypeToServer.values()) {
            if (packetType.getSymbol() == symbol)
                return packetType;
        }
        return EPacketTypeToServer.UNKNOWN;
    }
}