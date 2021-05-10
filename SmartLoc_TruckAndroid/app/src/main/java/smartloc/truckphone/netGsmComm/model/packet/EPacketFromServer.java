package smartloc.truckphone.netGsmComm.model.packet;

import org.jetbrains.annotations.NotNull;

public enum EPacketFromServer {

    ACTIVATION('a'),
    CONFIRMED_MESSAGE_RECEPTION('o'),
    CONFIRMED_TEXT_MESSAGE_VIEW('c'),
    MESSAGE('w'),
    MESSAGE_PART('s'),
    MISSING_SMS_PARTS_REQUEST('b'),
    ORDER('z'),
    SPECIFIC_REQUEST('k'),
    UNKNOWN('?');

//    UNKNOWN('?', new PacketFromServerHandler_Unknown()),
//    ACTIVATION('a', new PacketFromServerHandler_Activation()),
//    MESSAGE('w', new PacketFromServerHandler_Message()),
//    SPECIFIC_REQUEST('k', new PacketFromServerHandler_SpecificRequest()),
//    CONFIRMED_MESSAGE_RECEPTION('o', new PacketFromServerHandler_ConfirmedMessageReception()),
//    CONFIRMED_TEXT_MESSAGE_VIEW('c', new PacketFromServerHandler_ConfirmedMessageView()),
//    MESSAGE_PART('s', new PacketFromServerHandler_MessagePart()),
//    MISSING_SMS_PARTS_REQUEST('b', new PacketFromServerHandler_MissingSMSPartsRequest()),
//    ORDER('z', new PacketFromServerHandler_Order());
//
    //Data
    private final char symbol;
//    private PacketFromServerHandler handler;

    // PUBLIC
    //==============================================================================================
    EPacketFromServer(char symbol) {
        this.symbol = symbol;
    }
//    EPacketTypeFromServer(char symbol, PacketFromServerHandler handler) {
//        this.symbol = symbol;
//        this.handler = handler;
//    }

//    //    @NonNull
//    public static EPacketTypeFromServer ofSymbol(char symbol) {
//        for (EPacketTypeFromServer packetType : EPacketTypeFromServer.values()) {
//            if (packetType.getSymbol() == symbol)
//                return packetType;
//        }
//
//        return EPacketTypeFromServer.UNKNOWN;
//    }

    // GETTERS
    //==============================================================================================
    public char getSymbol() {
        return symbol;
    }
//    public PacketFromServerHandler getHandler() {
//        return handler;
//    }

    @NotNull
    public static EPacketFromServer ofSymbol(char symbol) {
        for (EPacketFromServer packetType : EPacketFromServer.values())
            if (packetType.getSymbol() == symbol)
                return packetType;
        return EPacketFromServer.UNKNOWN;
    }
}
