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

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.main.model.ReqsStorage;
import smartloc.truckPhone.R;

import static smartloc.info.infoForPhoneUser.view.dialogs.DialogParams.addButton;

public class DialogFrag_AskPhoneNo extends DialogFragBase implements AdapterView.OnItemSelectedListener {

    private static final String LOG_TAG = "PHONE_DIALOG";
    private static String PHONE_NUMBER = "";
    private static int COUNTRY_POSITION = -1;

    private Spinner spinner;
    private EditText editText;
    private Button buttonOk;
    private final Map<String, String> countryCodes;

    private final ReqsStorage reqsStorage;

    public DialogFrag_AskPhoneNo() {
        this.reqsStorage = main.appGraph.reqsStorage();
        countryCodes = new HashMap<>();
        loadCountryCodes();
    }

//    public DialogFrag_AskPhoneNo(
//            @NotNull Main main,
//            @NotNull AppState appState,
//            @NotNull Dialogs dialogs,
//            @NotNull ReqsStorage reqsStorage) {
//
//        super(main, appState, dialogs);
//        this.reqsStorage = reqsStorage;
//        countryCodes = new HashMap<>();
//        loadCountryCodes();
//    }

    @Override
    public boolean dropWaitingBrothers() {
        return appState.hasPhoneNo();
    }

    @Override
    public String brothersId() {
        return brothersId_AskPhoneNo();
    }

    /**
     * Static for Dialogs to create dialogId while scheduling the dialog in dialogQueue
     */
    @NotNull
    public static String brothersId_AskPhoneNo() {
        return makeBrothersId(DialogFrag_AskPhoneNo.class);
    }

    @NotNull
    protected DialogParams makeDialogParams() {
        if (!appState.hasPhoneNo())
            return DialogParams.builder(
                    R.layout.dialog_phone,
                    getString(R.string.dialog_phone_first_declare))
                    .buttonYes(addButton(
                            getString(R.string.dialog_button_ok),
                            makeYesOnClickListener()))
                    .buttonNo(addButton(
                            getString(R.string.dialog_button_quit_smartloc),
                            makeExitOnClickListener()))
                    .build();
        else
            return DialogParams.builder(
                    R.layout.dialog_phone,
                    getString(R.string.dialog_phone_change))
                    .buttonYes(addButton(
                            getString(R.string.dialog_button_ok),
                            makeYesOnClickListener()))
                    .buttonCancel(addButton(
                            getString(R.string.dialog_button_cancel),
                            null))
                    .build();
    }

    @Override
    protected void prepViewCustom(@NotNull View view, Bundle savedInstanceState) {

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
        editText.addTextChangedListener(makeTextWatcher());

        // Button
        // ...............................................
        buttonOk = view.findViewById(R.id.dialog_button_yes);
        setButtonEnabledAndColor();

        // Restore data if dialog comes from background or phone has already been saved in storage
        restorePhoneNoAndCountry();
    }

    @NotNull
    private TextWatcher makeTextWatcher() {
        return new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                PHONE_NUMBER = editText.getText().toString();
                setButtonEnabledAndColor();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
    }

    /**
     * If the phone No is empty or incorrect then the button "OK" is disabled (in setButtonEnabledAndColor()  )
     * hence this listener will not be called
     */
    @NotNull
    private View.OnClickListener makeYesOnClickListener() {
        return (a) -> {
            final String countryName = spinner.getSelectedItem().toString();
            reqsStorage.setPhoneCountryName(countryName);

            final String countryCode = getCountryCode(countryName);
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
        restorePhoneNoAndCountry();
    }

    private void restorePhoneNoAndCountry() {
        if (appState.hasPhoneNo()) {
            String phoneNo = reqsStorage.getPhoneNo();
            String countryName = reqsStorage.getPhoneCountryName();
            String countryCode = getCountryCode(countryName);
            if (phoneNo == null || countryCode == null) return;

            phoneNo = phoneNo.substring(countryCode.length());
            editText.setText(phoneNo);

            List<String> countries = Arrays.asList(getResources().getStringArray(R.array.country_codes));
            for (int i = 0; i < countries.size(); i++)
                if (countries.get(i).equals(countryName)) {
                    spinner.setSelection(i);
                    break;
                }
        } else if (!PHONE_NUMBER.equals("")) {
            editText.setText(PHONE_NUMBER);
            editText.setSelection(editText.length());
            if (COUNTRY_POSITION != -1)
                spinner.setSelection(COUNTRY_POSITION);
        }
    }

    public String getCountryCode(String countryName) {
        return countryCodes.get(countryName);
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
        Log.d(LOG_TAG, String.valueOf(position));
        COUNTRY_POSITION = position;
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
    }


    // PRIVATE
    //==============================================================================================
    private boolean isPhoneValid() {
        String pattern = "^\\d{9,12}$";
        return PHONE_NUMBER.matches(pattern);
    }

    /**
     * This will also set button style via button-style -> @color/button_dialog_text_color (state-list)
     */
    private void setButtonEnabledAndColor() {
        buttonOk.setEnabled(isPhoneValid());
    }


    private void loadCountryCodes() {
        countryCodes.put("AD", "376");
        countryCodes.put("AL", "355");
        countryCodes.put("AM", "374");
        countryCodes.put("AT", "43");
        countryCodes.put("AZ", "994");
        countryCodes.put("BA", "387");
        countryCodes.put("BE", "32");
        countryCodes.put("BG", "359");
        countryCodes.put("BY", "375");
        countryCodes.put("CH", "41");
        countryCodes.put("CY", "357");
        countryCodes.put("CZ", "420");
        countryCodes.put("DE", "49");
        countryCodes.put("DK", "45");
        countryCodes.put("EE", "372");
        countryCodes.put("EL", "30");
        countryCodes.put("ES", "34");
        countryCodes.put("FI", "358");
        countryCodes.put("FR", "33");
        countryCodes.put("GE", "995");
        countryCodes.put("HR", "385");
        countryCodes.put("HU", "36");
        countryCodes.put("IE", "44");
        countryCodes.put("IS", "354");
        countryCodes.put("IT", "39");
        countryCodes.put("KZ", "7");
        countryCodes.put("LI", "423");
        countryCodes.put("LT", "370");
        countryCodes.put("LU", "352");
        countryCodes.put("LV", "371");
        countryCodes.put("MC", "377");
        countryCodes.put("MD", "373");
        countryCodes.put("ME", "382");
        countryCodes.put("MK", "389");
        countryCodes.put("MT", "356");
        countryCodes.put("NL", "31");
        countryCodes.put("NO", "47");
        countryCodes.put("PL", "");
        countryCodes.put("PT", "351");
        countryCodes.put("RO", "40");
        countryCodes.put("RS", "381");
        countryCodes.put("RU", "7");
        countryCodes.put("SE", "46");
        countryCodes.put("SI", "386");
        countryCodes.put("SK", "421");
        countryCodes.put("SM", "378");
        countryCodes.put("TR", "90");
        countryCodes.put("UA", "380");
        countryCodes.put("UK", "44");
        countryCodes.put("XK", "383");
    }
}