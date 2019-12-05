package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers;

import android.support.annotation.NonNull;
import smartloc.truckPhone.features.messages.model.StorageMsgs;
import smartloc.truckPhone.features.messages.model.TextMessage;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.StorageReqs;

import java.util.List;
import java.util.Set;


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

        StorageMsgs storageMsgs = Main.getInstance().getStorageMsgs();
        StorageReqs storageReqs = Main.getInstance().getStorageReqs();

        storageReqs.setPassword(password);
        storageReqs.setEverHadPassword(true);

        int lastMessageIDInt = Integer.valueOf(lastMessageID);
        // also look at all text messages, e.g. if we queued a new text message before this packet arrived
        Set<TextMessage> textMessages = storageMsgs.getTextMessages();
        for (TextMessage textMessage : textMessages) {
            if (!textMessage.isFromServer())
                lastMessageIDInt = Math.max(lastMessageIDInt, textMessage.getTextMessageIDAssignedByMe());
        }

        storageMsgs.setNextTextMessageID(lastMessageIDInt + 1);
    }
}
