package com.example.greendoorz;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class RegisterStep1Activity extends AppCompatActivity {

    private EditText etFirstName, etLastName, etEmail, etMobile;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_step1);

        dbHelper = new DatabaseHelper(this);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);
        MaterialButton btnNextStep1 = findViewById(R.id.btnNextStep1);
        TextView tvGoToLogin = findViewById(R.id.tvGoToLogin);

        btnNextStep1.setOnClickListener(v -> validateAndProceed());

        tvGoToLogin.setOnClickListener(v -> {
            // If you have a LoginActivity, launch it here instead:
            // startActivity(new Intent(this, LoginActivity.class));
            Toast.makeText(this, "Returning to Log In", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void validateAndProceed() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();

        if (TextUtils.isEmpty(firstName)) {
            etFirstName.setError("First name is required");
            etFirstName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(lastName)) {
            etLastName.setError("Last name is required");
            etLastName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }
        if (dbHelper.isEmailTaken(email)) {
            etEmail.setError("This email is already registered");
            etEmail.requestFocus();
            return;
        }

        String digitsOnly = mobile.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 10) {
            etMobile.setError("Enter a valid mobile number (at least 10 digits)");
            etMobile.requestFocus();
            return;
        }

        Intent intent = new Intent(this, RegisterStep2Activity.class);
        intent.putExtra("firstName", firstName);
        intent.putExtra("lastName", lastName);
        intent.putExtra("email", email);
        intent.putExtra("mobile", mobile);
        startActivity(intent);
    }
}