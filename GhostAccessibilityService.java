package com.vtuber.overlay;

import android.accessibilityservice.AccessibilityService;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

/**
 * Serviço de Acessibilidade usado SÓ para hospedar as janelas do Vtuber.
 * O Android trata janelas de acessibilidade como confiáveis: o toque passa para o jogo/app de trás
 * e o Vtuber continua 100% opaco. Não lê nem grava nada da tela.
 */
public class GhostAccessibilityService extends AccessibilityService {
    private static GhostAccessibilityService instance;

    /** WindowManager do serviço (janelas TYPE_ACCESSIBILITY_OVERLAY), ou null se o serviço não está ligado. */
    static WindowManager windowManager() {
        GhostAccessibilityService s = instance;
        if (s == null) return null;
        try { return (WindowManager) s.getSystemService(Context.WINDOW_SERVICE); } catch (Exception e) { return null; }
    }

    /** Está ligado nos Ajustes de Acessibilidade? */
    static boolean isEnabled(Context c) {
        if (instance != null) return true;
        try {
            String s = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (s == null) return false;
            ComponentName cn = new ComponentName(c, GhostAccessibilityService.class);
            return s.contains(cn.flattenToString()) || s.contains(cn.flattenToShortString());
        } catch (Exception e) {
            return false;
        }
    }

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        OverlayService.hostChanged();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }

    @Override public void onInterrupt() { }

    @Override public boolean onUnbind(Intent intent) {
        if (instance == this) instance = null;
        OverlayService.hostChanged();
        return super.onUnbind(intent);
    }

    @Override public void onDestroy() {
        if (instance == this) instance = null;
        super.onDestroy();
    }
}
