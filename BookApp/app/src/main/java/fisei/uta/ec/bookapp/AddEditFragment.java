package fisei.uta.ec.bookapp;

import android.content.ContentValues;
import android.content.Context;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;

import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.Fragment;
import androidx.loader.app.LoaderManager;


import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import fisei.uta.ec.bookapp.data.DatabaseDescription;

public class AddEditFragment extends Fragment implements LoaderManager.LoaderCallbacks<Cursor> {

    public interface AddEditFragmentListener{
        void onAddEditComplete(Uri contactUri);
    }

    private static final int CONTACT_LOADER = 0;
    private AddEditFragmentListener listener;
    private Uri contactUri;
    private boolean addingNewContact = true;

    private TextInputLayout nameTextInputLayout;
    private TextInputLayout phoneTextInputLayout;
    private TextInputLayout emailTextInputLayout;
    private TextInputLayout streetTextInputLayout;
    private TextInputLayout cityTextInputLayout;
    private TextInputLayout stateTextInputLayout;
    private TextInputLayout zipTextInputLayout;
    private FloatingActionButton saveContactFAB;

    private CoordinatorLayout coordinatorLayout;

    private String originalName = "", originalPhone = "", originalEmail = "";


    @Override
    public void onAttach(Context context){
        super.onAttach(context);
        listener = (AddEditFragmentListener) context;
    }

    @Override
    public void onDetach(){
        super.onDetach();
        listener = null;
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ){

        super.onCreateView(inflater, container, savedInstanceState);
        setHasOptionsMenu(true);

        View view = inflater.inflate(R.layout.fragment_add_edit, container, false);
        coordinatorLayout = view.findViewById(R.id.coordinator_layout);


        nameTextInputLayout = (TextInputLayout) view. findViewById(R.id.nameTextInputLayout);

        nameTextInputLayout. getEditText().addTextChangedListener(nameChangedListener);

        phoneTextInputLayout = (TextInputLayout) view.findViewById(R.id.phoneTextInputLayout);

        emailTextInputLayout = (TextInputLayout) view.findViewById(R.id.emailTextInputLayout);

        streetTextInputLayout = (TextInputLayout) view.findViewById(R.id.streetTextInputLayout);

        cityTextInputLayout = (TextInputLayout) view.findViewById(R.id.cityTextInputLayout);

        stateTextInputLayout = (TextInputLayout) view.findViewById(R.id.stateTextInputLayout);

        zipTextInputLayout = (TextInputLayout) view.findViewById(R.id.zipTextInputLayout);


        saveContactFAB = (FloatingActionButton) view.findViewById(R.id.saveFloatingActionButton);
        saveContactFAB.setOnClickListener(saveContactButtonClicked);
        updateSaveButtonFAB();

        Bundle arguments = getArguments();

        if (arguments != null){
            addingNewContact = false;
            contactUri = arguments.getParcelable(MainActivity.CONTACT_URI);

        }

        if (contactUri != null)
            LoaderManager.getInstance(this).initLoader(CONTACT_LOADER, null, this);
        return  view;
    }

    private final TextWatcher nameChangedListener = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            updateSaveButtonFAB();
        }

        @Override
        public void afterTextChanged(Editable s) {

        }
    };


    private void updateSaveButtonFAB(){
        String input = nameTextInputLayout.getEditText().getText().toString();

        if (input.trim().length() != 0)
            saveContactFAB.show();
        else
            saveContactFAB.hide();
    }

    private final View.OnClickListener saveContactButtonClicked =
            new View.OnClickListener(){
        @Override
                public void onClick(View v){
            ((InputMethodManager) getActivity().getSystemService(
                    Context.INPUT_METHOD_SERVICE
            )).hideSoftInputFromWindow(
                    getView().getWindowToken(), 0
            );
            saveContact();
        }
    };

    private void saveContact(){

        String name = nameTextInputLayout.getEditText().getText().toString().trim();
        String email = emailTextInputLayout.getEditText().getText().toString().trim();
        String originalPhone = phoneTextInputLayout.getEditText().getText().toString();
        String zip = zipTextInputLayout.getEditText().getText().toString().trim();


        String phone = originalPhone.replaceAll("[\\s-]", "");

        nameTextInputLayout.setError(null);
        phoneTextInputLayout.setError(null);
        emailTextInputLayout.setError(null);
        zipTextInputLayout.setError(null);

        if (name.isEmpty()) {
            nameTextInputLayout.setError("El nombre es obligatorio");
            return;
        }

        if (!email.isEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailTextInputLayout.setError("Email inválido");
            return;
        }
        if (!phone.matches("\\d{10}")) {
            phoneTextInputLayout.setError("Deben ser  10 dígitos");
            return;
        }
        if (!zip.matches("\\d{5}")) {
            zipTextInputLayout.setError("Deben ser exactamente 5 dígitos");
            return;
        }

        ContentValues contentValues =  new ContentValues();
        contentValues.put(DatabaseDescription.Contact.COLUMN_NAME,
                nameTextInputLayout.getEditText().getText().toString());

        contentValues.put(DatabaseDescription.Contact.COLUMN_PHONE,
                phoneTextInputLayout.getEditText().getText().toString());

        contentValues.put(DatabaseDescription.Contact.COLUMN_EMAIL,
                emailTextInputLayout.getEditText().getText().toString());

        contentValues.put(DatabaseDescription.Contact.COLUMN_STREET,
                streetTextInputLayout.getEditText().getText().toString());

        contentValues.put(DatabaseDescription.Contact.COLUMN_CITY,
                cityTextInputLayout.getEditText().getText().toString());

        contentValues.put(DatabaseDescription.Contact.COLUMN_STATE,
                stateTextInputLayout.getEditText().getText().toString());

        contentValues.put(DatabaseDescription.Contact.COLUMN_ZIP,
                zipTextInputLayout.getEditText().getText().toString());

        if (addingNewContact){
            Uri newContactUri = getActivity().getContentResolver().insert(
                    DatabaseDescription.Contact.CONTENT_URI, contentValues
            );

            if(newContactUri != null){

                Snackbar.make(coordinatorLayout, R.string.contact_added, Snackbar.LENGTH_LONG).show();
                listener.onAddEditComplete(newContactUri);
            }
            else {
                Snackbar.make(coordinatorLayout, R.string.contact_not_added, Snackbar.LENGTH_LONG).show();
            }
        }
        else {
            int updateRows = getActivity().getContentResolver().update(
                    contactUri, contentValues, null, null
            );
            if (updateRows >0){
                listener.onAddEditComplete(contactUri);
                Snackbar.make(coordinatorLayout,
                        R.string.contact_updated, Snackbar.LENGTH_LONG).show();
            }
            else{
                Snackbar.make(coordinatorLayout,
                        R.string.contact_not_updated, Snackbar.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public Loader<Cursor> onCreateLoader(int id, Bundle args){
        switch (id){
            case CONTACT_LOADER:
                return  new CursorLoader(getActivity(), contactUri, null, null, null, null);
            default:
                return null;
        }
    }

    @Override
    public void onLoadFinished(Loader<Cursor> loader, Cursor data) {

        int nameIndex = 0;
        int phoneIndex = 0;
        if (data != null && data.moveToFirst()) {

            nameIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_NAME);
            phoneIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_PHONE);
            int emailIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_EMAIL);
            int streetIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_STREET);
            int cityIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_CITY);
            int stateIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_STATE);
            int zipIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_ZIP);

            nameTextInputLayout.getEditText().setText(
                    data.getString(nameIndex)
            );
            phoneTextInputLayout.getEditText().setText(
                    data.getString(phoneIndex)
            );
            emailTextInputLayout.getEditText().setText(
                    data.getString(emailIndex)
            );
            streetTextInputLayout.getEditText().setText(
                    data.getString(streetIndex)
            );
            cityTextInputLayout.getEditText().setText(
                    data.getString(cityIndex)
            );
            stateTextInputLayout.getEditText().setText(
                    data.getString(stateIndex)
            );
            zipTextInputLayout.getEditText().setText(
                    data.getString(zipIndex)
            );

            updateSaveButtonFAB();
        }
        originalName = data.getString(nameIndex);
        originalPhone = data.getString(phoneIndex);
        originalEmail = data.getString(phoneIndex);

    }
    //metodo para cambios
    private boolean hasUnsavedChanges() {
        return !nameTextInputLayout.getEditText().getText().toString().trim().equals(originalName) ||
                !phoneTextInputLayout.getEditText().getText().toString().trim().equals(originalPhone) ||
                !emailTextInputLayout.getEditText().getText().toString().trim().equals(originalEmail);

    }

    @Override
    public void onLoaderReset(Loader<Cursor> loader){}


}
