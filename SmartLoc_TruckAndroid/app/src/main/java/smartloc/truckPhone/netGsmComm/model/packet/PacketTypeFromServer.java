package smartloc.truckPhone.netGsmComm.model.packet;

import android.support.annotation.NonNull;

import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.*;


//==================================================================================================
public enum PacketTypeFromServer {

    UNKNOWN('?', new PacketFromServerHandler_Unknown()),
    ACTIVATION('a', new PacketFromServerHandler_Activation()),
    TEXT_MESSAGE('w', new PacketFromServerHandler_TextMessage()),
    SPECIFIC_REQUEST('k', new PacketFromServerHandler_SpecificRequest()),
    CONFIRMED_TEXT_MESSAGE_RECEPTION('o', new PacketFromServerHandler_ConfirmedTextMessageReception()),
    CONFIRMED_TEXT_MESSAGE_VIEW('c', new PacketFromServerHandler_ConfirmedTextMessageView()),
    TEXT_MESSAGE_PART('s', new PacketFromServerHandler_TextMessagePart()),
    MISSING_SMS_PARTS_REQUEST('b', new PacketFromServerHandler_MissingSMSPartsRequest()),
    ORDER('z', new PacketFromServerHandler_Order());

    //Data
    private char symbol;
    private PacketFromServerHandler handler;

    // PUBLIC
    //==============================================================================================
    PacketTypeFromServer(char symbol, PacketFromServerHandler handler) {
        this.symbol = symbol;
        this.handler = handler;
    }

    //----------------------------------------------------------------------------------------------
    @NonNull
    public static PacketTypeFromServer ofSymbol(char symbol) {
        for (PacketTypeFromServer packetType : PacketTypeFromServer.values()) {
            if (packetType.getSymbol() == symbol)
                return packetType;
        }

        return PacketTypeFromServer.UNKNOWN;
    }

    // GETTERS
    //==============================================================================================
    public char getSymbol() {
        return symbol;
    }
    public PacketFromServerHandler getHandler() {
        return handler;
    }
}
