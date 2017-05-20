package smartloc.driver.communication;

public enum PacketTypeToServer {
    UNKNOWN('?', false),
    TEXT_MESSAGE('w', true),
    TEXT_AND_IMAGE_MESSAGE('z', false),
    REPORT_POSITION('p', false),
    CONFIRMED_TEXT_MESSAGE_RECEPTION('o', true),
    CONFIRMED_TEXT_MESSAGE_VIEW('c', true),
    TEXT_MESSAGE_PART('s', true),
    MISSING_SMS_PARTS_REQUEST('b', true),
    ACTIVATE('a', true);

    //Data
    private char symbol;
    private boolean canBeSentViaSms;

    PacketTypeToServer(char symbol, boolean canBeSentViaSms) {
        this.symbol = symbol;
        this.canBeSentViaSms = canBeSentViaSms;
    }

    static PacketTypeToServer ofSymbol(char symbol) {
        for (PacketTypeToServer packetType : PacketTypeToServer.values()) {
            if (packetType.getSymbol() == symbol)
                return packetType;
        }

        return PacketTypeToServer.UNKNOWN;
    }

    //Getters
    public char getSymbol() {
        return symbol;
    }

    boolean getCanBeSentViaSms() {
        return canBeSentViaSms;
    }
}
