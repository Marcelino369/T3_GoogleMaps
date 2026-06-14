package com.dam.t3_googlemaps.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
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

public class RegisterActivity extends AppCompatActivity {
    private UserDao userDao;
    EditText etName,etEmail, etPassword, etConfirmPass;
    Button btnRegister, btnGoBack;
    TextView headline, subheadline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        userDao = new UserDao(this);

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        headline = findViewById(R.id.tv_headline);
        subheadline = findViewById(R.id.tv_subheadline);

        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPass = findViewById(R.id.et_confirmPassword);

        btnRegister = findViewById(R.id.btn_register);
        btnGoBack = findViewById(R.id.btn_goBack);

        Intent intent = getIntent();
        boolean isEditMode = intent.getBooleanExtra("edit_mode", false);

        if (isEditMode){
            updateUser();
            goBackHome();
        }else {
            goBackLogin();
            registerUser();
        }
    }
    public void goBackLogin(){
        btnGoBack.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
    public void goBackHome(){
        btnGoBack.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
            finish();
        });
    }
    public void registerUser(){
        btnRegister.setOnClickListener(v -> {
            String _name = etName.getText().toString();
            String _email = etEmail.getText().toString();
            String _password = etPassword.getText().toString();
            String _confirmPass = etConfirmPass.getText().toString();

            if (_name.isEmpty() || _email.isEmpty() || _password.isEmpty() || _confirmPass.isEmpty()){
                Toast.makeText(this, "Complete todos los Campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!_password.equals(_confirmPass)){
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }

            User user = new User(_name, _email, _password);

            long result = userDao.createUser(user);

            if (result <= 0) {
                Toast.makeText(this, "No se pudo completar el registro. Inténtalo de nuevo", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "¡Registro exitoso! Ya puedes iniciar sesión", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
                finish();
            }

        });
    }

    public void updateUser(){
        SharedPreferences preferences = getSharedPreferences("SessionApp", MODE_PRIVATE);
        String currentUID = preferences.getString("current_UID", "");

        User user = userDao.getUserByUID(currentUID);
        headline.setText("Editar perfil");
        subheadline.setText("Actualiza tu información personal");

        etName.setText(String.format(Locale.getDefault(), "%s", user.getName()));
        etEmail.setText(String.format(Locale.getDefault(), "%s", user.getEmail()));
        etPassword.setText("");
        etConfirmPass.setText("");

        btnRegister.setText("Actualizar");

        btnRegister.setOnClickListener(v -> {
            String _name = etName.getText().toString();
            String _email = etEmail.getText().toString();
            String _password = etPassword.getText().toString();
            String _confirmPass = etConfirmPass.getText().toString();

            if (_name.isEmpty() || _email.isEmpty() || _password.isEmpty() || _confirmPass.isEmpty()){
                Toast.makeText(this, "Complete todos los Campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!_password.equals(_confirmPass)){
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }

            int result = userDao.updateUser(currentUID, _name, _email, _password);

            if (result <= 0) {
                Toast.makeText(this, "No se pudieron guardar los cambios. Inténtalo de nuevo", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Datos actualizados correctamente", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, HomeActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}