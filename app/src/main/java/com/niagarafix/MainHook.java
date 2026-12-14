package com.niagarafix;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class MainHook implements IXposedHookLoadPackage {
@Override
public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
    if (!"bitpit.launcher".equals(lpparam.packageName)) return;

    XposedBridge.log("NiagaraFix: hooked package " + lpparam.packageName);

    Class<?> versionClass = XposedHelpers.findClassIfExists(
        "b.wsh62ilc9xRS",
        lpparam.classLoader
    );
    if (versionClass == null) {
        XposedBridge.log("NiagaraFix: b.wsh62ilc9xRS not found");
        return;
    }

    for (Field f : versionClass.getDeclaredFields()) {
        XposedBridge.log("NiagaraFix field: " + f.getType().getName() + " " + f.getName());
    }
    for (Method m : versionClass.getDeclaredMethods()) {
        XposedBridge.log("NiagaraFix method: " + m.getName() + " -> " + m.getReturnType().getName());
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
                XposedBridge.log("NiagaraFix ctor error: " + t);
            }
        }
    });
}
}
