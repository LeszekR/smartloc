package smartloc.truckPhone.features.messages.controller;

import android.graphics.Bitmap;
import android.support.annotation.Nullable;
import android.util.Base64;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.util.Set;

import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.main.model.storage.Storage;
import smartloc.truckPhone.features.messages.model.TextMessage;
import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.utils.debugTools.MyLog;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.components.activities.BaseActivity;
import smartloc.truckPhone.features.orders.view.ActvWebView;

//==================================================================================================
public class TextMessageUtility {

    //Constants
    private static final String LOG_TAG = "TextMessageUtility";

    //----------------------------------------------------------------------------------------------
    public static boolean textMessageExistsSentFromServer(int textMessageID) {
        Set<TextMessage> messages = Main.getInstance().getStorage().getTextMessages();

        for (TextMessage message : messages) {
            if (message.getTextMessageIDAssignedByServer() == textMessageID)
                return true;
        }

        return false;
    }

    //----------------------------------------------------------------------------------------------
    public static boolean textMessageExistsSentToServer(int textMessageID) {
        Set<TextMessage> messages = Main.getInstance().getStorage().getTextMessages();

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
        Main main = Main.getInstance();
        Storage storage = main.getStorage();

        int textMessageID = storage.takeNextTextMessageID();
        BaseActivity currentActivity = BaseActivity.getCurrentActivity();

        if (textMessageID < 0) {
            if( currentActivity != null )
                Toast.makeText(currentActivity, Util.translate(R.string.cant_send_text_message_because_not_auth), Toast.LENGTH_SHORT).show();

            MyLog.i(LOG_TAG, "Can't send text message because next textMessageID is unknown.");
            return;
        }

        if( storage.getPassword() == null ) {
            if( currentActivity != null ) {
                Toast.makeText(currentActivity, Util.translate(R.string.cant_send_text_message_because_not_auth), Toast.LENGTH_SHORT).show();
            }

            MyLog.i(LOG_TAG, "Not sending text message because we don't have a password, so our next text message ID could be outdated anyway.");
            return;
        }

        main.getScheduler().scheduleTextMessage(message, photo, textMessageID);

        String photoString = null;
        if (photo != null){
            String base64Photo;
            ByteArrayOutputStream byteOS = new ByteArrayOutputStream();
            boolean success = photo.compress(Bitmap.CompressFormat.JPEG, 100, byteOS);
            byte[] data = byteOS.toByteArray();
            base64Photo = Base64.encodeToString(data, Base64.DEFAULT);
            photoString = "data:image/jpeg;base64,"+base64Photo;
        }

        TextMessage newMessage = new TextMessage(message, false);
        newMessage.setSender(Util.getPhoneNumber());
        newMessage.setTextMessageID(textMessageID);
        newMessage.setSentTimestampSeconds(System.currentTimeMillis() / 1000);
        newMessage.setPhoto(photoString);

        Set<TextMessage> messages = storage.getTextMessages();
        messages.add(newMessage);
        storage.setTextMessages(messages);

        ActvWebView.rebuildWebViewInCurrentActivity(ActvMessages.class);
    }
}
