package smartloc.truckPhone.communication.packetFromServerHandlers;

import android.support.annotation.NonNull;

import java.util.List;
import java.util.Set;

import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.activities.TextMessagesActivity;
import smartloc.truckPhone.activities.WebViewActivity;
import smartloc.truckPhone.persistentData.PersistentData;
import smartloc.truckPhone.textMessages.TextMessage;
import smartloc.truckPhone.textMessages.TextMessageUtility;


/**
 * Records new text message in SharedPreferences. Triggers presenting it on screen.
 */
//==================================================================================================
public class PacketFromServerHandler_TextMessage extends PacketFromServerHandler {


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    @Override
    public void received(@NonNull List<String> vars) {
        received(Integer.valueOf(vars.get(0)), Long.valueOf(vars.get(1)), vars.get(2), vars.get(3));
    }


    // PRIVATE
    //==============================================================================================
    /** Records new text message in SharedPreferences. Triggers presenting it on screen.
     */
    private void received(int textMessageID, long timestamp, String sender, String text) {

        // send confirmation (even if we already have this text message, in case the server still thinks we didn't get it for some reason)
        Main.getInstance().getScheduler().schedConfirmedTextMessageReception(textMessageID);

        if (TextMessageUtility.textMessageExistsSentFromServer(textMessageID))
            return; // just don't do anything if we already have it

        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();

        TextMessage newMessage = new TextMessage(text, true);
        newMessage.setSender(sender);
        newMessage.setTextMessageID(textMessageID);
        newMessage.setSentTimestampSeconds(timestamp);
        newMessage.setReceivedTimestampSeconds(System.currentTimeMillis() / 1000);

        messages.add(newMessage);
        data.setTextMessages(messages);

        WebViewActivity.rebuildWebViewInCurrentActivity(TextMessagesActivity.class);
    }
}
