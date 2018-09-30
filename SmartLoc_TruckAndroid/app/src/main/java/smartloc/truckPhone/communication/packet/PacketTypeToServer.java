package smartloc.truckPhone.communication.packet;

import android.support.annotation.NonNull;

import smartloc.truckPhone.communication.packetToServerHandlers.*;

//==================================================================================================
public enum PacketTypeToServer {

    // Enum values
    UNKNOWN('?', false, false, new PacketToServerHandler_Unknown()),
    TEXT_MESSAGE('w', true, false, new PacketToServerHandler_TextMessage()),
    TEXT_MESSAGE_WITH_IMAGE('w', false, true, new PacketToServerHandler_TextMessageWithImage()),
    REPORT_POSITION('p', false, false, new PacketToServerHandler_ReportPosition()),
    CONFIRMED_TEXT_MESSAGE_RECEPTION('o', true, false, new PacketToServerHandler_ConfirmedTextMessageReception()),
    CONFIRMED_TEXT_MESSAGE_VIEW('c', true, false, new PacketToServerHandler_ConfirmedTextMessageView()),
    TEXT_MESSAGE_PART('s', true, false, new PacketToServerHandler_TextMessagePart()),
    MISSING_SMS_PARTS_REQUEST('b', true, false, new PacketToServerHandler_MissingSmsPartsRequest()),
    ACTIVATE('a', true, true, new PacketToServerHandler_Activate());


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
