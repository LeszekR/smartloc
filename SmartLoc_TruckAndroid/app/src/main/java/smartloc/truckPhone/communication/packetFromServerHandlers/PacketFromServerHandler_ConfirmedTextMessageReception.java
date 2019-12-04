package smartloc.truckPhone.communication.packetFromServerHandlers;

import android.support.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.messages.ActvMessage;
import smartloc.truckPhone.activityComponents.WebViewActivity;
import smartloc.truckPhone.storage.Storage;
import smartloc.truckPhone.messages.TextMessage;


//==================================================================================================
public class PacketFromServerHandler_ConfirmedTextMessageReception extends PacketFromServerHandler {


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    @Override
    public void received(@NonNull List<String> vars) {
        List<Integer> textMessageIDs = new ArrayList<>();

        for( int i = 1; i < vars.size(); i++ )
            textMessageIDs.add(Integer.valueOf(vars.get(i)));

        received(Long.valueOf(vars.get(0)), textMessageIDs);
    }


    // PRIVATE
    //==============================================================================================
    private void received(long timestamp, @NonNull List<Integer> textMessageIDs) {

        Storage data = Main.getInstance().getStorage();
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
            WebViewActivity.rebuildWebViewInCurrentActivity(ActvMessage.class);
        }
    }
}
