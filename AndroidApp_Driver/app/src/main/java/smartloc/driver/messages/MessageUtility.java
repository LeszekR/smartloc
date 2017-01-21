package smartloc.driver.messages;

import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.activities.MessagesActivity;

public class MessageUtility {
    public static boolean messageExistsSentFromServer(int ID) {
        Set<Message> messages = Main.getInstance().getPersistentData().getMessages();

        for(Message message : messages) {
            if( message.getIDAssignedByServer() == ID )
                return true;
        }

        return false;
    }

    public static boolean messageExistsSentToServer(int ID) {
        Set<Message> messages = Main.getInstance().getPersistentData().getMessages();

        for(Message message : messages) {
            if( message.getIDAssignedByMe() == ID )
                return true;
        }

        return false;
    }

    public static void rebuildMessagesActivityMessagesView() {
        MessagesActivity activity = MessagesActivity.getActiveActivity();

        if( activity != null )
            activity.rebuildMessagesView();
    }
}
