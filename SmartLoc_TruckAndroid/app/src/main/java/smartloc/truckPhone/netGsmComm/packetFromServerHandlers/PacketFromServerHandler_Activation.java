package smartloc.truckPhone.netGsmComm.packetFromServerHandlers;

import android.support.annotation.NonNull;

import java.util.List;
import java.util.Set;

import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.storage.Storage;
import smartloc.truckPhone.features.messages.model.TextMessage;


//==================================================================================================
public class PacketFromServerHandler_Activation extends PacketFromServerHandler {


    // PACKET FROM SERVER HANDLER
    //==============================================================================================
    @Override
    public void received(@NonNull List<String> vars) {
        received(vars.get(0), vars.get(1));
    }


    // PRIVATE
    //==============================================================================================
    private void received(String password, @NonNull String lastMessageID) {

        Storage storage = Main.getInstance().getStorage();

        storage.setPassword(password);
        storage.setEverHadPassword(true);

        int lastMessageIDInt = Integer.valueOf(lastMessageID);
        // also look at all text messages, e.g. if we queued a new text message before this packet arrived
        Set<TextMessage> textMessages = storage.getTextMessages();
        for (TextMessage textMessage : textMessages) {
            if (!textMessage.isFromServer())
                lastMessageIDInt = Math.max(lastMessageIDInt, textMessage.getTextMessageIDAssignedByMe());
        }

        storage.setNextTextMessageID(lastMessageIDInt + 1);
    }
}
