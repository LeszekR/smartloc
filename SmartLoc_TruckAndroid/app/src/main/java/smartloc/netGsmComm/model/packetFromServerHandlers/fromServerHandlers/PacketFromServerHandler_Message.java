package smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers;

import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import lombok.Setter;
import smartloc.features.messages.model.MessagesStorage;
import smartloc.features.messages.model.TextMessage;
import smartloc.features.messages.view.ActvMessages;
import smartloc.features.orders.view.ActvWebView;
import smartloc.globals.utils.UtilsTime;
import smartloc.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;


/**
 * Records new text message in SharedPreferences. Triggers presenting it on screen.
 */
@Singleton
public class PacketFromServerHandler_Message extends PacketFromServerHandler {

    private final UtilsTime utilsTime;
    private final MessagesStorage messagesStorage;
    @Setter private SchedulerPositioned schedulerPositioned;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public PacketFromServerHandler_Message(
            @NonNull UtilsTime utilsTime,
            @NonNull MessagesStorage messagesStorage) {

        this.utilsTime = utilsTime;
        this.messagesStorage = messagesStorage;
    }


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    @Override
    public void received(@NonNull List<String> vars) {
        received(
                Integer.parseInt(vars.get(0)),
                Long.parseLong(vars.get(1)),
                vars.get(2),
                vars.get(3));
    }


    // PRIVATE
    //==============================================================================================
    /** Records new text message in SharedPreferences. Triggers presenting it on screen.
     */
    private void received(int textMessageID, long timestamp, String sender, String text) {

        // send confirmation (even if we already have this text message, in case the server still thinks we didn't getCompositeTo it for some reason)
        schedulerPositioned.scheduleConfirmedMessageReception(textMessageID);

        if (messagesStorage.isMessageAlreadySaved(textMessageID))
            return; // just don't do anything if we already have it

        Set<TextMessage> messages = messagesStorage.getMessagesSet();

        TextMessage newMessage = new TextMessage(text, true);
        newMessage.setSender(sender);
        newMessage.setTextMessageID(textMessageID);
        newMessage.setSentTimestampSeconds(timestamp);
        newMessage.setReceivedTimestampSeconds(utilsTime.nowMillis() / 1000);

        messages.add(newMessage);
        messagesStorage.setMessageSet(messages);

        ActvWebView.rebuildWebViewInCurrentActivity(ActvMessages.class);
    }
}
