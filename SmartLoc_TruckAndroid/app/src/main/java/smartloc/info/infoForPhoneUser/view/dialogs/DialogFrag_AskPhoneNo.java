package smartloc.info.infoForPhoneUser.view.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import org.jetbrains.annotations.NotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;

class DialogFrag_AskPhoneNo extends DialogFrag implements AdapterView.OnItemSelectedListener {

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
    DialogParams getDialogParams() {
//        return DialogParams.builder(
//                stringRes(R.string....))
//                .buttonYes(addButtonParams(
//                        stringRes(R.string....),
//                        ...)
//                .build();
        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
    }


    private View makeAskPhoneNoView() {
        //     (already implemented);
        //     if not hasPhone
        //         say: "The phone No is necessary for communication with SmartLoc server.";
        //     buttons: Ok, Exit app;
        //     else
        //         say "If you change the phone number you will have to call the office and ask them to enable registering your phone as new SmartLoc account."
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


        View view = inflater.inflate(R.layout.dialog_phone_number, container, false);

        setCancelable(false);

        // Country code spinner
        // ...............................................
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getActivity(),
                R.array.country_codes, android.R.layout.simple_spinner_item);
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
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Button
        // ...............................................
        countryCodes = CountryCodes.getInstance();
        button = view.findViewById(R.id.phone_positive_button);
        button.setOnClickListener(v -> {
            String countryCode = countryCodes.getPhoneNumber(spinner.getSelectedItem().toString());

            // after this Main in its update loop will soon request password for the phone
            reqsStorage.setPhoneNo(countryCode + PHONE_NUMBER);
//            Main.getInstance().setWaitForInput(false);

            dismiss();
            Log.d(LOG_TAG, reqsStorage.getPhoneNo());
        });

        return view;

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
        }
        else {
            button.setEnabled(false);
            button.setTextColor(getResources().getColor(android.R.color.darker_gray));
        }
    }
}