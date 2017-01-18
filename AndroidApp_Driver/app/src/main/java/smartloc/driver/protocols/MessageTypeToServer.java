package smartloc.driver.protocols;

public enum MessageTypeToServer {
    UNKNOWN('?'),
    REPORT_POSITION('p');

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
