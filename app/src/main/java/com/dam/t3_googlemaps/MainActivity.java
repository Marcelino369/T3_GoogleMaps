package com.dam.t3_googlemaps;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dam.t3_googlemaps.dao.AccessLogDao;
import com.dam.t3_googlemaps.dao.UserDao;
import com.dam.t3_googlemaps.model.AccessLog;
import com.dam.t3_googlemaps.model.Role;
import com.dam.t3_googlemaps.model.Status;
import com.dam.t3_googlemaps.model.User;
import com.dam.t3_googlemaps.ui.HomeActivity;
import com.dam.t3_googlemaps.ui.RegisterActivity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    private UserDao userDao;
    private AccessLogDao accessLogDao;

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView spString;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        userDao = new UserDao(this);
        accessLogDao = new AccessLogDao(this);

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        SharedPreferences preferences = getSharedPreferences("SessionApp", MODE_PRIVATE);
        String savedRole = preferences.getString("current_role", "");
        String savedUID = preferences.getString("current_UID", "");

        if (!savedUID.isEmpty()){
            if (savedRole.equals("ADMIN")){
                AccessLog newLog = new AccessLog(
                        UUID.randomUUID().toString(),
                        savedUID,
                        LocalDate.now(),
                        LocalTime.now()
                );
                accessLogDao.insertLog(newLog);
            }

            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);

        spString = findViewById(R.id.tv_spString);

        SpannableString spannableString = getSpannableString(this,
                getString(R.string.sub_banner), RegisterActivity.class, ",");

        spString.setText(spannableString);
        spString.setMovementMethod(LinkMovementMethod.getInstance());
        log_in();
    }

    public void log_in(){
        btnLogin.setOnClickListener(v -> {
            String _email = etEmail.getText().toString();
            String _password = etPassword.getText().toString();

            User user = userDao.login(_email, _password);

            if (user!=null){
                if (user.getStatus() == Status.INACTIVE){
                    Toast.makeText(this, "Usuario inactivo, Contacte a Paula", Toast.LENGTH_SHORT).show();
                    return;
                }

                SharedPreferences preferences = getSharedPreferences("SessionApp", MODE_PRIVATE);
                SharedPreferences.Editor editor = preferences.edit();

                editor.putString("current_UID", user.getUID());
                editor.putString("current_role", user.getRole().name());

                editor.apply();

                if (user.getRole() == Role.ADMIN){
                    AccessLog newLog = new AccessLog(
                            UUID.randomUUID().toString(),
                            user.getUID(),
                            LocalDate.now(),
                            LocalTime.now()
                    );
                    accessLogDao.insertLog(newLog);
                }

                Intent intent = new Intent(this, HomeActivity.class);;
                startActivity(intent);
                finish();

            }else {
                Toast.makeText(MainActivity.this, "Email o contraseña incorrectos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static SpannableString getSpannableString(Activity activity, String txt_link, Class<?> target, String charToSearch) {
        SpannableString spannableString = new SpannableString(txt_link);

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Intent intent = new Intent(activity, target);
                activity.startActivity(intent);
                activity.finish();
            }

            @Override
            public void updateDrawState(@androidx.annotation.NonNull TextPaint drawState){
                super.updateDrawState(drawState);
                drawState.setUnderlineText(false);
                drawState.setTypeface(Typeface.create(drawState.getTypeface(), Typeface.BOLD));
            }
        };

        int end = txt_link.length();
        int start;

        if (charToSearch.isEmpty()){
            start = 0;
        }else {
            int index = txt_link.indexOf(charToSearch);

            start = index + 2;
        }

        spannableString.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return spannableString;
    }
}