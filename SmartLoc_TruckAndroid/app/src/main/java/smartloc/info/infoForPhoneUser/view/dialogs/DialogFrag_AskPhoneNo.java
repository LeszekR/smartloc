package smartloc.info.infoForPhoneUser.view.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;

public class DialogFrag_AskPhoneNo extends DialogFrag implements AdapterView.OnItemSelectedListener {

    private static final String LOG_TAG = "PHONE_DIALOG";
    private static String PHONE_NUMBER = "";
    private static int COUNTRY_POSITION = -1;

    private Spinner spinner;
    private EditText editText;
    private Button button;
    private CountryCodes countryCodes;

    private final ReqsStorage reqsStorage;


    public DialogFrag_AskPhoneNo(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull ReqsStorage reqsStorage) {

        super(main, appState, dialogs);
        this.reqsStorage = reqsStorage;
    }

    @NotNull
    @Override
    public View onCreateView (@NotNull LayoutInflater inflater,
                              ViewGroup container,
                              Bundle savedInstanceState){
        View view = inflater.inflate(R.layout.dialog_phone_number, container);
        return makeAskPhoneNoView(view);
    }

    @NotNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        return new Dialog(requireActivity());
    }

    @NotNull
    DialogParams makeDialogParams() {
//        return DialogParams.builder(
//                stringRes(R.string.phone_dialog_title))
//                .buttonYes(addButtonParams(
//                        stringRes(R.string.button_ok),
//                        makeButtonOnClickListener()))
//                .view(makeAskPhoneNoView())
//                .build();
        return null;
    }

    @Override
    void prepViewCustom(@NotNull View view) {

    }


    private View makeAskPhoneNoView(@NotNull View view) {
        //     (already implemented);
        //     if not hasPhone
        //         say: "The phone No is necessary for communication with SmartLoc server.";
        //     buttons: Ok, Exit app;
        //     else
        //         say: "If you change the phone number you will have to call the office and ask them
        //         to enable registering your phone as new SmartLoc account."
        //     buttons: Ok, Cancel;
        // ::PICK_country_code () {
        // ::WRITE_number () {
        // BUT_Ok_dlgAskPhone () {
        //     MAIN_SERVICE.phoneSet (phoneTextView.value);
        //     THIS.dismissDialog;
        // BUT_Cancel_dlgAskPhone () {
        //     THIS.dismissDialog;
        // BUT_Exit_app_dlgAskPhone () {
        //     MAIN.exitAsk;
        //     THIS.dismissDialog;


        // Country code spinner
        // ...............................................
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                appState.getCurrActivity(),
                R.array.country_codes,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner = view.findViewById(R.id.phone_country_code_spinner);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(this);
        spinner.setSelection(37);

        // Phone number text view
        // ...............................................
        editText = view.findViewById(R.id.phone_number_edit_text);
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                PHONE_NUMBER = editText.getText().toString();
                setButtonTextColor();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Button
        // ...............................................
        button = view.findViewById(R.id.phone_positive_button);
        button.setOnClickListener(makeButtonOnClickListener());

        return view;
    }

//    @NotNull
//    private DialogInterface.OnClickListener makeButtonOnClickListener() {
//        return (dialog, which) -> {
//            countryCodes = CountryCodes.getInstance();
//            String countryCode = countryCodes.getPhoneNumber(spinner.getSelectedItem().toString());
//            reqsStorage.setPhoneNo(countryCode + PHONE_NUMBER);
//        };
//    }

    @NotNull
    private View.OnClickListener makeButtonOnClickListener() {
        return (a) -> {
            countryCodes = CountryCodes.getInstance();
            String countryCode = countryCodes.getPhoneNumber(spinner.getSelectedItem().toString());
            reqsStorage.setPhoneNo(countryCode + PHONE_NUMBER);
            dismiss();
//            Log.d(LOG_TAG, reqsStorage.getPhoneNo());
        };
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (!PHONE_NUMBER.equals("")) {
            editText.setText(PHONE_NUMBER);
            editText.setSelection(editText.length());
        }
        if (COUNTRY_POSITION != -1) {
            spinner.setSelection(COUNTRY_POSITION);
        }
        setButtonTextColor();
    }

    @Override
    public void onDestroyView() {
        Log.d(LOG_TAG, "ON_DESTROY_VIEW()");

        Dialog dialog = getDialog();

        if (dialog != null && getRetainInstance())
            dialog.setDismissMessage(null);

        super.onDestroyView();
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        Log.d(LOG_TAG, "ON_ITEM_SELECTED()");
        Log.d(LOG_TAG, String.valueOf(position));
        COUNTRY_POSITION = position;
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        Log.d(LOG_TAG, "ON_NOTHING_SELECTED");
    }


    // PRIVATE
    //==============================================================================================
    private boolean isPhoneValid() {
        String pattern = "^\\d{9,12}$";
        return PHONE_NUMBER.matches(pattern);
    }

    private void setButtonTextColor() {
        if (isPhoneValid()) {
            button.setEnabled(true);
            button.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            button.setEnabled(false);
            button.setTextColor(getResources().getColor(android.R.color.darker_gray));
        }
    }
}