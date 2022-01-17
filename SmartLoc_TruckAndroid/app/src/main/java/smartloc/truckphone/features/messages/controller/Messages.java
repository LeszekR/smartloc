package smartloc.truckphone.features.messages.controller;

import android.graphics.Bitmap;
import android.util.Base64;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.R;
import smartloc.truckphone.features.messages.model.MessagesStorage;
import smartloc.truckphone.features.messages.model.TextMessage;
import smartloc.truckphone.features.messages.view.ActvMessages;
import smartloc.truckphone.features.orders.view.ActvWebView;
import smartloc.truckphone.globals.components.activityComponents.BaseActivity;
import smartloc.truckphone.globals.utils.Util;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForPhoneUser.controller.Info;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.model.ReqsStorage;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckphone.testTools.MyLog;

@Singleton
public class Messages {

    private final String TAG = getClass().getSimpleName() + "@" + this.hashCode();

    private final AppState appState;
    private final Info info;
    private final MessagesStorage messagesStorage;
    private final ReqsStorage reqsStorage;
    private final SchedulerPositioned schedulerPositioned;
    private final Util util;
    private final UtilsTime utilsTime;


    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public Messages(
            @NonNull AppState appState,
            @NonNull Info info,
            @NonNull MessagesStorage messagesStorage,
            @NonNull ReqsStorage reqsStorage,
            @NonNull SchedulerPositioned schedulerPositioned,
            @NonNull Util util,
            @NonNull UtilsTime utilsTime) {

        this.appState = appState;
        this.info = info;
        this.messagesStorage = messagesStorage;
        this.reqsStorage = reqsStorage;
        this.schedulerPositioned = schedulerPositioned;
        this.util = util;
        this.utilsTime = utilsTime;
    }


    // PUBLIC
    // ==============================================================================================
    public boolean textMessageExistsSentToServer(int textMessageID) {
        Set<TextMessage> messages = messagesStorage.getMessagesSet();

        for (TextMessage message : messages) {
            if (message.getTextMessageIDAssignedByMe() == textMessageID)
                return true;
        }

        return false;
    }

    public void sendAndRegister(String message) {
        sendAndRegister(message, null);
    }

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

        if (!appState.isGpsOn())
            info.askGpsNoDialog();

        schedulerPositioned.scheduleMessage(message, photo, textMessageID);
        saveMessageInStorage(message, photo, textMessageID);
        ActvWebView.rebuildWebViewInCurrentActivity(ActvMessages.class);
    }

    @Nullable
    public String getPhoto(TextMessage message) {
        return messagesStorage.getPhotoForMessage(message);
    }


    // PRIVATE
    // ==============================================================================================
    private void saveMessageInStorage(String message, @Nullable Bitmap photo, int textMessageID) {
        TextMessage newMessage = createTextMessageEntry(message, photo, textMessageID);
        Set<TextMessage> messages = messagesStorage.getMessagesSet();
        messages.add(newMessage);
        messagesStorage.setMessageSet(messages);
    }

    private TextMessage createTextMessageEntry(String message, @Nullable Bitmap photo, int textMessageID) {
        TextMessage newMessage = new TextMessage(message, false);
        newMessage.setSender(reqsStorage.getPhoneNo());
        newMessage.setTextMessageID(textMessageID);
        newMessage.setSentTimestampSeconds(utilsTime.nowMillis() / 1000);
        if (photo != null)
            messagesStorage.setPhotoForMessage(newMessage, photoToBase64(photo));
        return newMessage;
    }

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
}
