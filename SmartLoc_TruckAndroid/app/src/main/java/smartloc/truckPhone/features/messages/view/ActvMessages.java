package smartloc.truckPhone.features.messages.view;

import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Html;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import smartloc.truckPhone.R;
import smartloc.truckPhone.features.messages.controller.MessageUtility;
import smartloc.truckPhone.features.messages.model.MessagesStorage;
import smartloc.truckPhone.features.messages.model.TextMessage;
import smartloc.truckPhone.features.orders.view.ActvWebView;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.view.ActvMain;
import smartloc.truckPhone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositioned;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.utils.debugTools.MyLog;

//==================================================================================================
// TODO - add Dagger scope annotation here and to its dependencies
public class ActvMessages extends ActvWebView {

    private static final String TAG = "ActvMessages";

    private static final int TAKE_PHOTO_REQUEST_CODE = 0;
    private static final int PICK_IMAGE_REQUEST_CODE = 1;
    private static final int PHOTO_SIZE_LIMIT = 1024 * 1024; // 1MB
    private Uri imageUri;


    @Inject protected Main main;
    @Inject protected Util util;
    @Inject protected SchedulerPositioned schedulerPositioned;
    @Inject protected MessagesStorage messagesStorage;
    @Inject protected MessageUtility messageUtility;


    // WEB VIEW ACTIVITY IMPLEMENTATION
    //==============================================================================================
    @Override
    protected int getLayoutID() {
        return R.layout.activity_text_messages;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected int getWebViewId() {
        return R.id.text_msgs_web_view;
    }

    //----------------------------------------------------------------------------------------------
    @NonNull
    @Override
    protected String getWebViewContents() {
        StringBuilder sb = new StringBuilder();

        sb.append("<body>");
        sb.append("<div style='overflow-x: hidden;'>");
        {
            List<TextMessage> messages = new ArrayList<>(messagesStorage.getMessagesSet());
            Collections.sort(messages);

            Date previousMessageDate = null;

            for (TextMessage message : messages) {
                Date sent = message.getSentDate();

                if (previousMessageDate == null || !util.isSameDay(sent, previousMessageDate))
                    appendDate(sb, sent);

                // don't show schedulerPositioned if it's us
                String sender = message.isFromServer() ? message.getSender() : null;

                // show tick if the server has received our message
                int tickCount = 0;
                if (!message.isFromServer()) {
                    if (message.getReceivedTimestampSeconds() >= 0)
                        tickCount++;
                    if (message.getViewedTimestampSeconds() >= 0)
                        tickCount++;
                }

                appendMessage(sb,
                        message.getMessage(),
                        messageUtility.getPhoto(message),
                        sender,
                        message.isFromServer(),
                        sent,
                        tickCount);

                previousMessageDate = sent;
            }
        }
        sb.append("</div>");
        sb.append("</body>");

        return sb.toString();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void rebuildWebView(final boolean useAnimation) {
        super.rebuildWebView(useAnimation);

        // send view confirmation
        boolean changedAnything = false;
        Set<TextMessage> messages = messagesStorage.getMessagesSet();
        for (TextMessage message : messages) {
            if (message.isFromServer() && !message.getViewConfirmationSentToServer()) {
                schedulerPositioned.scheduleConfirmedMessageView(message.getTextMessageIDAssignedByServer());
                message.setViewConfirmationSentToServer(true);
                changedAnything = true;
            }
        }
        if (changedAnything)
            messagesStorage.setMessageSet(messages);
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected boolean scrollToBottomInitially() {
        return true;
    }


    // ACTIVITY LIFE CYCLE
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ((Main)getApplicationContext()).appGraph.inject(this);
        super.onCreate(savedInstanceState);

        MyLog.v(TAG, "ActvMessages created.");
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @NonNull Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Uri source = null;

        if (resultCode == RESULT_OK) {
            Bitmap bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);

            if (requestCode == TAKE_PHOTO_REQUEST_CODE) {
                bitmap = grabImage();
                source = imageUri;

            } else if (requestCode == PICK_IMAGE_REQUEST_CODE) {
                try {
                    bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), data.getData());
                    source = data.getData();
                } catch (IOException e) {
                    e.printStackTrace();
                    MyLog.e(TAG, "IO error: " + e.getMessage());
                    Toast.makeText(
                            this,
                            "Something is broken. Cannot get selected image.",
                            Toast.LENGTH_LONG
                    ).show();
                    bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
                    source = null;
                }
            }

            if (source != null) {
                bitmap = rotatePhoto(bitmap, source);
            }
            bitmap = resizePhoto(bitmap);
            messageUtility.sendAndRegister("", bitmap);
        }
    }



    // BUTTON ACTIONS
    //==============================================================================================
    public void buttonSendMessageOnClick(View view) {
        EditText editText = findViewById(R.id.text_msgs_edit_text_new);

        String text = editText.getText().toString();

        if (!text.isEmpty()) {
            messageUtility.sendAndRegister(text);
            editText.setText("");
        }
    }

    //----------------------------------------------------------------------------------------------
    public void buttonHome(View view) {
        startActivity(new Intent(this, ActvMain.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonQuickMessagesOnClick(View view) {
        startActivity(new Intent(this, ActvMessagesQuick.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonNewPhotoOnClick(View view) {
        File photo;
        try {
            photo = this.createTemporaryFile("picture", ".jpg");
        } catch (IOException e) {
            MyLog.e(TAG, "Error while saving file: " + e.getMessage());
            Toast.makeText(
                    this,
                    "Something is broken. Cannot take image shot.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        imageUri = FileProvider.getUriForFile(this, this.getApplicationContext().getPackageName() + ".provider", photo);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
        startActivityForResult(cameraIntent, TAKE_PHOTO_REQUEST_CODE);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonPhotoFromGalleryOnClick(View view) {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);

        startActivityForResult(Intent.createChooser(intent, util.translate(R.string.select_picture)),
                PICK_IMAGE_REQUEST_CODE);
    }



    // PRIVATE
    //==============================================================================================
    private void appendDate(@NonNull StringBuilder sb, Date date) {
        String text;
        if (util.isToday(date))
            text = util.translate(R.string.today);
        else if (util.isYesterday(date))
            text = util.translate(R.string.yesterday);
        else
            text = new SimpleDateFormat("d MMM").format(date);

        sb.append("<div style='color: gray; text-align: center; margin-bottom: 13px;'>");
        {
            sb.append(text);
        }
        sb.append("</div>");
    }

    //----------------------------------------------------------------------------------------------
    private File createTemporaryFile(String part, String ext) throws IOException {
        File tempDir = new File(
                Environment.getExternalStorageDirectory().getAbsolutePath()
                        + "/.temp/"
        );
        if (!tempDir.exists())
            tempDir.mkdirs();

        return File.createTempFile(part, ext, tempDir);
    }

    //----------------------------------------------------------------------------------------------
    private void appendMessage(StringBuilder sb, String message, @Nullable String photo, @Nullable String sender, boolean alignLeft, Date date, int tickCount) {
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

            if (photo != null) {
                sb.append("<img src='").append(photo).append("' style='width: 100px; height: 100px'/>");
            }

            sb.append("<br/>");

            // space
            sb.append("<div style='height: 5px;'></div>");

            // schedulerPositioned or tick
            if (sender != null || tickCount > 0) {
                sb.append("<div style='font-size: 12px; color: #a0a0a0; float: left;'>");
                {
                    for (int i = 0; i < tickCount; i++) {
                        sb.append("✓");
                    }

                    if (sender != null)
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

    //----------------------------------------------------------------------------------------------
    private Bitmap grabImage() {
        this.getContentResolver().notifyChange(imageUri, null);
        ContentResolver contentResolver = this.getContentResolver();
        Bitmap bitmap;
        try {
            bitmap = android.provider.MediaStore.Images.Media.getBitmap(contentResolver, imageUri);
        } catch (IOException e) {
            MyLog.e(TAG, "IO error: " + e.getMessage());
            Toast.makeText(
                    this,
                    "Something is broken. Cannot get image.",
                    Toast.LENGTH_LONG
            ).show();
            bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        }

        return bitmap;
    }

    //----------------------------------------------------------------------------------------------
    private int getOrientation(Uri imageSource) {
        String[] orientationColumn = {MediaStore.Images.Media.ORIENTATION};
        Cursor cur = managedQuery(imageSource, orientationColumn, null, null, null);
        int orientation = -1;
        if (cur != null && cur.moveToFirst()) {
            int columnIndex = cur.getColumnIndex(orientationColumn[0]);
            if (columnIndex >= 0) {
                return cur.getInt(columnIndex);
            }
            cur.close();
        }
        return ExifInterface.ORIENTATION_UNDEFINED;
    }

    //----------------------------------------------------------------------------------------------
    private Bitmap rotatePhoto(@NonNull Bitmap bitmap, Uri imageSource) {
        int orientation = getOrientation(imageSource);

        Matrix matrix = new Matrix();

        switch (orientation) {
            case ExifInterface.ORIENTATION_UNDEFINED:
            case ExifInterface.ORIENTATION_NORMAL:
                return bitmap;

            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.postRotate(90);
                break;

            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.postRotate(180);
                break;

            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.postRotate(270);
                break;
        }

        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    //----------------------------------------------------------------------------------------------
    private static Bitmap resizePhoto(Bitmap photo) {
        float width = photo.getWidth();
        float height = photo.getHeight();

        float size = width * height * 4;

        if (size <= PHOTO_SIZE_LIMIT) {
            return photo;
        }

        float scale = (float) Math.sqrt(PHOTO_SIZE_LIMIT / size);

        return Bitmap.createScaledBitmap(photo, (int) (scale * width), (int) (scale * height), false);
    }
}
