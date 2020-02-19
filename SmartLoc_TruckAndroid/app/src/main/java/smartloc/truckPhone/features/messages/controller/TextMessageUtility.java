package smartloc.truckPhone.features.messages.controller;

import android.graphics.Bitmap;
import android.util.Base64;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.util.Set;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.R;
import smartloc.truckPhone.components.activityComponents.BaseActivity;
import smartloc.truckPhone.features.messages.model.TextMessage;
import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.features.orders.view.ActvWebView;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;

//==================================================================================================
public class TextMessageUtility {

    //Constants
    private static final String LOG_TAG = "TextMessageUtility";

    //----------------------------------------------------------------------------------------------
    public static boolean textMessageExistsSentFromServer(int textMessageID) {
        Set<TextMessage> messages = Main.getInstance().getStorageMsgs().getTextMessages();

        for (TextMessage message : messages) {
            if (message.getTextMessageIDAssignedByServer() == textMessageID)
                return true;
        }

        return false;
    }

    //----------------------------------------------------------------------------------------------
    public static boolean textMessageExistsSentToServer(int textMessageID) {
        Set<TextMessage> messages = Main.getInstance().getStorageMsgs().getTextMessages();

        for (TextMessage message : messages) {
            if (message.getTextMessageIDAssignedByMe() == textMessageID)
                return true;
        }

        return false;
    }

    //----------------------------------------------------------------------------------------------
    public static void sendAndRegister(String message) {
        sendAndRegister(message, null);
    }

    //----------------------------------------------------------------------------------------------
    public static void sendAndRegister(String message, @Nullable Bitmap photo) {
        Main M = Main.getInstance();

        int textMessageID = M.getStorageMsgs().takeNextTextMessageID();
        BaseActivity currentActivity = BaseActivity.getCurrentActivity();

        if (textMessageID < 0) {
            if (currentActivity != null)
                Toast.makeText(currentActivity, Util.translate(R.string.cant_send_text_message_because_not_auth), Toast.LENGTH_SHORT).show();

            MyLog.i(LOG_TAG, "Can't send text message because next textMessageID is unknown.");
            return;
        }

        if (M.getStorageReqs().getPassword() == null) {
            if (currentActivity != null) {
                Toast.makeText(currentActivity, Util.translate(R.string.cant_send_text_message_because_not_auth), Toast.LENGTH_SHORT).show();
            }

            MyLog.i(LOG_TAG, "Not sending text message because we don't have a password, so our next text message ID could be outdated anyway.");
            return;
        }

        M.getScheduler().scheduleTextMessage(message, photo, textMessageID);
        saveMessageInStorage(message, photo, M, textMessageID);
        ActvWebView.rebuildWebViewInCurrentActivity(ActvMessages.class);
    }

    //----------------------------------------------------------------------------------------------
    private static void saveMessageInStorage(String message, @Nullable Bitmap photo, Main m, int textMessageID) {
        TextMessage newMessage = createTextMessageEntry(message, photo, textMessageID);
        Set<TextMessage> messages = m.getStorageMsgs().getTextMessages();
        messages.add(newMessage);
        m.getStorageMsgs().setTextMessages(messages);
    }

    //----------------------------------------------------------------------------------------------
    private static TextMessage createTextMessageEntry(String message, @Nullable Bitmap photo, int textMessageID) {
        TextMessage newMessage = new TextMessage(message, false);
        newMessage.setSender(Util.getPhoneNumber());
        newMessage.setTextMessageID(textMessageID);
        newMessage.setSentTimestampSeconds(System.currentTimeMillis() / 1000);
        if (photo != null) newMessage.setPhoto(photoToBase64(photo));
        return newMessage;
    }

    //----------------------------------------------------------------------------------------------
    private static String photoToBase64(@NonNull Bitmap photo) {
        String photoString;
        String base64Photo;
        ByteArrayOutputStream byteOS = new ByteArrayOutputStream();
        boolean success = photo.compress(Bitmap.CompressFormat.JPEG, 100, byteOS);
        byte[] data = byteOS.toByteArray();
        base64Photo = Base64.encodeToString(data, Base64.DEFAULT);
        photoString = "data:image/jpeg;base64," + base64Photo;
        return photoString;
    }
}
