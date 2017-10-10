package smartloc.driver.communication.packetFromServerHandlers;

import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.activities.TextMessagesActivity;
import smartloc.driver.activities.WebViewActivity;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.textMessages.TextMessage;
import smartloc.driver.textMessages.TextMessageUtility;

public class PacketFromServerHandler_TextMessage extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        received(Integer.valueOf(vars.get(0)), Long.valueOf(vars.get(1)), vars.get(2), vars.get(3));
    }

    private void received(int textMessageID, long timestamp, String sender, String text) {
        // send confirmation (even if we already have this text message, in case the server still thinks we didn't get it for some reason)
        Main.getInstance().getSender().schedConfirmedTextMessageReception(textMessageID);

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
