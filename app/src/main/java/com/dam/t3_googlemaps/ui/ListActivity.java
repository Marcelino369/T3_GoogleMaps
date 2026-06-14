package com.dam.t3_googlemaps.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dam.t3_googlemaps.R;
import com.dam.t3_googlemaps.dao.AccessLogDao;
import com.dam.t3_googlemaps.dao.UserDao;
import com.dam.t3_googlemaps.model.AccessLog;
import com.dam.t3_googlemaps.model.Status;
import com.dam.t3_googlemaps.model.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ListActivity extends AppCompatActivity {

    private UserDao userDao;
    private AccessLogDao accessLogDao;
    ListView listView;
    Button btnGoBack;
    TextView tvHeadline, tvSubheadline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        userDao = new UserDao(this);
        accessLogDao = new AccessLogDao(this);

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvHeadline = findViewById(R.id.tv_headline);
        tvSubheadline = findViewById(R.id.tv_subheadline);
        listView = findViewById(R.id.listView);

        Intent intent = getIntent();
        String listType = intent.getStringExtra("list_type");

        if (listType.equals("USERS")) {
            tvHeadline.setText("Gestión de Empleados");
            tvSubheadline.setText("Gestiona y administra los usuarios registrados");
            employeeList();

        }else if (listType.equals("LOGS")) {
            tvHeadline.setText("Historial de Accesos");
            tvSubheadline.setText("Visualiza el historial de accesos realizados");
            accessLogsList();
        }

        btnGoBack = findViewById(R.id.btn_goBack);

        btnGoBack.setOnClickListener(v -> {
            finish();
        });
    }

    public void employeeList(){
        List<User> empleados = userDao.getAllEmployees();

        List<Map<String, String>> dataList = new ArrayList<>();

        for (User user : empleados) {
            Map<String, String> itemMap = new HashMap<>();

            itemMap.put("titulo", "Nombre: " + user.getName());
            itemMap.put("subtitulo", user.getEmail() + "  |  Estado: " + user.getStatus().name());

            itemMap.put("uid", user.getUID());
            itemMap.put("status", user.getStatus().name());

            dataList.add(itemMap);
        }

        String[] claves = {"titulo", "subtitulo"};

        int[] idText = {android.R.id.text1, android.R.id.text2};

        SimpleAdapter simpleAdapter = new SimpleAdapter(
                this,
                dataList,
                android.R.layout.simple_list_item_2,
                claves,
                idText
        );

        listView.setAdapter(simpleAdapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Map<String, String> itemSeleccionado = dataList.get(position);

            String uid = itemSeleccionado.get("uid");
            String statusActual = itemSeleccionado.get("status");

            assert statusActual != null;
            String titulo = statusActual.equals("ACTIVE") ? "Bloquear Usuario" : "Desbloquear Usuario";
            String mensaje = statusActual.equals("ACTIVE") ? "¿Estás seguro de bloquear a este usuario?" : "¿Deseas desbloquear a este usuario?";

            Status newStatus = statusActual.equals("ACTIVE") ? Status.INACTIVE : Status.ACTIVE;

            new AlertDialog.Builder(this)
                    .setTitle(titulo)
                    .setMessage(mensaje)
                    .setPositiveButton("Si", (dialog, which) -> {
                        userDao.updateStatus(uid, newStatus);
                        Toast.makeText(this, "Estado actualizado", Toast.LENGTH_SHORT).show();
                        recreate();
                    })
                    .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    public void accessLogsList(){
        ArrayAdapter<AccessLog> arrayAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                accessLogDao.getAllAccessLogs());

        listView.setAdapter(arrayAdapter);
    }
}
