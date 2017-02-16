package smartloc.driver.textMessages;

import java.util.Set;

import smartloc.driver.Main;

public class TextMessageUtility {
    public static boolean messageExistsSentFromServer(int packetID) {
        Set<TextMessage> messages = Main.getInstance().getPersistentData().getTextMessages();

        for(TextMessage message : messages) {
            if( message.getPacketIDAssignedByServer() == packetID )
                return true;
        }

        return false;
    }

    public static boolean messageExistsSentToServer(int packetID) {
        Set<TextMessage> messages = Main.getInstance().getPersistentData().getTextMessages();

        for(TextMessage message : messages) {
            if( message.getPacketIDAssignedByMe() == packetID )
                return true;
        }

        return false;
    }
}
