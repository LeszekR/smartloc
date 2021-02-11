package smartloc.netGsmComm.model.packetFromServerHandlers.fromServerHandlers;

import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.features.messages.model.MessagesStorage;
import smartloc.features.messages.model.TextMessage;
import smartloc.main.model.ReqsStorage;


@Singleton
public class PacketFromServerHandler_Activation extends PacketFromServerHandler {

    private final MessagesStorage messagesStorage;
    private final ReqsStorage reqsStorage;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public PacketFromServerHandler_Activation (
            @NonNull MessagesStorage messagesStorage,
            @NonNull ReqsStorage reqsStorage) {

        this.messagesStorage = messagesStorage;
        this.reqsStorage = reqsStorage;
    }


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    @Override
    public void received(@NonNull List<String> vars) {
        received(vars.get(0), vars.get(1));
    }


    // PRIVATE
    //==============================================================================================
    private void received(String password, @NonNull String lastMessageID) {

        reqsStorage.setPassword(password);
        reqsStorage.setEverHadPassword(true);

        int lastMessageIDInt = Integer.parseInt(lastMessageID);
        // also look at all text messages, e.g. if we queued a new text message before this packet arrived
        Set<TextMessage> textMessages = messagesStorage.getMessagesSet();
        for (TextMessage textMessage : textMessages) {
            if (!textMessage.isFromServer())
                lastMessageIDInt = Math.max(lastMessageIDInt, textMessage.getTextMessageIDAssignedByMe());
        }

        messagesStorage.setNextMessageID(lastMessageIDInt + 1);
    }
}
