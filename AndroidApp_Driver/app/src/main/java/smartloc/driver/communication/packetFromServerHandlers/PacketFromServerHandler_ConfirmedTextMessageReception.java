package smartloc.driver.communication.packetFromServerHandlers;

import android.util.Log;

import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.activities.TextMessagesActivity;
import smartloc.driver.activities.WebViewActivity;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.textMessages.TextMessage;

public class PacketFromServerHandler_ConfirmedTextMessageReception extends PacketFromServerHandler {
    @Override
    public void received(List<String> vars) {
        received(Long.valueOf(vars.get(0)), Integer.valueOf(vars.get(1))); // TODO: sequence
    }

    private void received(long timestamp, int textMessageID) {
        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();

        for (TextMessage message : messages) {
            if (message.getTextMessageIDAssignedByMe() == textMessageID) {
                message.setReceivedTimestampSeconds(timestamp);

                data.setTextMessages(messages);
                WebViewActivity.rebuildWebViewInCurrentActivity(TextMessagesActivity.class);

                return;
            }
        }

        Log.e(LOG_TAG, "Could not find text message of ID " + textMessageID);
    }
}
