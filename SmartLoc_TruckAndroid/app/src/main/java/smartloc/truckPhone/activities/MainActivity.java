package smartloc.truckPhone.activities;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.support.constraint.ConstraintLayout;
import android.support.constraint.Group;
import android.text.Layout;
import android.view.View;
import android.widget.Button;

import smartloc.truckPhone.dialogs.NotificationDialogFragment;
import smartloc.truckPhone.textMessages.TextMessageUIUtility;
import smartloc.truckPhone.utils.debugTools.DebugSettings;
import smartloc.truckPhone.utils.LanguageCodes;
import smartloc.truckPhone.main.Main;
import smartloc.truckPhone.R;
import smartloc.truckPhone.utils.MyLog;
import smartloc.truckPhone.utils.Util;
import smartloc.truckPhone.dialogs.TurnOnTrackingTimeDialog;
import smartloc.truckPhone.tracking.LocationReadSave;
import smartloc.truckPhone.tracking.TrackingOnOff;


//==================================================================================================
public class MainActivity extends BaseActivity {

    //Constants
    private static final String LOG_TAG = "MainActivity";
    private static final String EXIT_DIALOG_TAG = "EXIT_DIALOG";

    @Override
    protected int getLayoutID() {
        return R.layout.activity_main;
    }


    // PUBLIC
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        initLayout();

        MyLog.v(LOG_TAG, "MainActivity created.");
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onStart() {
        super.onStart();
        updateTrackingButton();
    }


    // BUTTONS ONCLICK
    //==============================================================================================
    public void buttonPLOnClick(View view) {
        setLocale(LanguageCodes.POLISH);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonEnOnClick(View view) {
        setLocale(LanguageCodes.ENGLISH);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonFrOnClick(View view) {
        setLocale(LanguageCodes.FRENCH);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonDeOnClick(View view) {
        setLocale(LanguageCodes.GERMAN);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonCurrentOrderOnClick(View view) {
        startActivity(new Intent(this, CurrentOrderActivity.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonAllOrdersOnClick(View view) {
        startActivity(new Intent(this, AllOrdersActivity.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonMessagesOnClick(View view) {
        TextMessageUIUtility.tryStartTextMessagesActivity(this);
    }

    //----------------------------------------------------------------------------------------------
    public void buttonQuickMessagesOnClick(View view) {
        startActivity(new Intent(this, QuickMessagesActivity.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonDrivingStyleOnClick(View view) {
        startActivity(new Intent(this, DrivingStyleActivity.class));
    }

    //----------------------------------------------------------------------------------------------
    public void buttonTrackingOnClick(View view) {
        toggleTracking();
    }

    //----------------------------------------------------------------------------------------------
    public void buttonExitOnClick(View view) {

        NotificationDialogFragment exitDialog = NotificationDialogFragment.newInstance(
                getResources().getString(R.string.dialog_really_quit_title),
                getResources().getString(R.string.dialog_really_quit),
                getResources().getString(R.string.button_back),
                getResources().getString(R.string.button_quit_smartloc)
        );

        exitDialog.setCancelable(false);

        exitDialog.setNegativeButtonListener(v -> exitDialog.dismiss());

        exitDialog.setPositiveButtonListener(v -> {
            LocationReadSave.saveCurrentLocation();
            this.finish();
            Util.exit();
        });

        exitDialog.show(getSupportFragmentManager(), EXIT_DIALOG_TAG);
    }

    //----------------------------------------------------------------------------------------------
    public void updateTrackingButton() {
        final Button trackingButton = findViewById(R.id.button_tracking);

        if (Main.getInstance().getPersistentData().isTrackingEnabled()) {
            trackingButton.setText(R.string.button_tracking_disable);
            trackingButton.getBackground().setColorFilter(Color.argb(255, 220, 255, 220), PorterDuff.Mode.MULTIPLY);
        }
        else {
            trackingButton.setText(R.string.button_tracking_enable);
            trackingButton.getBackground().setColorFilter(Color.argb(255, 255, 220, 220), PorterDuff.Mode.MULTIPLY);
        }
    }


    // PRIVATE
    //==============================================================================================
    private void setLocale(String lang) {
        if (Util.getLocale().equals(lang))
            return;

        Util.setLocale(lang);
        Util.refreshActivity(this, R.id.main_content, R.layout.activity_main);
        initLayout();
    }

    //----------------------------------------------------------------------------------------------
    private void initLayout() {
        addDebugButton();
//        addClickToMainButtons();
    }

    //----------------------------------------------------------------------------------------------
    private void toggleTracking() {
        if (Main.getInstance().getPersistentData().isTrackingEnabled()) {
            Dialog dialog = TurnOnTrackingTimeDialog.newInstance(this);
            dialog.show();
            // tracking state_list_button_main will be updated asynchronously in TurnOnTrackingTimeDialog
        }
        else {
            Main.getInstance().getTrackingAutoActivator().disable();
            TrackingOnOff.startTracking();
            Util.askTurnOnGpsIfShould(this);
            updateTrackingButton();
        }
    }

    //----------------------------------------------------------------------------------------------
    private void addDebugButton() {
        if (!DebugSettings.ADD_DEBUG_BUTTON)
            return;

        final MainActivity activity = this;

        Button button = findViewById(R.id.button_exit);
        button.setOnLongClickListener(new View.OnLongClickListener() {
              @Override
              public boolean onLongClick(View view) {
                  startActivity(new Intent(activity, DebugActivity.class));
                  return false;
              }
          }
        );

//        Group state_list_button_main;
//        int refIds[];
//
//        state_list_button_main = findViewById(R.id.button_current_order);
//        refIds = state_list_button_main.getReferencedIds();
//        for (int id : refIds) {
//            findViewById(id).setOnLongClickListener(new View.OnLongClickListener() {
//              public boolean onLongClick(View view) {
//                  startActivity(new Intent(activity, DebugActivity.class));
//                  return false;
//              }
//            });
//        }
    }

//    //----------------------------------------------------------------------------------------------
//    private void addClickToMainButtons() {
//        Group state_list_button_main;
//        int refIds[];
//
//        state_list_button_main = findViewById(R.id.button_current_order);
//        refIds = state_list_button_main.getReferencedIds();
//        for (int id : refIds) {
//            findViewById(id).setOnClickListener(new View.OnClickListener() {
//                public void onClick(View view) {
//                    buttonCurrentOrderOnClick(view);
//                }
//            });
//        };
//
//        state_list_button_main = findViewById(R.id.button_all_orders);
//        refIds = state_list_button_main.getReferencedIds();
//        for (int id : refIds) {
//            findViewById(id).setOnClickListener(new View.OnClickListener() {
//                public void onClick(View view) {
//                    buttonAllOrdersOnClick(view);
//                }
//            });
//        };
//
//        state_list_button_main = findViewById(R.id.button_messages_main);
//        refIds = state_list_button_main.getReferencedIds();
//        for (int id : refIds) {
//            findViewById(id).setOnClickListener(new View.OnClickListener() {
//                public void onClick(View view) {
//                    buttonMessagesOnClick(view);
//                }
//            });
//        };
//
//        state_list_button_main = findViewById(R.id.button_quick_messages_main);
//        refIds = state_list_button_main.getReferencedIds();
//        for (int id : refIds) {
//            findViewById(id).setOnClickListener(new View.OnClickListener() {
//                public void onClick(View view) {
//                    buttonQuickMessagesOnClick(view);
//                }
//            });
//        };
//
//        state_list_button_main = findViewById(R.id.button_driving_style);
//        refIds = state_list_button_main.getReferencedIds();
//        for (int id : refIds) {
//            findViewById(id).setOnClickListener(new View.OnClickListener() {
//                public void onClick(View view) {
//                    buttonDrivingStyleOnClick(view);
//                }
//            });
//        };
//
//        state_list_button_main = findViewById(R.id.button_tracking);
//        refIds = state_list_button_main.getReferencedIds();
//        for (int id : refIds) {
//            findViewById(id).setOnClickListener(new View.OnClickListener() {
//                public void onClick(View view) {
//                    buttonTrackingOnClick(view);
//                }
//            });
//        };
//
//        state_list_button_main = findViewById(R.id.button_exit);
//        refIds = state_list_button_main.getReferencedIds();
//        for (int id : refIds) {
//            findViewById(id).setOnClickListener(new View.OnClickListener() {
//                public void onClick(View view) {
//                    buttonExitOnClick(view);
//                }
//            });
//        };
//    }
}
