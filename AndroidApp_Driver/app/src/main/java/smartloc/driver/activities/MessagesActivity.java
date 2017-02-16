package smartloc.driver.activities;

import android.graphics.Color;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Html;
import android.text.Spanned;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import smartloc.driver.Main;
import smartloc.driver.PersistentData;
import smartloc.driver.R;
import smartloc.driver.messages.Message;

public class MessagesActivity extends AppCompatActivity {
    //Data
    private static MessagesActivity activeActivity;
    private String previousWebViewContents;

    //Constants
    private static final String LOG_TAG = "MessagesActivity";

    public static MessagesActivity getActiveActivity() {
        return activeActivity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        WebView webView = (WebView)findViewById(R.id.web_view_messages);
        webView.getSettings();
        webView.setBackgroundColor(Color.TRANSPARENT);

        rebuildMessagesView();

        Log.v(LOG_TAG, "MessagesActivity created.");
    }

    @Override
    protected void onResume() {
        super.onResume();

        activeActivity = this;
        rebuildMessagesView();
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
            rebuildMessagesView();
        }
    }

    public void rebuildMessagesView() {
        StringBuilder sb = new StringBuilder();

        List<Message> messages = new ArrayList<>(Main.getInstance().getPersistentData().getMessages());
        Collections.sort(messages);

        for(Message message : messages) {
            appendMessage(sb, message.getMessage(), message.isFromServer(), null);
        }

        String newContents = sb.toString();

        if(!newContents.equals(previousWebViewContents)) {
            WebView webView = (WebView) findViewById(R.id.web_view_messages);
            webView.loadDataWithBaseURL(null, newContents, "text/html", "utf-8", null);
            previousWebViewContents = newContents;

            // scroll to bottom
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageCommitVisible(WebView view, String url) {
                    view.scrollTo(0, Integer.MAX_VALUE);
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    view.scrollTo(0, Integer.MAX_VALUE);
                }
            });
        }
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
        int ID = Main.getInstance().getProtocols().sendTextMessage(message);

        PersistentData data = Main.getInstance().getPersistentData();

        Message newMessage = new Message(message, false);
        newMessage.setID(ID);
        newMessage.setSentTimestampSeconds(System.currentTimeMillis() / 1000);

        Set<Message> messages = data.getMessages();
        messages.add(newMessage);
        data.setMessages(messages);
    }
}
