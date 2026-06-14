package com.dam.t3_googlemaps.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dam.t3_googlemaps.MainActivity;
import com.dam.t3_googlemaps.R;
import com.dam.t3_googlemaps.dao.LocationDao;
import com.dam.t3_googlemaps.dao.UserDao;
import com.dam.t3_googlemaps.model.Location;
import com.dam.t3_googlemaps.model.User;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class HomeActivity extends AppCompatActivity implements OnMapReadyCallback {

    private UserDao userDao;
    private LocationDao locationDao;
    private GoogleMap mMap;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private String globalCurrentRole;
    private String globalCurrentUID;
    private final HashMap<String, Float> dateColorMap = new HashMap<>();
    private final HashMap<String, Float> userColorMap = new HashMap<>();
    TextView tvUserName, tvUserEmail;
    Button btnEditar, btnUserManagement, btnLogOut, btnAccessLogs;
    SwitchCompat swMapOrList;
    ListView listViewLocations;
    View mapContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        userDao = new UserDao(this);
        locationDao = new LocationDao(this);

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
        btnAccessLogs = findViewById(R.id.btn_access_logs);

        tvUserName = findViewById(R.id.tv_userName);
        tvUserEmail = findViewById(R.id.tv_userEmail);

        swMapOrList = findViewById(R.id.sw_mapOrList);
        listViewLocations = findViewById(R.id.listView_locations);
        mapContainer = findViewById(R.id.map);

        SharedPreferences preferences = getSharedPreferences("SessionApp", MODE_PRIVATE);
        globalCurrentRole = preferences.getString("current_role", "");
        globalCurrentUID = preferences.getString("current_UID", "");

        getUser(globalCurrentUID);
        buttonUserFunctions();

        if (globalCurrentRole.equals("ADMIN")) {
            btnUserManagement.setVisibility(View.VISIBLE);
            btnAccessLogs.setVisibility(View.VISIBLE);
            buttonAdminFunctions();
        }else {
            btnUserManagement.setVisibility(View.GONE);
            btnAccessLogs.setVisibility(View.GONE);
        }
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        swMapOrList.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                mapContainer.setVisibility(View.GONE);
                listViewLocations.setVisibility(View.VISIBLE);

                loadLocationsToList();

            } else {
                mapContainer.setVisibility(View.VISIBLE);
                listViewLocations.setVisibility(View.GONE);

                loadMarkersToMap();
            }
        });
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

        btnAccessLogs.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListActivity.class);
            intent.putExtra("list_type", "LOGS");
            startActivity(intent);
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);

        loadMarkersToMap();

        if (globalCurrentRole.equals("EMPLOYEE")) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                mMap.setMyLocationEnabled(true);
                mMap.setOnMapClickListener(this::showSaveLocationDialog);
            } else {
                androidx.core.app.ActivityCompat.requestPermissions(
                        this,
                        new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION},
                        LOCATION_PERMISSION_REQUEST_CODE
                );
            }
        }else{
            Toast.makeText(this, "Sos el admin", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {

            if (grantResults.length > 0
                    && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {

                if (androidx.core.content.ContextCompat.checkSelfPermission(
                        this,
                        android.Manifest.permission.ACCESS_FINE_LOCATION
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED) {

                    mMap.setMyLocationEnabled(true);
                }

            } else {
                Toast.makeText(
                        this,
                        "Se necesita permiso de ubicación para usar el mapa.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private void showSaveLocationDialog(LatLng latLng) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Guardar Ubicación");

        View viewInflated = android.view.LayoutInflater.from(this)
                .inflate(R.layout.dialog_save_location, null);

        EditText inputSiteName = viewInflated.findViewById(R.id.inputSiteName);

        builder.setView(viewInflated);
        builder.setPositiveButton("Guardar", (dialog, which) -> {

            String siteName = inputSiteName.getText().toString().trim();
            if (siteName.isEmpty()) {
                siteName = "Punto sin nombre";
            }
            saveLocationToDatabase(latLng, siteName);
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void saveLocationToDatabase(LatLng latLng, String siteName) {

        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        String country = "Desconocido";
        String city = "Desconocido";

        try {
            java.util.List<Address> addresses =
                    geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);

            if (addresses != null && !addresses.isEmpty()) {

                Address address = addresses.get(0);

                country = address.getCountryName() != null
                        ? address.getCountryName()
                        : "Desconocido";

                if (address.getLocality() != null) {
                    city = address.getLocality(); // Ciudad
                } else if (address.getSubAdminArea() != null) {
                    city = address.getSubAdminArea(); // Departamento
                } else if (address.getAdminArea() != null) {
                    city = address.getAdminArea(); // Provincia
                } else {
                    city = "Desconocido";
                }
            }

        } catch (java.io.IOException e) {
            Log.d("Error_Test_Home", e.toString());
        }

        String uidUsuarioActual = globalCurrentUID;

        Location nuevaUbicacion =
                new com.dam.t3_googlemaps.model.Location(
                        java.util.UUID.randomUUID().toString(),
                        uidUsuarioActual,
                        latLng.latitude,
                        latLng.longitude,
                        siteName,
                        country,
                        city,
                        java.time.LocalDate.now(),
                        java.time.LocalTime.now()
                );

        long result = locationDao.insertLocation(nuevaUbicacion);

        if (result > 0) {
            Toast.makeText(this,"Ubicación guardada con éxito",Toast.LENGTH_SHORT).show();

            loadMarkersToMap();
        } else {
            Toast.makeText(this,"Error al guardar en la base de datos",Toast.LENGTH_SHORT).show();
        }
    }

    private void loadMarkersToMap() {
        if (mMap != null) {
            mMap.clear();
        }

        List<Location> pointsToList;
        Random random = new Random();

        if (globalCurrentRole.equals("ADMIN")) {
            pointsToList = locationDao.getAllLocations();
        } else {
            pointsToList = locationDao.getLocationsByUser(globalCurrentUID);
        }

        for (Location loc : pointsToList) {

            float hueColor;
            LatLng position = new LatLng(
                    loc.getLatitude(),
                    loc.getLongitude()
            );

            if (globalCurrentRole.equals("ADMIN")) {

                String uid = loc.getUser_uid();

                if (!userColorMap.containsKey(uid)) {
                    userColorMap.put(uid, random.nextFloat() * 360);
                }

                Float colorObj = userColorMap.get(uid);
                hueColor = (colorObj != null)
                        ? colorObj
                        : BitmapDescriptorFactory.HUE_RED;

                User owner = userDao.getUserByUID(uid);

                String ownerName = (owner != null)
                        ? owner.getName()
                        : "Usuario Desconocido";

                mMap.addMarker(
                        new MarkerOptions()
                                .position(position)
                                .title(ownerName)
                                .snippet(loc.getCity() + " - " + loc.getCountry())
                                .icon(BitmapDescriptorFactory.defaultMarker(hueColor))
                );

            } else {
                String dateString = loc.getVisit_date().toString();

                if (!dateColorMap.containsKey(dateString)) {
                    dateColorMap.put(dateString, random.nextFloat() * 360);
                }

                Float colorObj = dateColorMap.get(dateString);
                hueColor = (colorObj != null)
                        ? colorObj
                        : BitmapDescriptorFactory.HUE_RED;

                mMap.addMarker(
                        new MarkerOptions()
                                .position(position)
                                .title(loc.getName())
                                .snippet(loc.getCity() + " - " + loc.getCountry())
                                .icon(BitmapDescriptorFactory.defaultMarker(hueColor))
                );
            }
        }
    }

    private void loadLocationsToList() {
        List<Location> pointsToList;

        if (globalCurrentRole.equals("ADMIN")) {
            pointsToList = locationDao.getAllLocations();
        } else {
            pointsToList = locationDao.getLocationsByUser(globalCurrentUID);
        }

        List<Map<String, String>> dataList = new ArrayList<>();

        for (Location loc : pointsToList) {
            Map<String, String> itemMap = new HashMap<>();

            String fecha = loc.getVisit_date().toString();
            String hora = loc.getVisit_time().toString().substring(0, 8);

            if (globalCurrentRole.equals("ADMIN")) {

                User owner = userDao.getUserByUID(loc.getUser_uid());
                String ownerName = (owner != null)
                        ? owner.getName()
                        : "Usuario Desconocido";

                itemMap.put("titulo", ownerName + "  |  " + loc.getName());
                itemMap.put("subtitulo", fecha + "  |  " + hora);

                itemMap.put("lat", String.valueOf(loc.getLatitude()));
                itemMap.put("lng", String.valueOf(loc.getLongitude()));

            } else {
                itemMap.put("titulo", loc.getName());
                itemMap.put("subtitulo", fecha + "  |  " + hora);

                itemMap.put("lat", String.valueOf(loc.getLatitude()));
                itemMap.put("lng", String.valueOf(loc.getLongitude()));
            }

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
        listViewLocations.setAdapter(simpleAdapter);

        listViewLocations.setOnItemClickListener((parent, view, position, id) -> {

            Map<String, String> itemSeleccionado = dataList.get(position);

            double lat = Double.parseDouble(Objects.requireNonNull(itemSeleccionado.get("lat")));
            double lng = Double.parseDouble(Objects.requireNonNull(itemSeleccionado.get("lng")));

            swMapOrList.setChecked(false);

            LatLng destino = new LatLng(lat, lng);

            if (mMap != null) {
                mMap.animateCamera(
                        com.google.android.gms.maps.CameraUpdateFactory
                                .newLatLngZoom(destino, 15f)
                );
            }
        });
    }
}