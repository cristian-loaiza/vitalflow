package com.uniajc.aplicacion_salud.util;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.uniajc.aplicacion_salud.R;

/**
 * Centralized dialog utility.
 * Every user-facing notification in VitalFlow uses popup alert dialogs (never Toast).
 */
public final class DialogHelper {

    private DialogHelper() {
    }

    public static void showInfo(Context context, String message) {
        showMessage(context, context.getString(R.string.dialog_title_info), message, null);
    }

    public static void showSuccess(Context context, String message) {
        showMessage(context, context.getString(R.string.dialog_title_success), message, null);
    }

    public static void showSuccess(Context context, String message, @Nullable Runnable onDismiss) {
        showMessage(context, context.getString(R.string.dialog_title_success), message, onDismiss);
    }

    public static void showWarning(Context context, String message) {
        showMessage(context, context.getString(R.string.dialog_title_warning), message, null);
    }

    public static void showError(Context context, String message) {
        showMessage(context, context.getString(R.string.dialog_title_error), message, null);
    }

    public static void showMessage(Context context, String title, String message, @Nullable Runnable onOk) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.dialog_ok, (dialog, which) -> {
                    dialog.dismiss();
                    if (onOk != null) {
                        onOk.run();
                    }
                })
                .setCancelable(false)
                .show();
    }

    public static void showConfirm(Context context, String title, String message, Runnable onConfirm) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(R.string.dialog_cancel, (dialog, which) -> dialog.dismiss())
                .setPositiveButton(R.string.dialog_confirm, (dialog, which) -> {
                    dialog.dismiss();
                    onConfirm.run();
                })
                .setCancelable(true)
                .show();
    }

    public static void showLanguageSelector(Context context) {
        String[] languages = new String[]{
                context.getString(R.string.lang_spanish),
                context.getString(R.string.lang_english)
        };
        LocaleListCompat current = AppCompatDelegate.getApplicationLocales();
        String currentTag = current.isEmpty()
                ? context.getResources().getConfiguration().getLocales().get(0).getLanguage()
                : current.toLanguageTags();
        int checkedItem = currentTag.startsWith("en") ? 1 : 0;

        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.lang_dialog_title)
                .setSingleChoiceItems(languages, checkedItem, (dialog, which) -> {
                    String tag = (which == 1) ? "en" : "es";
                    dialog.dismiss();
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag));
                })
                .setNegativeButton(R.string.dialog_cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
