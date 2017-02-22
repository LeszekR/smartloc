package smartloc.driver.activities;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Handler;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.PersistentData;
import smartloc.driver.R;
import smartloc.driver.textMessages.TextMessage;

public class TextMessagesActivity extends AppCompatActivity {
    //Data
    private static TextMessagesActivity activeActivity;
    private static Animation fadeInAnimation;
    private String previousWebViewContents;

    //Constants
    private static final String LOG_TAG = "TextMessagesActivity";

    public static void rebuildMessagesViewInActiveActivity() {
        if( activeActivity != null )
            activeActivity.rebuildMessagesView(false);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        if( fadeInAnimation == null )
            fadeInAnimation = AnimationUtils.loadAnimation(Main.getInstance(), R.anim.fade_in);

        WebView webView = (WebView)findViewById(R.id.web_view_messages);
        webView.getSettings();
        webView.setBackgroundColor(Color.TRANSPARENT);

        rebuildMessagesView(true);

        Log.v(LOG_TAG, "TextMessagesActivity created.");
    }

    @Override
    protected void onResume() {
        super.onResume();

        activeActivity = this;
        rebuildMessagesView(true);
    }

    @Override
    protected void onPause() {
        super.onPause();

        activeActivity = null;
    }

    public void buttonSendMessageOnClick(View view) {
        EditText editText = (EditText)findViewById(R.id.edit_text_new_message);

        String text = editText.getText().toString();

        if( !text.isEmpty() ) {
            sendAndRegister(text);
            editText.setText("");
            rebuildMessagesView(false);
        }
    }

    public void rebuildMessagesView(final boolean useAnimation) {
        //TODO: HACK
        this.runOnUiThread(new Runnable() {
            @Override
            public void run() {

                StringBuilder sb = new StringBuilder();

                List<TextMessage> messages = new ArrayList<>(Main.getInstance().getPersistentData().getTextMessages());
                Collections.sort(messages);

                for(TextMessage message : messages) {
                    appendMessage(sb, message.getMessage(), message.isFromServer(), null);
                }

                String newContents = sb.toString();

                if(!newContents.equals(previousWebViewContents)) {
                    WebView webView = (WebView) findViewById(R.id.web_view_messages);
                    webView.loadDataWithBaseURL(null, newContents, "text/html", "utf-8", null);

                    if( useAnimation )
                        webView.setVisibility(View.INVISIBLE);

                    previousWebViewContents = newContents;

                    // scroll to bottom
                    webView.setWebViewClient(new WebViewClient() {
                        @Override
                        public void onPageFinished(WebView view, String url) {
                            view.scrollTo(0, Integer.MAX_VALUE);

                            if( useAnimation ) {
                                view.setVisibility(View.VISIBLE);
                                view.startAnimation(fadeInAnimation);
                            }
                        }
                    });
                }
            }
        });
    }

    private void appendMessage(StringBuilder sb, String message, boolean alignLeft, String extraText) {
        sb.append("<div style=\"float: ");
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

            sb.append("; border-radius: 18px; border: 1px solid lightgray; padding: 10px;\">");

            sb.append(Html.fromHtml(message).toString());
        }
        sb.append("</div>");

        sb.append("<div style=\"clear: both;\"></div>");

        sb.append("<div style=\"float: ");
        {
            if (alignLeft)
                sb.append("left");
            else
                sb.append("right");

            sb.append("; height: 1em; color: gray;\">");

            if( extraText != null )
                sb.append(Html.fromHtml(extraText).toString());
        }
        sb.append("</div>");

        sb.append("<div style=\"clear: both;\"></div>");
    }

    private void sendAndRegister(String message) {
        int textMessageID = Main.getInstance().getPersistentData().takeNextTextMessageID();

        if( textMessageID < 0 ) {
            Log.e(LOG_TAG, "Can't send text message because next textMessageID is unknown.");
            return;
        }

        Main.getInstance().getSender().sendTextMessage(message, textMessageID);

        PersistentData data = Main.getInstance().getPersistentData();

        TextMessage newMessage = new TextMessage(message, false);
        newMessage.setTextMessageID(textMessageID);
        newMessage.setSentTimestampSeconds(System.currentTimeMillis() / 1000);

        Set<TextMessage> messages = data.getTextMessages();
        messages.add(newMessage);
        data.setTextMessages(messages);
    }
}
