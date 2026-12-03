package com.uniajc.aplicacion_salud.ui.menu;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.uniajc.aplicacion_salud.R;
import com.uniajc.aplicacion_salud.data.model.Usuario;
import com.uniajc.aplicacion_salud.ui.auth.LoginActivity;
import com.uniajc.aplicacion_salud.ui.grafico.GraficoActivity;
import com.uniajc.aplicacion_salud.ui.pruebas.PruebasSaludActivity;
import com.uniajc.aplicacion_salud.ui.reporte.ReporteActivity;
import com.uniajc.aplicacion_salud.ui.resultados.RegistrarResultadoActivity;
import com.uniajc.aplicacion_salud.ui.usuarios.UsuariosActivity;
import com.uniajc.aplicacion_salud.util.DialogHelper;
import com.uniajc.aplicacion_salud.util.SessionManager;

public class MainMenuActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Usuario currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            irALogin();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_menu);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        View menuScroll = findViewById(R.id.menuScroll);
        ViewCompat.setOnApplyWindowInsetsListener(menuScroll, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        configurarCabeceraUsuario(currentUser);
        configurarDrawer(currentUser);
        configurarTarjetas(currentUser);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    confirmarCerrarSesion();
                }
            }
        });
    }

    private void configurarCabeceraUsuario(Usuario user) {
        TextView tvGreeting = findViewById(R.id.tvMenuGreeting);
        TextView tvRole = findViewById(R.id.tvMenuRoleBadge);
        tvGreeting.setText(getString(R.string.menu_greeting, user.getNombreCompleto()));
        tvRole.setText(user.getPerfil());

        ImageButton btnOpenDrawer = findViewById(R.id.btnOpenDrawer);
        btnOpenDrawer.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        TextView btnLang = findViewById(R.id.btnMenuLanguage);
        btnLang.setOnClickListener(v -> DialogHelper.showLanguageSelector(this));
    }

    private void configurarDrawer(Usuario user) {
        navigationView.setNavigationItemSelectedListener(this);
        View headerView = navigationView.getHeaderView(0);
        TextView tvNavName = headerView.findViewById(R.id.tvNavUserName);
        TextView tvNavRole = headerView.findViewById(R.id.tvNavUserRole);
        tvNavName.setText(user.getNombreCompleto());
        tvNavRole.setText(user.getPerfil() + " • @" + user.getLogin());

        MenuItem adminItem = navigationView.getMenu().findItem(R.id.nav_usuarios);
        if (adminItem != null) {
            adminItem.setVisible(user.isAdmin());
        }
    }

    private void configurarTarjetas(Usuario user) {
        findViewById(R.id.cardPruebas).setOnClickListener(v ->
                startActivity(new Intent(this, PruebasSaludActivity.class)));

        findViewById(R.id.cardResultados).setOnClickListener(v ->
                startActivity(new Intent(this, RegistrarResultadoActivity.class)));

        findViewById(R.id.cardReporte).setOnClickListener(v ->
                startActivity(new Intent(this, ReporteActivity.class)));

        findViewById(R.id.cardGrafico).setOnClickListener(v ->
                startActivity(new Intent(this, GraficoActivity.class)));

        View sectionAdmin = findViewById(R.id.sectionAdmin);
        if (user.isAdmin()) {
            sectionAdmin.setVisibility(View.VISIBLE);
            findViewById(R.id.cardUsuarios).setOnClickListener(v ->
                    startActivity(new Intent(this, UsuariosActivity.class)));
        } else {
            sectionAdmin.setVisibility(View.GONE);
        }

        findViewById(R.id.btnMenuLogout).setOnClickListener(v -> confirmarCerrarSesion());
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        drawerLayout.closeDrawer(GravityCompat.START);
        int id = item.getItemId();
        if (id == R.id.nav_pruebas) {
            startActivity(new Intent(this, PruebasSaludActivity.class));
        } else if (id == R.id.nav_resultados) {
            startActivity(new Intent(this, RegistrarResultadoActivity.class));
        } else if (id == R.id.nav_reporte) {
            startActivity(new Intent(this, ReporteActivity.class));
        } else if (id == R.id.nav_grafico) {
            startActivity(new Intent(this, GraficoActivity.class));
        } else if (id == R.id.nav_usuarios) {
            if (SessionManager.isAdmin()) {
                startActivity(new Intent(this, UsuariosActivity.class));
            } else {
                DialogHelper.showWarning(this, getString(R.string.usr_no_permission));
            }
        } else if (id == R.id.nav_idioma) {
            DialogHelper.showLanguageSelector(this);
        } else if (id == R.id.nav_cerrar_sesion) {
            confirmarCerrarSesion();
        }
        return true;
    }

    private void confirmarCerrarSesion() {
        DialogHelper.showConfirm(
                this,
                getString(R.string.menu_logout_title),
                getString(R.string.menu_logout_msg),
                () -> {
                    SessionManager.clear();
                    irALogin();
                }
        );
    }

    private void irALogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
