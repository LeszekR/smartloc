package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketFormat;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_ConfirmMessageReception;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_ConfirmMessageView;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_EventReport;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Message;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_MessagePart;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_MessageWithImage;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_PositionReport;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Unknown;


// =================================================================================================
@Singleton
public class PacketToServerBox {


    private final String TAG = getClass().getSimpleName();

    private SendStorage sendStorage;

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
    public PacketToServerBox(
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

        this.sendStorage = sendStorage;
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
    public PacketToServerHandler get(Packet packet) {
        switch (packet.getEPacketTypeToServer()) {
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
    public Packet get(@NonNull String sendableString) {

        if (sendableString.isEmpty())
            throw MException.get(EProdException.PACKET_STRING_EMPTY, TAG);

        char firstChar = sendableString.charAt(0);

        Packet packet = new Packet(
                sendStorage.takeNextInternalPacketID(),
                false,
                null,
                ofSymbol(firstChar));

        // payload
        List<String> vars = new ArrayList<>();
        Collections.addAll(vars,
                sendableString
                        .substring(1)
                        .split(Pattern.quote(String.valueOf(PacketFormat.VARIABLE_SEPARATOR)), -1));
        packet.setVars(vars);

        return packet;
    }


    // PRIVATE
    // =============================================================================================
    @NonNull
    private EPacketTypeToServer ofSymbol(char symbol) {
        for (EPacketTypeToServer packetType : EPacketTypeToServer.values()) {
            if (packetType.getSymbol() == symbol)
                return packetType;
        }
        return EPacketTypeToServer.UNKNOWN;
    }
}