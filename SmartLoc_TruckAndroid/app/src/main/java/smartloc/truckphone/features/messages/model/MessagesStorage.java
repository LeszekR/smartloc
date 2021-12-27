package smartloc.truckphone.features.messages.model;

import com.google.gson.reflect.TypeToken;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.globals.components.model.StorageBase;
import smartloc.truckphone.globals.components.model.JsonEntry;
import smartloc.truckphone.main.controller.main.Main;

@Singleton
public class MessagesStorage extends StorageBase {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private static final String TEXT_MESSAGES = "messages";
    private static final String TEXT_MESSAGES_PHOTOS = "messagePhotoMap";

    private final JsonEntry<Set<TextMessage>> messagesSet;
    private final JsonEntry<Map<Integer, String>> messagePhotoMap;

    private enum EMsgsStorage {
        NEXT_TEXT_MESSAGE_ID
    }


    /** CONSTRUCTOR */
    //==============================================================================================
    @Inject
    public MessagesStorage(Main main) {
        super(main, "STORAGE_MESSAGES");

        messagesSet = new JsonEntry<Set<TextMessage>>(
                TEXT_MESSAGES,
                getSharedPreferences(),
                new HashSet<TextMessage>(),
                new TypeToken<Set<TextMessage>>() {}.getType());

        messagePhotoMap = new JsonEntry<Map<Integer, String>>(
                TEXT_MESSAGES_PHOTOS,
                getSharedPreferences(),
                new HashMap<Integer, String>(),
                new TypeToken<Map<Integer, String>>() {}.getType());
    }


    /** PUBLIC */
    //==============================================================================================
    public void addMsgToConversation (TextMessage message) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
     }

    public void setMsgTimeRead (int id) {
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
     }

     public void setMsgTimeReceived (int id) {
         throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
     }

    public Set<TextMessage> getMessagesSet() {
        return messagesSet.get();
    }

    public void setMessageSet(Set<TextMessage> messages) {
        messagesSet.set(messages);
    }

     public void delMsg (int id) {
         throw MException.get(EProdException.UNIMPLEMENTED_METHOD, TAG);
     }

    public boolean isMessageAlreadySaved(int textMessageID) {
        for (TextMessage message : messagesSet.get())
            if (message.getTextMessageIDAssignedByServer() == textMessageID)
                return true;
        return false;
    }

    // **********************************************************************************************
    // TODO 9: replace or remove with new app flow ************************************************
    public int takeNextTextMessageID() {
        int ID = peekNextMessageID();

        // increment only if this was a valid ID (not -1)
        if (ID >= 0)
            commitInt(EMsgsStorage.NEXT_TEXT_MESSAGE_ID, ID + 1);

        return ID;
    }

    public int peekNextMessageID() {
        return readInt(EMsgsStorage.NEXT_TEXT_MESSAGE_ID, -1);
    }

    public void setNextMessageID(int ID) {
        commitInt(EMsgsStorage.NEXT_TEXT_MESSAGE_ID, ID);
    }

    @Nullable
    public String getPhotoForMessage(@NonNull TextMessage message) {
        return messagePhotoMap.get().get(message.getUniqueTextMessageId());
    }

    public void setPhotoForMessage(@NonNull TextMessage message, @NonNull String photo) {
        Map<Integer, String> textMessagesPhotosMap = messagePhotoMap.get();
        textMessagesPhotosMap.put(message.getUniqueTextMessageId(), photo);
        messagePhotoMap.set(textMessagesPhotosMap);
    }
    // **********************************************************************************************
}
