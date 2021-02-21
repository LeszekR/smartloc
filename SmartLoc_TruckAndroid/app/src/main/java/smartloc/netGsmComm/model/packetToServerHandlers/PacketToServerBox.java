package smartloc.netGsmComm.model.packetToServerHandlers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.netGsmComm.model.SendStorage;
import smartloc.netGsmComm.model.packet.EPacketToServer;
import smartloc.netGsmComm.model.packet.PacketFormat;
import smartloc.netGsmComm.model.packet.PacketToServer;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Activate;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_ConfirmMessageReception;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_ConfirmMessageView;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_EventReport;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Message;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_MessagePart;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_MessageWithImage;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_PositionReport;
import smartloc.netGsmComm.model.packetToServerHandlers.toServerHandlers.PacketToServerHandler_Unknown;


@Singleton
public class PacketToServerBox {


    private final String TAG = getClass().getSimpleName();

    private final SendStorage sendStorage;

    private final PacketToServerHandler_Activate packetToServerHandler_Activate;
    private final PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception;
    private final PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView;
    private final PacketToServerHandler_EventReport packetToServerHandler_EventReport;
    private final PacketToServerHandler_Message packetToServerHandler_Message;
    private final PacketToServerHandler_MessagePart packetToServerHandler_MessagePart;
    private final PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage;
    private final PacketToServerHandler_PositionReport packetToServerHandler_PositionReport;
    private final PacketToServerHandler_Unknown packetToServerHandler_Unknown;


    // CONSTRUCTOR
    // ==============================================================================================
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
    // ==============================================================================================
    public PacketToServerHandler get(PacketToServer packet) {
        switch (packet.getEPacketToServer()) {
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


    public PacketToServer get(@NonNull String sendableString) {

        if (sendableString.isEmpty())
            throw MException.get(EProdException.PACKET_STRING_EMPTY, TAG);
        else if (sendableString.length() < 2)
            throw MException.get(EProdException.PACKET_STRING_NO_PAYLOAD, TAG);

        char firstChar = sendableString.charAt(0);

        PacketToServer packet = new PacketToServer(
                sendStorage.takeNextInternalPacketID(),
                ofSymbol(firstChar));

//        Packet packet = new Packet(
//                sendStorage.takeNextInternalPacketID(),
//                false,
//                null,
//                ofSymbol(firstChar));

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
    // ==============================================================================================
    @NonNull
    private EPacketToServer ofSymbol(char symbol) {
        for (EPacketToServer packetType : EPacketToServer.values()) {
            if (packetType.getSymbol() == symbol)
                return packetType;
        }
        return EPacketToServer.UNKNOWN;
    }
}