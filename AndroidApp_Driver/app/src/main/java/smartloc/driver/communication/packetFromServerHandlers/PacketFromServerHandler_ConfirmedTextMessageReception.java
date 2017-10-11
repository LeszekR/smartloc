package smartloc.driver.communication.packetFromServerHandlers;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.driver.main.Main;
import smartloc.driver.activities.TextMessagesActivity;
import smartloc.driver.activities.WebViewActivity;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.textMessages.TextMessage;


//==================================================================================================
public class PacketFromServerHandler_ConfirmedTextMessageReception extends PacketFromServerHandler {


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    @Override
    public void received(List<String> vars) {
        List<Integer> textMessageIDs = new ArrayList<>();

        for( int i = 1; i < vars.size(); i++ )
            textMessageIDs.add(Integer.valueOf(vars.get(i)));

        received(Long.valueOf(vars.get(0)), textMessageIDs);
    }


    // PRIVATE
    //==============================================================================================
    private void received(long timestamp, List<Integer> textMessageIDs) {

        PersistentData data = Main.getInstance().getPersistentData();
        Set<TextMessage> messages = data.getTextMessages();
        boolean changedAnything = false;

        for (TextMessage message : messages) {
            if (!message.isFromServer() && textMessageIDs.contains(message.getTextMessageIDAssignedByMe()) ) {
                message.setReceivedTimestampSeconds(timestamp);
                changedAnything = true;
            }
        }

        if( changedAnything ) {
            data.setTextMessages(messages);
            WebViewActivity.rebuildWebViewInCurrentActivity(TextMessagesActivity.class);
        }
    }
}
