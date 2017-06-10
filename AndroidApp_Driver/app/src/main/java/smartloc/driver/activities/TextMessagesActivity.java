package smartloc.driver.activities;

import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Html;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.zip.GZIPOutputStream;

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
    private static final int PHOTO_SIZE_LIMIT = 1073741824; // 1MB
    private Uri imageUri;
    private File photo;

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

                if (previousMessageDate == null || !Util.isSameDay(sent, previousMessageDate))
                    appendDate(sb, sent);

                // don't show sender if it's us
                String sender = message.isFromServer() ? message.getSender() : null;

                // show tick if the server has received our message
                int tickCount = 0;
                if( !message.isFromServer() ) {
                    if( message.getReceivedTimestampSeconds() >= 0 )
                        tickCount++;
                    if( message.getViewedTimestampSeconds() >= 0 )
                        tickCount++;
                }

                appendMessage(sb, message.getMessage(), sender, message.isFromServer(), sent, tickCount);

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
        for (TextMessage message : messages) {
            if (message.isFromServer() && !message.getViewConfirmationSentToServer()) {
                sender.sendConfirmedTextMessageView(message.getTextMessageIDAssignedByServer());
                message.setViewConfirmationSentToServer(true);
                changedAnything = true;
            }
        }
        if (changedAnything)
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

    private File createTemporaryFile(String part, String ext) throws IOException {
        File tempDir = new File(
                Environment.getExternalStorageDirectory().getAbsolutePath()
                        + "/.temp/"
        );
        if (!tempDir.exists())
            tempDir.mkdirs();

        return File.createTempFile(part, ext, tempDir);
    }

    public void buttonNewPhotoOnClick(View view) {
        try {
            photo = this.createTemporaryFile("picture", ".jpg");
        } catch (IOException e) {
            Log.e(LOG_TAG, "Error while saving file: " + e.getMessage());
            Toast.makeText(
                    this,
                    "Something is broken. Cannot take image shot.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        imageUri = Uri.fromFile(photo);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
        startActivityForResult(cameraIntent, TAKE_PHOTO_REQUEST_CODE);
    }

    public void buttonPhotoFromGalleryOnClick(View view) {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);

        startActivityForResult(Intent.createChooser(intent, Util.translate(R.string.select_picture)),
                PICK_IMAGE_REQUEST_CODE);
    }

    private void appendDate(StringBuilder sb, Date date) {
        String text;
        if (Util.isToday(date))
            text = Util.translate(R.string.today);
        else if (Util.isYesterday(date))
            text = Util.translate(R.string.yesterday);
        else
            text = new SimpleDateFormat("d MMM").format(date);

        sb.append("<div style='color: gray; text-align: center; margin-bottom: 13px;'>");
        {
            sb.append(text);
        }
        sb.append("</div>");
    }

    private void appendMessage(StringBuilder sb, String message, String sender, boolean alignLeft, Date date, int tickCount) {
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

            // sender or tick
            if (sender != null || tickCount > 0) {
                sb.append("<div style='font-size: 12px; color: #a0a0a0; float: left;'>");
                {
                    for( int i = 0; i < tickCount; i++ ) {
                        sb.append('✓');
                    }

                    if( sender != null )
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

    private static Bitmap resizePhoto(Bitmap photo) {
        float width = photo.getWidth();
        float height = photo.getHeight();
        float scale = width * height * 4 / PHOTO_SIZE_LIMIT; // 4 because Bitmap is RGBA
        Matrix matrix = new Matrix();
        matrix.postScale(width * scale / 2, height * scale / 2);

        return Bitmap.createBitmap(photo, 0, 0, (int) width, (int) height, matrix, false);
    }

    private Bitmap grabImage() {
        this.getContentResolver().notifyChange(imageUri, null);
        ContentResolver contentResolver = this.getContentResolver();
        Bitmap bitmap;
        try {
            bitmap = android.provider.MediaStore.Images.Media.getBitmap(contentResolver, imageUri);
        } catch (IOException e) {
            Log.e(LOG_TAG, "IO error: " + e.getMessage());
            Toast.makeText(
                    this,
                    "Something is broken. Cannot get image.",
                    Toast.LENGTH_LONG
            ).show();
            bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        }

        return bitmap;
    }

    private static String compressImage(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        try {
            GZIPOutputStream gzipOutputStream = new GZIPOutputStream(stream);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, gzipOutputStream);
            gzipOutputStream.flush();
            gzipOutputStream.close();
            stream.close();

            return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP);
        } catch (IOException e) {
            Log.e(LOG_TAG, "Error while compressing image: " + e.getMessage());
            return "";
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            Bitmap bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);

            if (requestCode == TAKE_PHOTO_REQUEST_CODE) {
                bitmap = grabImage();

            } else if (requestCode == PICK_IMAGE_REQUEST_CODE) {
                try {
                    bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), data.getData());
                } catch (IOException e) {
                    e.printStackTrace();
                    Log.e(LOG_TAG, "IO error: " + e.getMessage());
                    Toast.makeText(
                            this,
                            "Something is broken. Cannot get selected image.",
                            Toast.LENGTH_LONG
                    ).show();
                    bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
                }
            }

            bitmap = resizePhoto(bitmap);
            String sendablePhoto = compressImage(bitmap);

            // TODO: Send this photo.
        }
    }
}
