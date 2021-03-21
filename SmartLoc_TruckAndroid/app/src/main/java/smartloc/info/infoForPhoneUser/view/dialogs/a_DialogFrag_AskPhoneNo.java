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
import smartloc.main.controller.main.AppState;
import smartloc.main.controller.main.Main;
import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class a_DialogFrag_AskPhoneNo extends DialogFrag implements AdapterView.OnItemSelectedListener {

    private static final String LOG_TAG = "PHONE_DIALOG";
    private static String PHONE_NUMBER = "";
    private static int COUNTRY_POSITION = -1;

    private Spinner spinner;
    private EditText editText;
    private Button button;
    private CountryCodes countryCodes;

    private final ReqsStorage reqsStorage;


    public a_DialogFrag_AskPhoneNo(
            @NotNull Main main,
            @NotNull AppState appState,
            @NotNull Dialogs dialogs,
            @NotNull ReqsStorage reqsStorage) {

        super(main, appState, dialogs);
        this.reqsStorage = reqsStorage;
    }

    @NotNull
    DialogParams makeDialogParams() {
        if (!appState.hasPhoneNo())
            return DialogParams.builder(
                    R.layout.dialog_phone,
                    getString(R.string.dialog_phone_first_declare))
                    .buttonYes(addButton(
                            getString(R.string.button_ok),
                            makeYesOnClickListener()))
                    .buttonNo(addButton(
                            getString(R.string.button_quit_smartloc),
                            makeExitOnClickListener()))
                    .build();
        else
            return DialogParams.builder(
                    R.layout.dialog_phone,
                    getString(R.string.dialog_phone_change))
                    .buttonYes(addButton(
                            getString(R.string.button_ok),
                            makeYesOnClickListener()))
                    .buttonCancel(addButton(
                            getString(R.string.button_cancel),
                            null))
                    .build();
    }

    @Override
    void prepViewCustom(@NotNull View view) {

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
        button = view.findViewById(R.id.dialog_button_yes);
    }

    @NotNull
    private View.OnClickListener makeYesOnClickListener() {
        return (a) -> {
            // TODO stop OK if phone is empty
            countryCodes = CountryCodes.getInstance();
            String countryCode = countryCodes.getPhoneNumber(spinner.getSelectedItem().toString());
            reqsStorage.setPhoneNo(countryCode + PHONE_NUMBER);
        };
    }

    @NotNull
    private View.OnClickListener makeExitOnClickListener() {
        // TODO add confirm exit dialog ?
        return (a) -> {
            main.exitNoLocationSave();
        };
    }


    // HOOKS, INTERFACES
    // ============================================================================================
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