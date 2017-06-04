package smartloc.driver.activities;

import android.content.Intent;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.EditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.R;
import smartloc.driver.Util;
import smartloc.driver.communication.Sender;
import smartloc.driver.persistentData.PersistentData;
import smartloc.driver.textMessages.TextMessage;
import smartloc.driver.textMessages.TextMessageUtility;

public class TextMessagesActivity extends WebViewActivity {
    //Constants
    private static final String LOG_TAG = "TextMessagesActivity";
    private static final int TAKE_PHOTO_REQUEST_CODE = 0;
    private static final int PICK_IMAGE_REQUEST_CODE = 1;

    @Override
    protected int getLayoutID() {
        return R.layout.activity_messages;
    }

    @Override
    protected int getWebViewId() {
        return R.id.web_view_messages;
    }

    @Override
    protected String getWebViewContents() {
        StringBuilder sb = new StringBuilder();

        sb.append("<body>");
        sb.append("<div style='overflow-x: hidden;'>");
        {
            List<TextMessage> messages = new ArrayList<>(Main.getInstance().getPersistentData().getTextMessages());
            Collections.sort(messages);

            Date previousMessageDate = null;

            for (TextMessage message : messages) {
                Date sent = message.getSentDate();

                if( previousMessageDate == null || !Util.isSameDay(sent, previousMessageDate) )
                    appendDate(sb, sent);

                // don't show sender if it's us
                String sender = message.isFromServer() ? message.getSender() : null;

                appendMessage(sb, message.getMessage(), sender, message.isFromServer(), sent);

                previousMessageDate = sent;
            }
        }
        sb.append("</div>");
        sb.append("</body>");

        return sb.toString();
    }

    @Override
    protected void rebuildWebView(final boolean useAnimation) {
        super.rebuildWebView(useAnimation);

        Main main = Main.getInstance();
        Sender sender = main.getSender();
        PersistentData persistentData = main.getPersistentData();

        // send view confirmation
        boolean changedAnything = false;
        Set<TextMessage> messages = persistentData.getTextMessages();
        for( TextMessage message : messages ) {
            if( message.isFromServer() && !message.getViewConfirmationSentToServer() ) {
                sender.sendConfirmedTextMessageView(message.getTextMessageIDAssignedByServer());
                message.setViewConfirmationSentToServer(true);
                changedAnything = true;
            }
        }
        if( changedAnything )
            persistentData.setTextMessages(messages);
    }

    @Override
    protected boolean scrollToBottomInitially() {
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.v(LOG_TAG, "TextMessagesActivity created.");
    }

    public void buttonSendMessageOnClick(View view) {
        EditText editText = (EditText) findViewById(R.id.edit_text_new_message);

        String text = editText.getText().toString();

        if (!text.isEmpty()) {
            TextMessageUtility.sendAndRegister(text);
            editText.setText("");
        }
    }

    public void buttonQuickMessagesOnClick(View view) {
        startActivity(new Intent(this, QuickMessagesActivity.class));
    }

    public void buttonNewPhotoOnClick(View view) {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(cameraIntent, TAKE_PHOTO_REQUEST_CODE);
    }

    public void buttonPhotoFromGalleryOnClick(View view) {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);

        startActivityForResult(Intent.createChooser(intent, Util.translate(R.string.select_picture)),
                PICK_IMAGE_REQUEST_CODE);
    }

    private void appendSender(StringBuilder sb, String sender) {
        sb.append("<div style='color: gray; text-align: center; margin-bottom: 13px;'>");
        {
            sb.append(Html.fromHtml(sender).toString());
        }
        sb.append("</div>");
    }

    private void appendDate(StringBuilder sb, Date date) {
        String text;
        if( Util.isToday(date) )
            text = Util.translate(R.string.today);
        else if( Util.isYesterday(date) )
            text = Util.translate(R.string.yesterday);
        else
            text = new SimpleDateFormat("d MMM").format(date);

        sb.append("<div style='color: gray; text-align: center; margin-bottom: 13px;'>");
        {
            sb.append(text);
        }
        sb.append("</div>");
    }

    private void appendMessage(StringBuilder sb, String message, String sender, boolean alignLeft, Date date) {
        sb.append("<div style='margin-bottom: 10px; float: ");
        {
            if (alignLeft)
                sb.append("left");
            else
                sb.append("right");

            sb.append("; background-color: ");

            if (alignLeft)
                sb.append("#eeeeee");
            else
                sb.append("#6666bb");

            sb.append("; color: ");

            if (alignLeft)
                sb.append("black");
            else
                sb.append("white");

            sb.append("; border-radius: 18px; border: 1px solid lightgray; padding: 10px;'>");

            sb.append(Html.fromHtml(message).toString());

            sb.append("<br/>");

            // space
            sb.append("<div style='height: 5px;'></div>");

            // sender
            if( sender != null ) {
                sb.append("<div style='font-size: 12px; color: #a0a0a0; float: left;'>");
                {
                    sb.append(sender);
                }
                sb.append("</div>");
            }

            // date
            sb.append("<div style='font-size: 12px; color: #a0a0a0; text-align: right;'>");
            {
                sb.append(new SimpleDateFormat("HH:mm").format(date));
            }
            sb.append("</div>");
        }
        sb.append("</div>");

        sb.append("<div style='clear: both;'></div>");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if( resultCode == RESULT_OK ) {
            if (requestCode == TAKE_PHOTO_REQUEST_CODE) {
                // TODO: send picture
            }
            else if (requestCode == PICK_IMAGE_REQUEST_CODE) {
                // TODO: send image
            }
        }
    }
}
