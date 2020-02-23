package smartloc.truckPhone.netGsmComm.model.packet;

//==================================================================================================
public enum EPacketTypeToServer {

    // Enum values
    UNKNOWN('?', false, false),
    ACTIVATE('a', true, true),
    CONFIRMED_MESSAGE_RECEPTION('o', true, false),
    CONFIRMED_MESSAGE_VIEW('c', true, false),
    SMS_MISSING_PARTS_REQUEST('b', true, false),
    POSITION_REPORT('p', false, false),
    MESSAGE('w', true, false),
    MESSAGE_PART('s', true, false),
    MESSAGE_WITH_IMAGE('w', false, true);

    //    UNKNOWN('?', false, false, new PacketToServerHandler_Unknown()),
//    ACTIVATE('a', true, true, new PacketToServerHandler_Activate()),
//    CONFIRMED_MESSAGE_RECEPTION('o', true, false, new PacketToServerHandler_ConfirmMessageReception()),
//    CONFIRMED_MESSAGE_VIEW('c', true, false, new PacketToServerHandler_ConfirmMessageView()),
//    SMS_MISSING_PARTS_REQUEST('b', true, false, new PacketToServerHandler_SmsMissingPartsRequest()),
//    POSITION_REPORT('p', false, false, new PacketToServerHandler_PositionReport()),
//    MESSAGE('w', true, false, new PacketToServerHandler_Message()),
//    MESSAGE_PART('s', true, false, new PacketToServerHandler_MessagePart()),
//    MESSAGE_WITH_IMAGE('w', false, true, new PacketToServerHandler_MessageWithImage());

//    UNKNOWN('?', false, false, packetToServerHandler_Unknown),
//    ACTIVATE('a', true, true, packetToServerHandler_Activate),
//    CONFIRMED_MESSAGE_RECEPTION('o', true, false, packetToServerHandler_ConfirmMessageReception),
//    CONFIRMED_MESSAGE_VIEW('c', true, false, packetToServerHandler_ConfirmMessageView),
//    SMS_MISSING_PARTS_REQUEST('b', true, false, packetToServerHandler_SmsMissingPartsRequest),
//    POSITION_REPORT('p', false, false, packetToServerHandler_PositionReport),
//    MESSAGE('w', true, false, packetToServerHandler_Message),
//    MESSAGE_PART('s', true, false, packetToServerHandler_MessagePart),
//    MESSAGE_WITH_IMAGE('w', false, true, packetToServerHandler_MessageWithImage);


    //Data
    private char symbol;
    private boolean canBeSentViaSms;
    private boolean hasToBeSentIndividually;
//    @Getter private PacketToServerHandler handler;

//    @Inject private PacketToServerHandler_Unknown packetToServerHandler_Unknown;
//    @Inject private PacketToServerHandler_Activate packetToServerHandler_Activate;
//    @Inject private PacketToServerHandler_ConfirmMessageReception packetToServerHandler_ConfirmMessageReception;
//    @Inject private PacketToServerHandler_ConfirmMessageView packetToServerHandler_ConfirmMessageView;
//    @Inject private PacketToServerHandler_SmsMissingPartsRequest packetToServerHandler_SmsMissingPartsRequest;
//    @Inject private PacketToServerHandler_PositionReport packetToServerHandler_PositionReport;
//    @Inject private PacketToServerHandler_Message packetToServerHandler_Message;
//    @Inject private PacketToServerHandler_MessagePart packetToServerHandler_MessagePart;
//    @Inject private PacketToServerHandler_MessageWithImage packetToServerHandler_MessageWithImage;


    // Constructor
    //==============================================================================================
    EPacketTypeToServer(
            char symbol,
            boolean canBeSentViaSms,
            boolean hasToBeSentIndividually) {
//    EPacketTypeToServer(
//            char symbol,
//            boolean canBeSentViaSms,
//            boolean hasToBeSentIndividually,
//            PacketToServerHandler handler) {

        this.symbol = symbol;
        this.canBeSentViaSms = canBeSentViaSms;
        this.hasToBeSentIndividually = hasToBeSentIndividually;
//        this.handler = handler;
    }


    // Methods
    //==============================================================================================
//    @NonNull
//    static EPacketTypeToServer ofSymbol(char symbol) {
//        for (EPacketTypeToServer packetType : EPacketTypeToServer.values()) {
//            if (packetType.getSymbol() == symbol)
//                return packetType;
//        }
//        return EPacketTypeToServer.UNKNOWN;
//    }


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
//    public PacketToServerHandler getHandler() {
//        return handler;
//    }
}
