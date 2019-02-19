package smartloc.truckPhone.dialogs;

import android.app.Dialog;
import android.support.v4.app.DialogFragment;
import android.util.Log;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

public class PhoneDialogFragment extends DialogFragment implements AdapterView.OnItemSelectedListener {

    private static final String LOG_TAG = "PHONE_DIALOG";
    private static String PHONE_NUMBER = "";
    private static int COUNTRY_INDEX = -1;

    Spinner spinner;
    EditText editText;
    Button button;

    @Override
    public void onDestroyView() {
        Log.d(LOG_TAG, "ON_DESTROY_VIEW()");

        Dialog dialog = getDialog();

        if (dialog != null && getRetainInstance())
            dialog.setDismissMessage(null);

        super.onDestroyView();
    }
}

/*
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        View view =  inflater.inflate(R.layout.dialog_phone_number, container, false);

        spinner = view.findViewById(R.id.country_code_spinner);
        editText = view.findViewById(R.id.phone_number_edit_text);
        button = view.findViewById(R.id.phone_positive_button);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getActivity(), R.array.country_codes,
                android.R.layout.simple_spinner_item);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(this);

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                PHONE_NUMBER = editText.getText().toString();
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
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

    }


    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {

    }

    private boolean isPhoneInvalid() {
        return editText.getText().toString().length() < 9;
    }
}*/
