package smartloc.driver.textMessages;

import java.util.Set;

import smartloc.driver.Main;

public class TextMessageUtility {
    public static boolean messageExistsSentFromServer(int textMessageID) {
        Set<TextMessage> messages = Main.getInstance().getPersistentData().getTextMessages();

        for(TextMessage message : messages) {
            if( message.getTextMessageIDAssignedByServer() == textMessageID )
                return true;
        }

        return false;
    }

    public static boolean messageExistsSentToServer(int textMessageID) {
        Set<TextMessage> messages = Main.getInstance().getPersistentData().getTextMessages();

        for(TextMessage message : messages) {
            if( message.getTextMessageIDAssignedByMe() == textMessageID )
                return true;
        }

        return false;
    }
}
