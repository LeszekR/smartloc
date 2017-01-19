package smartloc.driver.protocols;

public enum MessageTypeToServer {
    UNKNOWN('?'),
    REPORT_POSITION('p'),
    TEXT_MESSAGE('w'),
    TEXT_MESSAGE_PART('s'),
    POSITION_WHEN_RECEIVED_TEXT_MESSAGE('q'),
    POSITION_WHEN_VIEWED_TEXT_MESSAGE('y'),
    TEXT_AND_IMAGE_MESSAGE('z');

    //Data
    private char ID;

    //Getters
    public char getID() {
        return ID;
    }

    MessageTypeToServer(char ID) {
        this.ID = ID;
    }
}
