package smartloc.driver.protocols;

public enum MessageTypeToServer {
    UNKNOWN('?'),
    TEXT_MESSAGE('w'),
    TEXT_AND_IMAGE_MESSAGE('z'),
    REPORT_POSITION('p'),
    POSITION_WHEN_RECEIVED_TEXT_MESSAGE('o'),
    POSITION_WHEN_VIEWED_TEXT_MESSAGE('c'),
    TEXT_MESSAGE_PART('s'),
    MISSING_SMS_PARTS_REQUEST('b');

    //Data
    private char symbol;

    //Getters
    public char getSymbol() {
        return symbol;
    }

    MessageTypeToServer(char symbol) {
        this.symbol = symbol;
    }
}
