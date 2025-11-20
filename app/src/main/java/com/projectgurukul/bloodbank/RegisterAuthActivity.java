
package com.projectgurukul.bloodbank;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

// Creating a class for RegisterAuthActivity
public class RegisterAuthActivity extends AppCompatActivity {

    // Declaring all the required variables
    com.google.android.material.textfield.TextInputEditText fName,lName,email,pass;
    AppCompatButton nextToAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_auth);

        // Initializing all the variables
        initializeComponents();
    }

    private void initializeComponents() {

        // Initializing all the variables
        fName = findViewById(R.id.fNameInput);
        lName = findViewById(R.id.lNameInput);
        email = findViewById(R.id.emailInput);
        pass = findViewById(R.id.passInput);
        nextToAuth = findViewById(R.id.nextButtonI);
    }

    public void nextRegisterPage(View view) {

        // Getting the values from the input fields
        String f_name,l_name,emailText,passText;
        f_name = fName.getText().toString();
        l_name = lName.getText().toString();
        emailText = email.getText().toString().toLowerCase();
        passText = pass.getText().toString();

        // Checking if the input fields are empty or not
        if(f_name.isEmpty()){
            fName.setError("Fill this field.");
        }
        if(emailText.isEmpty()){
            email.setError("Fill this field.");
        }
        if (l_name.isEmpty()){
            lName.setError("Fill this field.");
        }
        if(passText.isEmpty()){
            pass.setError("Fill this field.");
        }

        // If all the fields are filled, then register the user
        if(! f_name.isEmpty() && ! l_name.isEmpty() && ! emailText.isEmpty() && ! passText.isEmpty()){
            RegisterUser(f_name,l_name,emailText,passText);
        }

    }

    // Registering the user using FirebaseAuth
    private void RegisterUser(String f_name, String l_name, String emailText, String passText) {
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(emailText,passText)
                .addOnCompleteListener(task -> {
                    if(task.isSuccessful()){

                        // If the user is registered successfully, then add the user to the database
                        addToDatabase(task.getResult().getUser().getUid(),f_name,l_name,emailText);
                    }else {
                        Toast.makeText(RegisterAuthActivity.this, task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Adding the user to the database
    private void addToDatabase(String uid, String f_name, String l_name, String emailText) {
        HashMap<String,String>values = new HashMap<>();
        values.put("FName",f_name);
        values.put("LName",l_name);
        values.put("Email",emailText);
        values.put("UID",uid);
        values.put("Step","1");
        values.put("Visible","False");
        values.put("RequestBlood","False");
        values.put("State","None");
        values.put("District","None");
        values.put("Tehsil","None");
        values.put("Village","None");
        values.put("Mobile","None");
        values.put("BloodGroup","None");

        // Adding the user to the database
        FirebaseDatabase.getInstance().getReference("Donors")
                .child(uid).setValue(values).addOnCompleteListener(task -> {
                    if(task.isSuccessful()){
                        startActivity(new Intent(RegisterAuthActivity.this, RegisterAddressActivity.class));
                    }
                });


    }
}