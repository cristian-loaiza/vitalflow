package com.uniajc.aplicacion_salud.ui.usuarios;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.uniajc.aplicacion_salud.R;
import com.uniajc.aplicacion_salud.data.db.UsuarioDao;
import com.uniajc.aplicacion_salud.data.model.Usuario;
import com.uniajc.aplicacion_salud.util.DialogHelper;
import com.uniajc.aplicacion_salud.util.SessionManager;

import java.util.List;

public class UsuariosActivity extends AppCompatActivity implements UsuariosAdapter.OnUsuarioActionListener {

    private TextInputEditText etLogin;
    private TextInputEditText etNombre;
    private TextInputEditText etPassword;
    private TextInputLayout tilPassword;
    private AutoCompleteTextView actvPerfil;
    private AutoCompleteTextView actvEstado;
    private MaterialButton btnGuardar;
    private TextView tvListTitle;

    private UsuarioDao usuarioDao;
    private UsuariosAdapter adapter;
    private String editingLogin = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionManager.isAdmin()) {
            DialogHelper.showMessage(this, getString(R.string.dialog_title_warning),
                    getString(R.string.usr_no_permission), this::finish);
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_usuarios);

        View header = findViewById(R.id.usuariosHeader);
        int headerTop = header.getPaddingTop();
        View root = findViewById(R.id.usuariosRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            header.setPadding(header.getPaddingLeft(), headerTop + bars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });

        usuarioDao = new UsuarioDao(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        etLogin = findViewById(R.id.etUsrLogin);
        etNombre = findViewById(R.id.etUsrNombre);
        etPassword = findViewById(R.id.etUsrPassword);
        tilPassword = findViewById(R.id.tilUsrPassword);
        actvPerfil = findViewById(R.id.actvUsrPerfil);
        actvEstado = findViewById(R.id.actvUsrEstado);
        btnGuardar = findViewById(R.id.btnGuardarUsuario);
        tvListTitle = findViewById(R.id.tvUsuariosListTitle);

        configurarDropdowns();

        RecyclerView rv = findViewById(R.id.rvUsuarios);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UsuariosAdapter(this);
        rv.setAdapter(adapter);

        btnGuardar.setOnClickListener(v -> guardarUsuario());
        findViewById(R.id.btnLimpiarUsuario).setOnClickListener(v -> limpiarFormulario());

        cargarUsuarios();
    }

    private void configurarDropdowns() {
        String[] perfiles = new String[]{Usuario.PERFIL_NORMAL, Usuario.PERFIL_ADMIN};
        String[] estados = new String[]{Usuario.ESTADO_ACTIVO, Usuario.ESTADO_INACTIVO};

        actvPerfil.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, perfiles));
        actvEstado.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, estados));

        actvPerfil.setText(Usuario.PERFIL_NORMAL, false);
        actvEstado.setText(Usuario.ESTADO_ACTIVO, false);
    }

    private void guardarUsuario() {
        String login = etLogin.getText() != null ? etLogin.getText().toString().trim() : "";
        String nombre = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String perfil = actvPerfil.getText() != null ? actvPerfil.getText().toString().trim() : Usuario.PERFIL_NORMAL;
        String estado = actvEstado.getText() != null ? actvEstado.getText().toString().trim() : Usuario.ESTADO_ACTIVO;

        Usuario currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && currentUser.getLogin().equalsIgnoreCase(login)
                && Usuario.ESTADO_INACTIVO.equalsIgnoreCase(estado)) {
            DialogHelper.showWarning(this, getString(R.string.usr_err_self_deactivate));
            return;
        }

        if (editingLogin == null) {
            if (login.isEmpty() || nombre.isEmpty() || password.isEmpty()) {
                DialogHelper.showWarning(this, getString(R.string.usr_err_empty));
                return;
            }
            if (usuarioDao.existeLogin(login)) {
                DialogHelper.showError(this, getString(R.string.usr_err_duplicate, login));
                return;
            }
            if (usuarioDao.insertar(login, nombre, password, perfil, estado)) {
                DialogHelper.showSuccess(this, getString(R.string.usr_msg_created, login));
                limpiarFormulario();
                cargarUsuarios();
            }
        } else {
            if (nombre.isEmpty()) {
                DialogHelper.showWarning(this, getString(R.string.usr_err_empty_edit));
                return;
            }
            String newPass = password.isEmpty() ? null : password;
            if (usuarioDao.actualizar(editingLogin, nombre, newPass, perfil, estado)) {
                DialogHelper.showSuccess(this, getString(R.string.usr_msg_updated, editingLogin));
                limpiarFormulario();
                cargarUsuarios();
            }
        }
    }

    private void limpiarFormulario() {
        editingLogin = null;
        etLogin.setEnabled(true);
        etLogin.setText("");
        etNombre.setText("");
        etPassword.setText("");
        tilPassword.setHint(getString(R.string.usr_hint_password));
        actvPerfil.setText(Usuario.PERFIL_NORMAL, false);
        actvEstado.setText(Usuario.ESTADO_ACTIVO, false);
        btnGuardar.setText(R.string.usr_btn_save);
    }

    private void cargarUsuarios() {
        List<Usuario> lista = usuarioDao.listarTodos();
        adapter.setItems(lista);
        tvListTitle.setText(getString(R.string.usr_list_title, lista.size()));
    }

    @Override
    public void onEdit(Usuario usuario) {
        editingLogin = usuario.getLogin();
        etLogin.setText(usuario.getLogin());
        etLogin.setEnabled(false);
        etNombre.setText(usuario.getNombreCompleto());
        etPassword.setText("");
        tilPassword.setHint(getString(R.string.usr_hint_password_edit));
        actvPerfil.setText(usuario.getPerfil(), false);
        actvEstado.setText(usuario.getEstado(), false);
        btnGuardar.setText(R.string.usr_btn_update);
    }

    @Override
    public void onToggleEstado(Usuario usuario) {
        Usuario currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && currentUser.getLogin().equalsIgnoreCase(usuario.getLogin())
                && usuario.isActivo()) {
            DialogHelper.showWarning(this, getString(R.string.usr_err_self_deactivate));
            return;
        }
        String nuevoEstado = usuario.isActivo() ? Usuario.ESTADO_INACTIVO : Usuario.ESTADO_ACTIVO;
        DialogHelper.showConfirm(
                this,
                getString(R.string.usr_toggle_title),
                getString(R.string.usr_toggle_msg, usuario.getLogin(), nuevoEstado),
                () -> {
                    if (usuarioDao.cambiarEstado(usuario.getLogin(), nuevoEstado)) {
                        DialogHelper.showSuccess(this, getString(R.string.usr_msg_toggled, usuario.getLogin(), nuevoEstado));
                        cargarUsuarios();
                    }
                }
        );
    }
}
