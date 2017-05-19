package smartloc.driver.communication;

enum PacketTypeFromServer {
    UNKNOWN('?'),
    ACTIVATION('a'),
    TEXT_MESSAGE('w'),
    //TEXT_AND_IMAGE_MESSAGE('z'),
    SPECIFIC_REQUEST('k'),
    CONFIRMED_TEXT_MESSAGE_RECEPTION('o'),
    CONFIRMED_TEXT_MESSAGE_VIEW('c'),
    TEXT_MESSAGE_PART('s'),
    MISSING_SMS_PARTS_REQUEST('b'),
    ORDER('z');

    //Data
    private char symbol;

    PacketTypeFromServer(char symbol) {
        this.symbol = symbol;
    }

    static PacketTypeFromServer ofSymbol(char symbol) {
        for (PacketTypeFromServer packetType : PacketTypeFromServer.values()) {
            if (packetType.getSymbol() == symbol)
                return packetType;
        }

        return PacketTypeFromServer.UNKNOWN;
    }

    //Getters
    char getSymbol() {
        return symbol;
    }
}
