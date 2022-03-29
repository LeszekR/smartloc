package smartloc.truckphone.netGsmComm.model.packetFromServerHandlers;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.features.messages.model.MessagesStorage;
import smartloc.truckphone.features.messages.model.TextMessage;
import smartloc.truckphone.features.messages.view.ActvMessages;
import smartloc.truckphone.globals.components.activityComponents.WebViewActivity;


@Singleton
public class PacketFromServerHandler_ConfirmedMessageReception extends PacketFromServerHandler {

    private final MessagesStorage messagesStorage;

    @Inject
    public PacketFromServerHandler_ConfirmedMessageReception(
            @NonNull MessagesStorage messagesStorage) {

        this.messagesStorage = messagesStorage;
    }

    @Override
    public void received(@NonNull List<String> vars) {
        List<Integer> textMessageIDs = new ArrayList<>();

        for( int i = 1; i < vars.size(); i++ )
            textMessageIDs.add(Integer.valueOf(vars.get(i)));

        received(Long.parseLong(vars.get(0)), textMessageIDs);
    }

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
            WebViewActivity.rebuildWebViewInCurrentActivity(ActvMessages.class);
        }
    }
}
