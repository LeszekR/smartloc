package smartloc.truckPhone.netGsmComm.model.packet;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Activate;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmMessageReception;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_ConfirmMessageView;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_PositionReport;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_SmsMissingPartsRequest;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Message;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_TextMessagePart;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_MessageWithImage;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandler_Unknown;

//==================================================================================================
public enum PacketTypeToServer {

    // Enum values
    UNKNOWN('?', false, false, new PacketToServerHandler_Unknown()),
    ACTIVATE('a', true, true, new PacketToServerHandler_Activate()),
    CONFIRMED_TEXT_MESSAGE_RECEPTION('o', true, false, new PacketToServerHandler_ConfirmMessageReception()),
    CONFIRMED_TEXT_MESSAGE_VIEW('c', true, false, new PacketToServerHandler_ConfirmMessageView()),
    MISSING_SMS_PARTS_REQUEST('b', true, false, new PacketToServerHandler_SmsMissingPartsRequest()),
    REPORT_POSITION('p', false, false, new PacketToServerHandler_PositionReport()),
    TEXT_MESSAGE('w', true, false, new PacketToServerHandler_Message()),
    TEXT_MESSAGE_PART('s', true, false, new PacketToServerHandler_TextMessagePart()),
    TEXT_MESSAGE_WITH_IMAGE('w', false, true, new PacketToServerHandler_MessageWithImage());


    //Data
    private char symbol;
    private boolean canBeSentViaSms;
    private boolean hasToBeSentIndividually;
    private PacketToServerHandler handler;


    // Constructor
    //==============================================================================================
    PacketTypeToServer(
            char symbol,
            boolean canBeSentViaSms,
            boolean hasToBeSentIndividually,
            PacketToServerHandler handler) {
        
        this.symbol = symbol;
        this.canBeSentViaSms = canBeSentViaSms;
        this.hasToBeSentIndividually = hasToBeSentIndividually;
        this.handler = handler;
    }


    // Methods
    //==============================================================================================
    @NonNull
    static PacketTypeToServer ofSymbol(char symbol) {
        for (PacketTypeToServer packetType : PacketTypeToServer.values()) {
            if (packetType.getSymbol() == symbol)
                return packetType;
        }
        return PacketTypeToServer.UNKNOWN;
    }


    //Getters
    //==============================================================================================
    public char getSymbol() {
        return symbol;
    }
    public boolean getCanBeSentViaSms() {
        return canBeSentViaSms;
    }
    public boolean getHasToBeSentIndividually() {
        return hasToBeSentIndividually;
    }
    public PacketToServerHandler getHandler() {
        return handler;
    }
}
