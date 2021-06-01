package smartloc.truckphone.features.messages.model;

import java.util.Date;

import androidx.annotation.NonNull;
import smartloc.truckphone.utils.debugTools.MyLog;


// TODO 9: clean this class - leave only data, move methods to other singleton class
public class TextMessage implements Comparable<TextMessage> {

    //Data
    private int textMessageID = -1; // not unique! because could be either assigned by us or by the server
    private final String message;
    private String sender;
    private long sentTimestampSeconds = -1;
    private long receivedTimestampSeconds = -1;
    private long viewedTimestampSeconds = -1;
    private final boolean fromServer;
    private boolean viewConfirmationSentToServer;

    //Constants
    private static final String LOG_TAG = "TextMessage";

    public TextMessage(String message, boolean fromServer) {
        this.message = message;
        this.fromServer = fromServer;
    }

    //Getters
    public int getTextMessageIDAssignedByMe() {
        if (isFromServer())
            return -1;

        return textMessageID;
    }

    public int getTextMessageIDAssignedByServer() {
        if (!isFromServer())
            return -1;

        return textMessageID;
    }

    public int getUniqueTextMessageId() {
        return 10 * textMessageID + (fromServer ? 1 : 0);
    }

    public String getMessage() {
        return message;
    }

    public String getSender() {
        return sender;
    }

//    @Nullable
//    public String getPhoto() {
//        return Main.getInstance().getMessagesStorage().getTextMessagePhoto(this);
//    }
//
//    public void setPhoto(@NonNull String photo) {
//        Main.getInstance().getMessagesStorage().setTextMessagePhoto(this, photo);
//    }

    public long getSentTimestampSeconds() {
        return sentTimestampSeconds;
    }

    @NonNull
    public Date getSentDate() {
        return new Date(sentTimestampSeconds * 1000L);
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public void setSentTimestampSeconds(long sentTimestampSeconds) {
        this.sentTimestampSeconds = sentTimestampSeconds;
    }

    public long getReceivedTimestampSeconds() {
        return receivedTimestampSeconds;
    }

    @NonNull
    public Date getReceivedDate() {
        return new Date(receivedTimestampSeconds * 1000L);
    }

    public void setReceivedTimestampSeconds(long receivedTimestampSeconds) {
        this.receivedTimestampSeconds = receivedTimestampSeconds;
    }

    public long getViewedTimestampSeconds() {
        return viewedTimestampSeconds;
    }

    @NonNull
    public Date getViewedDate() {
        return new Date(viewedTimestampSeconds * 1000L);
    }

    public void setViewedTimestampSeconds(long viewedTimestampSeconds) {
        this.viewedTimestampSeconds = viewedTimestampSeconds;
    }

    public boolean isFromServer() {
        return fromServer;
    }

    public boolean getViewConfirmationSentToServer() {
        return viewConfirmationSentToServer;
    }

    //Setters
    public void setTextMessageID(int textMessageID) {
        this.textMessageID = textMessageID;
    }

    public void setViewConfirmationSentToServer(boolean viewConfirmationSentToServer) {
        if( viewConfirmationSentToServer && !fromServer )
            MyLog.e(LOG_TAG, "View confirmation sent to server but it's not a text message from server.");

        this.viewConfirmationSentToServer = viewConfirmationSentToServer;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof TextMessage))
            return false;

        TextMessage otherMessage = (TextMessage) other;

        return textMessageID == otherMessage.textMessageID
                && fromServer == otherMessage.fromServer;
    }

    @Override
    public int hashCode() {
        return textMessageID;
    }

    @Override
    public int compareTo(@NonNull TextMessage other) {
        return Long.valueOf(getTimeForComparison()).compareTo(other.getTimeForComparison());
    }

    private long getTimeForComparison() {
        /*
        if (fromServer)
            return sentTimestampSeconds;
        else if (receivedTimestampSeconds >= 0)
            return receivedTimestampSeconds;
        else
            return sentTimestampSeconds;*/
        // I think this is more intuitive
        return sentTimestampSeconds;
    }
}
