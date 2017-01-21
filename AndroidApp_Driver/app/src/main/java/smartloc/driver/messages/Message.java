package smartloc.driver.messages;

public class Message implements Comparable<Message> {
    //Data
    private int ID = -1;
    private String message;
    private long sentTimestampSeconds = -1;
    private long receivedTimestampSeconds = -1;
    private long viewedTimestampSeconds = -1;
    private boolean fromServer;

    //Getters
    public int getIDAssignedByMe() {
        if( isFromServer() )
            return -1;

        return ID;
    }
    public int getIDAssignedByServer() {
        if( !isFromServer() )
            return -1;

        return ID;
    }
    public String getMessage() {
        return message;
    }
    public long getSentTimestampSeconds() {
        return sentTimestampSeconds;
    }
    public long getReceivedTimestampSeconds() {
        return receivedTimestampSeconds;
    }
    public long getViewedTimestampSeconds() {
        return viewedTimestampSeconds;
    }
    public boolean isFromServer() {
        return fromServer;
    }

    //Setters
    public void setID(int ID) {
        this.ID = ID;
    }
    public void setSentTimestampSeconds(long sentTimestampSeconds) {
        this.sentTimestampSeconds = sentTimestampSeconds;
    }
    public void setReceivedTimestampSeconds(long receivedTimestampSeconds) {
        this.receivedTimestampSeconds = receivedTimestampSeconds;
    }
    public void setViewedTimestampSeconds(long viewedTimestampSeconds) {
        this.viewedTimestampSeconds = viewedTimestampSeconds;
    }

    public Message(String message, boolean fromServer) {
        this.message = message;
        this.fromServer = fromServer;
    }

    @Override
    public int compareTo(Message other) {
        return new Long(getTimeForComparison()).compareTo(other.getTimeForComparison());
    }

    private long getTimeForComparison() {
        if( fromServer )
            return sentTimestampSeconds;
        else if( receivedTimestampSeconds >= 0 )
            return receivedTimestampSeconds;
        else
            return sentTimestampSeconds;
    }
}
