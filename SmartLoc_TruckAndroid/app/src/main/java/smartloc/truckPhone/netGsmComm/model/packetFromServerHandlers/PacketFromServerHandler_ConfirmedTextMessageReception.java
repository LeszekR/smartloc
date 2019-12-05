package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers;

import android.support.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import smartloc.truckPhone.features.messages.model.StorageMsgs;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.features.orders.view.ActvWebView;
import smartloc.truckPhone.features.messages.model.TextMessage;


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

        StorageMsgs storageMsgs = Main.getInstance().getStorageMsgs();
        Set<TextMessage> messages = storageMsgs.getTextMessages();
        boolean changedAnything = false;

        for (TextMessage message : messages) {
            if (!message.isFromServer() && textMessageIDs.contains(message.getTextMessageIDAssignedByMe()) ) {
                message.setReceivedTimestampSeconds(timestamp);
                changedAnything = true;
            }
        }

        if( changedAnything ) {
            storageMsgs.setTextMessages(messages);
            ActvWebView.rebuildWebViewInCurrentActivity(ActvMessages.class);
        }
    }
}
