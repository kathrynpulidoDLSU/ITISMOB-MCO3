package com.example.greendoorz;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class RegisterStep2Activity extends AppCompatActivity {

    private EditText etUsernameStep2;
    private TextView tvUsernameStatus;
    private DatabaseHelper dbHelper;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_step2);

        dbHelper = new DatabaseHelper(this);

        etUsernameStep2 = findViewById(R.id.etUsernameStep2);
        tvUsernameStatus = findViewById(R.id.tvUsernameStatus);
        MaterialButton btnNextStep2 = findViewById(R.id.btnNextStep2);

        tvUsernameStatus.setText("Enter a username (min. 4 characters)");
        tvUsernameStatus.setTextColor(Color.parseColor("#666666"));

        etUsernameStep2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateUsernameStatus(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        btnNextStep2.setOnClickListener(v -> {
            String username = etUsernameStep2.getText().toString().trim();

            if (TextUtils.isEmpty(username) || username.length() < 4) {
                etUsernameStep2.setError("Username must be at least 4 characters");
                etUsernameStep2.requestFocus();
                return;
            }
            if (username.contains(" ")) {
                etUsernameStep2.setError("Username cannot contain spaces");
                etUsernameStep2.requestFocus();
                return;
            }
            if (dbHelper.isUsernameTaken(username)) {
                etUsernameStep2.setError("Username is already taken");
                etUsernameStep2.requestFocus();
                return;
            }

            Intent intent = new Intent(this, RegisterStep3Activity.class);
            if (getIntent().getExtras() != null) {
                intent.putExtras(getIntent().getExtras());
            }
            intent.putExtra("username", username);
            startActivity(intent);
        });
    }

    @SuppressLint("SetTextI18n")
    private void updateUsernameStatus(String username) {
        if (TextUtils.isEmpty(username)) {
            tvUsernameStatus.setText("Enter a username (min. 4 characters)");
            tvUsernameStatus.setTextColor(Color.parseColor("#666666"));
        } else if (username.contains(" ")) {
            tvUsernameStatus.setText("Username cannot contain spaces");
            tvUsernameStatus.setTextColor(Color.parseColor("#D32F2F"));
        } else if (username.length() < 4) {
            tvUsernameStatus.setText("At least 4 characters required");
            tvUsernameStatus.setTextColor(Color.parseColor("#D32F2F"));
        } else if (dbHelper.isUsernameTaken(username)) {
            tvUsernameStatus.setText("Username is already taken");
            tvUsernameStatus.setTextColor(Color.parseColor("#D32F2F"));
        } else {
            tvUsernameStatus.setText("Username is available!");
            tvUsernameStatus.setTextColor(Color.parseColor("#1B8E4B"));
        }
    }
}