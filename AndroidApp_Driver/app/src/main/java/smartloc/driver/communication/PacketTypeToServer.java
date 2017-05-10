package smartloc.driver.communication;

public enum PacketTypeToServer {
    UNKNOWN('?', false),
    TEXT_MESSAGE('w', true),
    TEXT_AND_IMAGE_MESSAGE('z', false),
    REPORT_POSITION('p', false),
    POSITION_WHEN_RECEIVED_TEXT_MESSAGE('o', true),
    POSITION_WHEN_VIEWED_TEXT_MESSAGE('c', true),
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
