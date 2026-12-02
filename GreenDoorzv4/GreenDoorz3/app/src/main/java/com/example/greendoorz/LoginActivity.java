package com.example.greendoorz;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etLoginIdentifier;
    private EditText etLoginPassword;
    private Button btnLogin;
    private TextView tvGoToRegister;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);

        etLoginIdentifier = findViewById(R.id.etLoginIdentifier);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterStep1Activity.class);
            startActivity(intent);
        });
    }

    private void attemptLogin() {
        String identifier = etLoginIdentifier.getText().toString().trim();
        String password = etLoginPassword.getText().toString();

        if (TextUtils.isEmpty(identifier)) {
            etLoginIdentifier.setError("Enter your username or email");
            etLoginIdentifier.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etLoginPassword.setError("Enter your password");
            etLoginPassword.requestFocus();
            return;
        }

        if (authenticateUser(identifier, password)) {
            Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("logged_in_user", identifier);
            startActivity(intent);
            finish();
        } else {
            etLoginPassword.setError("Invalid credentials");
            Toast.makeText(this, "Invalid username/email or password", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean authenticateUser(String identifier, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT " + DatabaseHelper.COL_FIRST_NAME + " FROM " + DatabaseHelper.TABLE_USERS
                + " WHERE (" + DatabaseHelper.COL_USERNAME + " = ? OR " + DatabaseHelper.COL_EMAIL + " = ?)"
                + " AND " + DatabaseHelper.COL_PASSWORD + " = ? LIMIT 1";

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, new String[]{identifier, identifier, password});
            return cursor != null && cursor.moveToFirst();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }
}