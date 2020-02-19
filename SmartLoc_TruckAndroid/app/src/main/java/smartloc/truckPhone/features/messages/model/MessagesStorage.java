package smartloc.truckPhone.features.messages.model;

import com.google.gson.reflect.TypeToken;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.components.model.StorageBase;
import smartloc.truckPhone.components.storageComponents.JsonEntry;
import smartloc.truckPhone.main.controller.main.Main;

//==================================================================================================
@Singleton
public class MessagesStorage extends StorageBase {

    private static final String TEXT_MESSAGES = "messages";
    private static final String TEXT_MESSAGES_PHOTOS = "textMessagesPhotos";

    private JsonEntry<Set<TextMessage>> textMessagesData;
    private JsonEntry<Map<Integer, String>> textMessagesPhotos;

    private enum EMsgsStorage {
        NEXT_TEXT_MESSAGE_ID
    }


    // CONSTRUCTOR
    //==============================================================================================
    @Inject
    public MessagesStorage(Main main) {
        super(main, "STORAGE_MESSAGES");

        textMessagesData = new JsonEntry<Set<TextMessage>>(
                TEXT_MESSAGES,
                getSharedPreferences(),
                new HashSet<TextMessage>(),
                new TypeToken<Set<TextMessage>>() {}.getType());

        textMessagesPhotos = new JsonEntry<Map<Integer, String>>(
                TEXT_MESSAGES_PHOTOS,
                getSharedPreferences(),
                new HashMap<Integer, String>(),
                new TypeToken<Map<Integer, String>>() {}.getType());
    }


    // PUBLIC
    //==============================================================================================
    // addMsgToConversation (id) {
    // }

    // setMsgTimeRead (id) {
    // }

    // setMsgTimeReceived (id) {
    // }

    // getMessages (timeFrom, timeTo) {
    // }

    // delMsg (id) {
    // }

    // **********************************************************************************************
    // TODO replace or remove with new app flow ************************************************
    //----------------------------------------------------------------------------------------------
    public int takeNextTextMessageID() {
        int ID = peekAtNextTextMessageID();

        // increment only if this was a valid ID (not -1)
        if (ID >= 0)
            intApply(EMsgsStorage.NEXT_TEXT_MESSAGE_ID, ID + 1);
//            sharedPrefs.edit().putInt(NEXT_TEXT_MESSAGE_ID, ID + 1).apply();

        return ID;
    }

    //----------------------------------------------------------------------------------------------
    public int peekAtNextTextMessageID() {
        return readInt(EMsgsStorage.NEXT_TEXT_MESSAGE_ID, -1);
//        return sharedPrefs.getInt(NEXT_TEXT_MESSAGE_ID, -1);
    }

    //----------------------------------------------------------------------------------------------
    public void setNextTextMessageID(int ID) {
        intApply(EMsgsStorage.NEXT_TEXT_MESSAGE_ID, ID);
//        sharedPrefs.edit().putInt(NEXT_TEXT_MESSAGE_ID, ID).apply();
    }

    //----------------------------------------------------------------------------------------------
    public Set<TextMessage> getTextMessages() {
        return textMessagesData.get();
    }

    //----------------------------------------------------------------------------------------------
    public void setTextMessages(Set<TextMessage> messages) {
        textMessagesData.set(messages);
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public String getTextMessagePhoto(@NonNull TextMessage message) {
        return textMessagesPhotos.get().get(message.getUniqueTextMessageId());
    }

    //----------------------------------------------------------------------------------------------
    public void setTextMessagePhoto(@NonNull TextMessage message, @NonNull String photo) {
        Map<Integer, String> textMessagesPhotosMap = textMessagesPhotos.get();
        textMessagesPhotosMap.put(message.getUniqueTextMessageId(), photo);
        textMessagesPhotos.set(textMessagesPhotosMap);
    }
    // **********************************************************************************************
}
