package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers;

import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.features.messages.controller.TextMessageUtility;
import smartloc.truckPhone.features.messages.model.MessagesStorage;
import smartloc.truckPhone.features.messages.model.TextMessage;
import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.features.orders.view.ActvWebView;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerMailbox;


/**
 * Records new text message in SharedPreferences. Triggers presenting it on screen.
 */
//==================================================================================================
@Singleton
public class PacketFromServerHandler_Message extends PacketFromServerHandler {

    private MessagesStorage messagesStorage;
    private TextMessageUtility textMessageUtility;
    private SchedulerMailbox schedulerMailbox;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketFromServerHandler_Message(
            @NonNull MessagesStorage messagesStorage,
            @NonNull TextMessageUtility textMessageUtility,
            @NonNull SchedulerMailbox schedulerMailbox) {

        this.messagesStorage = messagesStorage;
        this.textMessageUtility = textMessageUtility;
        this.schedulerMailbox = schedulerMailbox;
    }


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
        schedulerMailbox.scheduleConfirmedTextMessageReception(textMessageID);

        if (textMessageUtility.textMessageExistsSentFromServer(textMessageID))
            return; // just don't do anything if we already have it

        Set<TextMessage> messages = messagesStorage.getTextMessages();

        TextMessage newMessage = new TextMessage(text, true);
        newMessage.setSender(sender);
        newMessage.setTextMessageID(textMessageID);
        newMessage.setSentTimestampSeconds(timestamp);
        newMessage.setReceivedTimestampSeconds(System.currentTimeMillis() / 1000);

        messages.add(newMessage);
        messagesStorage.setTextMessages(messages);

        ActvWebView.rebuildWebViewInCurrentActivity(ActvMessages.class);
    }
}
