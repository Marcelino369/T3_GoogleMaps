package com.dam.t3_googlemaps.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dam.t3_googlemaps.MainActivity;
import com.dam.t3_googlemaps.R;
import com.dam.t3_googlemaps.dao.UserDao;
import com.dam.t3_googlemaps.model.User;

import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private UserDao userDao;
    TextView tvUserName, tvUserEmail;
    Button btnEditar, btnUserManagement, btnLogOut, btnAccesLogs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        userDao = new UserDao(this);

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnEditar = findViewById(R.id.btn_editar);
        btnUserManagement = findViewById(R.id.btn_user_management);
        btnLogOut = findViewById(R.id.btn_logout);
        btnAccesLogs = findViewById(R.id.btn_access_logs);

        tvUserName = findViewById(R.id.tv_userName);
        tvUserEmail = findViewById(R.id.tv_userEmail);

        SharedPreferences preferences = getSharedPreferences("SessionApp", MODE_PRIVATE);
        String currentRole = preferences.getString("current_role", "");
        String currentUID = preferences.getString("current_UID", "");

        getUser(currentUID);
        buttonUserFunctions();

        if (currentRole.equals("ADMIN")) {
            btnUserManagement.setVisibility(View.VISIBLE);
            btnAccesLogs.setVisibility(View.VISIBLE);
            buttonAdminFunctions();
        }else {
            btnUserManagement.setVisibility(View.GONE);
            btnAccesLogs.setVisibility(View.GONE);
        }
    }

    public void getUser(String uid){
        User user = userDao.getUserByUID(uid);

        tvUserName.setText(String.format(Locale.getDefault(), "Hola, %s", user.getName()));
        tvUserEmail.setText(String.format(Locale.getDefault(), "%s", user.getEmail()));
    }

    public void buttonUserFunctions(){
        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, RegisterActivity.class);
            intent.putExtra("edit_mode", true);
            startActivity(intent);
            finish();
        });

        btnLogOut.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MainActivity.class);

            new AlertDialog.Builder(this)
                    .setTitle("Cerrar sesión")
                    .setMessage("¿Estás seguro de que deseas cerrar sesión?")
                    .setPositiveButton("Si", (dialog, which) -> {
                        SharedPreferences pref = getSharedPreferences("SessionApp", MODE_PRIVATE);
                        SharedPreferences.Editor editor = pref.edit();

                        editor.clear();
                        editor.apply();

                        startActivity(intent);
                        finish();
                        recreate();
                    })
                    .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    public void buttonAdminFunctions(){
        btnUserManagement.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListActivity.class);
            intent.putExtra("list_type", "USERS");
            startActivity(intent);
        });

        btnAccesLogs.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListActivity.class);
            intent.putExtra("list_type", "LOGS");
            startActivity(intent);
        });
    }
}