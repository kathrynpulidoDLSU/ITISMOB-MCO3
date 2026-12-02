package com.example.greendoorz;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class RegisterStep3Activity extends AppCompatActivity {

    private EditText etPasswordStep3, etRetypePassword;
    private TextView tvPasswordMatchStatus;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_step3);

        dbHelper = new DatabaseHelper(this);

        etPasswordStep3 = findViewById(R.id.etPasswordStep3);
        etRetypePassword = findViewById(R.id.etRetypePassword);
        tvPasswordMatchStatus = findViewById(R.id.tvPasswordMatchStatus);
        MaterialButton btnNextStep3 = findViewById(R.id.btnNextStep3);

        tvPasswordMatchStatus.setText("");

        TextWatcher matchWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateMatchStatus();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        };

        etPasswordStep3.addTextChangedListener(matchWatcher);
        etRetypePassword.addTextChangedListener(matchWatcher);

        btnNextStep3.setOnClickListener(v -> completeRegistration());
    }

    @SuppressLint("SetTextI18n")
    private void updateMatchStatus() {
        String pass = etPasswordStep3.getText().toString();
        String retype = etRetypePassword.getText().toString();

        if (TextUtils.isEmpty(pass) && TextUtils.isEmpty(retype)) {
            tvPasswordMatchStatus.setText("");
        } else if (pass.length() < 6) {
            tvPasswordMatchStatus.setText("Password must be at least 6 characters");
            tvPasswordMatchStatus.setTextColor(Color.parseColor("#D32F2F"));
        } else if (!pass.equals(retype)) {
            tvPasswordMatchStatus.setText("Passwords do not match");
            tvPasswordMatchStatus.setTextColor(Color.parseColor("#D32F2F"));
        } else {
            tvPasswordMatchStatus.setText("Password Matches!");
            tvPasswordMatchStatus.setTextColor(Color.parseColor("#1B8E4B"));
        }
    }

    private void completeRegistration() {
        String pass = etPasswordStep3.getText().toString();
        String retype = etRetypePassword.getText().toString();

        if (TextUtils.isEmpty(pass) || pass.length() < 6) {
            etPasswordStep3.setError("Minimum 6 characters required");
            etPasswordStep3.requestFocus();
            return;
        }
        if (!pass.equals(retype)) {
            etRetypePassword.setError("Passwords do not match");
            etRetypePassword.requestFocus();
            return;
        }

        Bundle extras = getIntent().getExtras();
        String firstName = extras != null ? extras.getString("firstName", "") : "";
        String lastName = extras != null ? extras.getString("lastName", "") : "";
        String email = extras != null ? extras.getString("email", "") : "";
        String mobile = extras != null ? extras.getString("mobile", "") : "";
        String username = extras != null ? extras.getString("username", "") : "";

        long userId = dbHelper.insertUser(firstName, lastName, email, mobile, username, pass);

        if (userId == -1) {
            Toast.makeText(this, "Registration failed. Username or email may already exist.", Toast.LENGTH_LONG).show();
            return;
        }

        // Save current session so ProfileActivity can read the active user
        SharedPreferences prefs = getSharedPreferences("greendoorz_session", MODE_PRIVATE);
        prefs.edit()
                .putLong("userId", userId)
                .putString("firstName", firstName)
                .putString("lastName", lastName)
                .putString("email", email)
                .putString("mobile", mobile)
                .putString("username", username)
                .putBoolean("isLoggedIn", true)
                .apply();

        Toast.makeText(this, "Welcome, @" + username + "!", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}