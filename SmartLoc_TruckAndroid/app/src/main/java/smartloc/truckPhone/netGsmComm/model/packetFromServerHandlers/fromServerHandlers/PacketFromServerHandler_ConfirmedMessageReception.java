package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.fromServerHandlers;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.messages.model.MessagesStorage;
import smartloc.truckPhone.features.messages.model.TextMessage;
import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.features.orders.view.ActvWebView;


//==================================================================================================
@Singleton
public class PacketFromServerHandler_ConfirmedMessageReception extends PacketFromServerHandler {

    private MessagesStorage messagesStorage;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketFromServerHandler_ConfirmedMessageReception(
            @NonNull MessagesStorage messagesStorage) {

        this.messagesStorage = messagesStorage;
    }


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    @Override
    public void received(@NonNull List<String> vars) {
        List<Integer> textMessageIDs = new ArrayList<>();

        for( int i = 1; i < vars.size(); i++ )
            textMessageIDs.add(Integer.valueOf(vars.get(i)));

        received(Long.parseLong(vars.get(0)), textMessageIDs);
    }


    // PRIVATE
    //==============================================================================================
    private void received(long timestamp, @NonNull List<Integer> textMessageIDs) {

        Set<TextMessage> messages = messagesStorage.getMessagesSet();
        boolean changedAnything = false;

        for (TextMessage message : messages) {
            if (!message.isFromServer() && textMessageIDs.contains(message.getTextMessageIDAssignedByMe()) ) {
                message.setReceivedTimestampSeconds(timestamp);
                changedAnything = true;
            }
        }

        if( changedAnything ) {
            messagesStorage.setMessageSet(messages);
            ActvWebView.rebuildWebViewInCurrentActivity(ActvMessages.class);
        }
    }
}
