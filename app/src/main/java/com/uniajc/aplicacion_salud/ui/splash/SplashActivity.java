package com.uniajc.aplicacion_salud.ui.splash;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uniajc.aplicacion_salud.R;
import com.uniajc.aplicacion_salud.data.db.SaludDatabaseHelper;
import com.uniajc.aplicacion_salud.ui.auth.LoginActivity;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 2400L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable navigateRunnable = this::goToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        View root = findViewById(R.id.splashRoot);
        int basePad = root.getPaddingLeft();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(basePad + bars.left, basePad + bars.top,
                    basePad + bars.right, basePad + bars.bottom);
            return insets;
        });

        // Pre-initialize SQLite database on launch
        SaludDatabaseHelper.getInstance(this).getReadableDatabase();

        TextView tvVersion = findViewById(R.id.tvSplashVersion);
        tvVersion.setText(getString(R.string.splash_version_format, resolveVersionName()));

        animateSplashViews();
        handler.postDelayed(navigateRunnable, SPLASH_DELAY_MS);
    }

    private void animateSplashViews() {
        ImageView logo = findViewById(R.id.ivSplashLogo);
        View centerGroup = findViewById(R.id.splashCenterGroup);
        View footer = findViewById(R.id.splashFooterCard);

        logo.setScaleX(0.75f);
        logo.setScaleY(0.75f);
        centerGroup.setAlpha(0f);
        footer.setAlpha(0f);
        footer.setTranslationY(24f);

        logo.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(750L)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        centerGroup.animate()
                .alpha(1f)
                .setDuration(750L)
                .start();

        footer.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(250L)
                .setDuration(650L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private String resolveVersionName() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionName != null ? info.versionName : "1.0";
        } catch (PackageManager.NameNotFoundException e) {
            return "1.0";
        }
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigateRunnable);
        super.onDestroy();
    }
}
