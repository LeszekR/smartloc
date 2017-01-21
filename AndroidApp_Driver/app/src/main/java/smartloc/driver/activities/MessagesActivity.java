package smartloc.driver.activities;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import smartloc.driver.R;

public class MessagesActivity extends AppCompatActivity {
    //Constants
    private static final String LOG_TAG = "MessagesActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        Log.v(LOG_TAG, "MessagesActivity created.");
    }

    public void buttonSendMessageOnClick(View view) {
        EditText editText = (EditText)findViewById(R.id.edit_text_new_message);
        TextView textView = (TextView)findViewById(R.id.text_view_messages);

        textView.append(editText.getText());
        editText.setText("");
    }
}
