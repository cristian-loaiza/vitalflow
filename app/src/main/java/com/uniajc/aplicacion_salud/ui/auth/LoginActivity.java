package com.uniajc.aplicacion_salud.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.uniajc.aplicacion_salud.R;
import com.uniajc.aplicacion_salud.data.db.UsuarioDao;
import com.uniajc.aplicacion_salud.ui.menu.MainMenuActivity;
import com.uniajc.aplicacion_salud.util.DialogHelper;
import com.uniajc.aplicacion_salud.util.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUser;
    private TextInputEditText etPassword;
    private UsuarioDao usuarioDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        View header = findViewById(R.id.loginHeader);
        int headerTop = header.getPaddingTop();
        View root = findViewById(R.id.loginRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            header.setPadding(header.getPaddingLeft(), headerTop + bars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });

        usuarioDao = new UsuarioDao(this);
        etUser = findViewById(R.id.etLoginUser);
        etPassword = findViewById(R.id.etLoginPassword);
        MaterialButton btnConectar = findViewById(R.id.btnConectar);
        MaterialButton btnSalir = findViewById(R.id.btnSalir);
        TextView btnLanguage = findViewById(R.id.btnLoginLanguage);

        btnConectar.setOnClickListener(v -> intentarIngreso());
        btnSalir.setOnClickListener(v -> confirmarSalida());
        btnLanguage.setOnClickListener(v -> DialogHelper.showLanguageSelector(this));

        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                intentarIngreso();
                return true;
            }
            return false;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmarSalida();
            }
        });
    }

    private void intentarIngreso() {
        String login = etUser.getText() != null ? etUser.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (login.isEmpty() || password.isEmpty()) {
            DialogHelper.showWarning(this, getString(R.string.login_err_empty));
            return;
        }

        UsuarioDao.AuthResult result = usuarioDao.autenticar(login, password);
        switch (result.status) {
            case SUCCESS:
                SessionManager.setCurrentUser(result.usuario);
                Intent intent = new Intent(this, MainMenuActivity.class);
                startActivity(intent);
                finish();
                break;
            case INACTIVE_USER:
                DialogHelper.showWarning(this, getString(R.string.login_err_inactive));
                break;
            case INVALID_CREDENTIALS:
            default:
                DialogHelper.showError(this, getString(R.string.login_err_invalid));
                break;
        }
    }

    private void confirmarSalida() {
        DialogHelper.showConfirm(
                this,
                getString(R.string.login_exit_title),
                getString(R.string.login_exit_msg),
                this::finishAffinity
        );
    }
}
