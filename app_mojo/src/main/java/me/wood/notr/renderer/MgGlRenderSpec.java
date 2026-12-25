package me.wood.notr.renderer;

import android.content.Context;

import java.io.File;
import java.util.Map;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.game.renderer.def.Renderers;
import git.artdeell.mojo.game.renderer.extra.GLESProvider;
import git.artdeell.mojo.game.renderer.impl.GLESRenderSpec;
import git.artdeell.mojo.prefs.LauncherPreferences;
import git.artdeell.mojo.utils.JREUtils;

public class MgGlRenderSpec extends GLESRenderSpec {
    private boolean compatContext;
    private boolean hasAngelica;

    public void setCompatContext(boolean compatContext, boolean hasAngelica) {
        this.compatContext = compatContext;
        this.hasAngelica = hasAngelica;
    }

    @Override
    public boolean compatibleDevice(Context context) {
        return JREUtils.getDetectedVersion() >= 3
                && new File(Tools.NATIVE_LIB_DIR, library()).exists();
    }

    @Override
    public String name() {
        return "MOBILE-GL";
    }

    @Override
    public int displayName() {
        return R.string.mcl_setting_renderer_mobilegl;
    }

    @Override
    public void setupEnvironment(Context context, Map<String, String> envMap) {
        super.setupEnvironment(context, envMap);
        if (usesSimpleFpeWrapper()) {
            envMap.put("SFPEW_EGL", "libMobileGL.so");
        }
        if (LauncherPreferences.PREF_MOBILEGL_USE_VULKAN) {
            envMap.put("MOBILEGL_BACKEND_TYPE", "DirectVulkan");
            envMap.put("MOBILEGL_ESPRYT_USE_ANGLE", "0");
            return;
        }
        // I set GLES as the default because I'm not sure if a bad Vulkan driver on the user's device could cause MobileGL to crash. Just a guess
        envMap.put("MOBILEGL_BACKEND_TYPE", "DirectGLES");
        if (LauncherPreferences.PREF_USE_ANGLE || LauncherPreferences.PREF_USE_SYSTEM_ANGLE) {
            GLESProvider provider = GLESProvider.getGlesProvider(context,
                    LauncherPreferences.PREF_USE_ANGLE,
                    LauncherPreferences.PREF_USE_SYSTEM_ANGLE);
            if (provider.egl() != null) {
                envMap.put("MOBILEGL_ESPRYT_USE_ANGLE", "1");
            } else {
                envMap.put("MOBILEGL_ESPRYT_USE_ANGLE", "0");
            }
        } else {
            envMap.put("MOBILEGL_ESPRYT_USE_ANGLE", "0");
        }
    }

    @Override
    public String tag() {
        return Renderers.MOBILEGL_RENDERER;
    }

    @Override
    public String library() {
        return usesSimpleFpeWrapper() ? "libSimpleFPEWrapper.so" : "libMobileGL.so";
    }

    private boolean usesSimpleFpeWrapper() {
        return compatContext && !hasAngelica;
    }

    @Override
    protected int glesVersion() {
        return 3;
    }
}
