package com.niagarafix;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class MainHook implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        if (!"bitpit.launcher".equals(lpparam.packageName)) return;

        Class<?> versionClass = XposedHelpers.findClassIfExists(
            "b.wsh62ilc9xRS",
            lpparam.classLoader
        );
        if (versionClass == null) {
            XposedBridge.log("NiagaraFix: b.wsh62ilc9xRS not found");
            return;
        }

        XposedBridge.hookAllConstructors(versionClass, new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                try {
                    boolean before = XposedHelpers.getBooleanField(
                        param.thisObject,
                        "W4OKvuvEHnsaEZS4zyJ8BUUPpxba"
                    );
                    XposedHelpers.setBooleanField(
                        param.thisObject,
                        "W4OKvuvEHnsaEZS4zyJ8BUUPpxba",
                        false
                    );
                    XposedBridge.log(
                        "NiagaraFix: W4OKvuvEHnsaEZS4zyJ8BUUPpxba was " + before + ", forced false"
                    );
                } catch (Throwable t) {
                    XposedBridge.log("NiagaraFix error: " + t);
                }
            }
        });
    }
}
