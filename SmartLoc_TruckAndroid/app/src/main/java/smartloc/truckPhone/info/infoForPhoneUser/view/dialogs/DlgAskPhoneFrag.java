package smartloc.truckPhone.info.infoForPhoneUser.view.dialogs;

import android.app.Dialog;
import android.content.Context;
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

import java.util.Objects;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import smartloc.truckPhone.R;
import smartloc.truckPhone.main.controller.main.Main;
import smartloc.truckPhone.main.model.ReqsStorage;
import smartloc.truckPhone.utils.CountryCodes;

//import androidx.fragment.app.DialogFragment;;


//==================================================================================================
public class DlgAskPhoneFrag extends DialogFragment implements AdapterView.OnItemSelectedListener {

    private static final String LOG_TAG = "PHONE_DIALOG";
    private static String PHONE_NUMBER = "";
    private static int COUNTRY_POSITION = -1;

    private Spinner spinner;
    private EditText editText;
    private Button button;
    private CountryCodes countryCodes;

    @Inject ReqsStorage reqsStorage;

    //==============================================================================================
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        ((Main) Objects.requireNonNull(getActivity())
                .getApplicationContext())
                .appGraph
                .inject(this);
    }


    // OVERRIDES
    //==============================================================================================
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        View view = inflater.inflate(R.layout.dialog_phone_number, container, false);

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

    //----------------------------------------------------------------------------------------------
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

    //----------------------------------------------------------------------------------------------
    @Override
    public void onDestroyView() {
        Log.d(LOG_TAG, "ON_DESTROY_VIEW()");

        Dialog dialog = getDialog();

        if (dialog != null && getRetainInstance())
            dialog.setDismissMessage(null);

        super.onDestroyView();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        Log.d(LOG_TAG, "ON_ITEM_SELECTED()");
        Log.d(LOG_TAG, String.valueOf(position));
        COUNTRY_POSITION = position;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        Log.d(LOG_TAG, "ON_NOTHING_SELECTED");
    }


    // GETTERS & SETTERS
    //==============================================================================================
    private boolean isPhoneValid() {
        String pattern = "^\\d{9,12}$";
        return PHONE_NUMBER.matches(pattern);
    }

    //----------------------------------------------------------------------------------------------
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

