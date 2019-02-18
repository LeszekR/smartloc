package smartloc.truckPhone.dialogs;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.support.v4.app.DialogFragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import smartloc.truckPhone.R;

public class PhoneDialogFragment extends DialogFragment implements AdapterView.OnItemSelectedListener {

    Spinner spinner;
    EditText editText;
    Button button;

    Activity activity;

    String selectedCountry;

    private static final String LOG_TAG = "PHONE_DIALOG";


    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Log.d(LOG_TAG, "ON_CREATE_DIALOG()");

        activity = getActivity();

        LayoutInflater inflater = activity.getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_phone_number, null);

        spinner = view.findViewById(R.id.country_code_spinner);
        editText = view.findViewById(R.id.phone_number_edit_text);
        button = view.findViewById(R.id.phone_positive_button);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(activity, R.array.country_codes,
                android.R.layout.simple_spinner_item);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        selectedCountry = adapter.getItem(0).toString();
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(this);

        button.setEnabled(false);
        button.setTextColor(getResources().getColor(android.R.color.darker_gray));

        button.setOnClickListener(v -> {
            dismiss();
            Log.d(LOG_TAG, "WCIŚNIĘTO PRZYCISK");
            Log.d(LOG_TAG, selectedCountry);
        });

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isPhoneInvalid()) {
                    button.setEnabled(false);
                    button.setTextColor(getResources().getColor(android.R.color.darker_gray));
                }
                else {
                    button.setEnabled(true);
                    button.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        builder.setTitle(getResources().getString(R.string.phone_number_title));
        builder.setView(view);

        return builder.create();
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

        selectedCountry = parent.getItemAtPosition(position).toString();
        Log.d(LOG_TAG, selectedCountry);
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        selectedCountry = parent.getItemAtPosition(0).toString();
        Log.d(LOG_TAG, selectedCountry);
    }

    private boolean isPhoneInvalid() {
        return editText.getText().toString().length() < 9;
    }
}
