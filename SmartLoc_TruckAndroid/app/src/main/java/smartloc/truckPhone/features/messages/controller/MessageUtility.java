package smartloc.truckPhone.features.messages.controller;

import android.graphics.Bitmap;
import android.util.Base64;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.R;
import smartloc.truckPhone.components.activityComponents.BaseActivity;
import smartloc.truckPhone.features.messages.model.MessagesStorage;
import smartloc.truckPhone.features.messages.model.TextMessage;
import smartloc.truckPhone.features.messages.view.ActvMessages;
import smartloc.truckPhone.features.orders.view.ActvWebView;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;

//==================================================================================================
@Singleton
public class MessageUtility {

    private final String TAG = "MessageUtility";

    // TODO finish migration to Dagger
    private MessagesStorage messagesStorage;
    private ReqsStorage reqsStorage;
    private SchedulerPositioned schedulerPositioned;
    private Util util;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public MessageUtility(
            @NonNull MessagesStorage messagesStorage,
            @NonNull ReqsStorage reqsStorage,
            @NonNull SchedulerPositioned schedulerPositioned,
            @NonNull Util util) {

        this.messagesStorage = messagesStorage;
        this.reqsStorage = reqsStorage;
        this.schedulerPositioned = schedulerPositioned;
        this.util = util;
    }


    //----------------------------------------------------------------------------------------------
    public boolean textMessageExistsSentToServer(int textMessageID) {
        Set<TextMessage> messages = messagesStorage.getMessagesSet();

        for (TextMessage message : messages) {
            if (message.getTextMessageIDAssignedByMe() == textMessageID)
                return true;
        }

        return false;
    }

    //----------------------------------------------------------------------------------------------
    public void sendAndRegister(String message) {
        sendAndRegister(message, null);
    }

    //----------------------------------------------------------------------------------------------
    public void sendAndRegister(String message, @Nullable Bitmap photo) {

        int textMessageID = messagesStorage.takeNextTextMessageID();
        BaseActivity currentActivity = BaseActivity.getCurrentActivity();

        if (textMessageID < 0) {
            if (currentActivity != null)
                Toast.makeText(currentActivity, util.translate(R.string.cant_send_text_message_because_not_auth), Toast.LENGTH_SHORT).show();

            MyLog.i(TAG, "Can't send text message because next textMessageID is unknown.");
            return;
        }

        if (reqsStorage.getPassword() == null) {
            if (currentActivity != null) {
                Toast.makeText(currentActivity, util.translate(R.string.cant_send_text_message_because_not_auth), Toast.LENGTH_SHORT).show();
            }

            MyLog.i(TAG, "Not sending text message because we don't have a password, so our next text message ID could be outdated anyway.");
            return;
        }

        schedulerPositioned.scheduleMessage(message, photo, textMessageID);
        saveMessageInStorage(message, photo, textMessageID);
        ActvWebView.rebuildWebViewInCurrentActivity(ActvMessages.class);
    }

    //----------------------------------------------------------------------------------------------
    private void saveMessageInStorage(String message, @Nullable Bitmap photo, int textMessageID) {
        TextMessage newMessage = createTextMessageEntry(message, photo, textMessageID);
        Set<TextMessage> messages = messagesStorage.getMessagesSet();
        messages.add(newMessage);
        messagesStorage.setMessageSet(messages);
    }

    //----------------------------------------------------------------------------------------------
    private TextMessage createTextMessageEntry(String message, @Nullable Bitmap photo, int textMessageID) {
        TextMessage newMessage = new TextMessage(message, false);
        newMessage.setSender(reqsStorage.getPhoneNo());
        newMessage.setTextMessageID(textMessageID);
        newMessage.setSentTimestampSeconds(System.currentTimeMillis() / 1000);
        if (photo != null)
            messagesStorage.setPhotoForMessage(newMessage, photoToBase64(photo));
//            setPhoto(newMessage, photoToBase64(photo));
        return newMessage;
    }
//
//    //----------------------------------------------------------------------------------------------
//    public void setPhoto(@NonNull TextMessage textMessage, @NonNull String photo) {
//        messagesStorage.setPhotoForMessage(textMessage, photo);
//    }

    //----------------------------------------------------------------------------------------------
    private String photoToBase64(@NonNull Bitmap photo) {
        String photoString;
        String base64Photo;
        ByteArrayOutputStream byteOS = new ByteArrayOutputStream();
        boolean success = photo.compress(Bitmap.CompressFormat.JPEG, 100, byteOS);
        byte[] data = byteOS.toByteArray();
        base64Photo = Base64.encodeToString(data, Base64.DEFAULT);
        photoString = "data:image/jpeg;base64," + base64Photo;
        return photoString;
    }

    //----------------------------------------------------------------------------------------------
    @Nullable
    public String getPhoto(TextMessage message) {
        return messagesStorage.getPhotoForMessage(message);
    }
}
