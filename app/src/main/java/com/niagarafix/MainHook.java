package com.niagarafix;

import java.lang.reflect.Field;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class MainHook implements IXposedHookLoadPackage {
    private static final String TARGET_PKG = "bitpit.launcher";
    private static final String IMPL_CLASS = "b.j0jPv8SQTvI7";
    private static final String CHECK_METHOD = "rZ0aKwBulmZT63e7D";
    private static final String OUTDATED_FIELD = "W4OKvuvEHnsaEZS4zyJ8BUUPpxba";

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        if (!TARGET_PKG.equals(lpparam.packageName)) return;

        Class<?> implClass = XposedHelpers.findClassIfExists(IMPL_CLASS, lpparam.classLoader);
        if (implClass == null) {
            XposedBridge.log("NiagaraFix: class not found: " + IMPL_CLASS);
            return;
        }

        final Field outdatedField = XposedHelpers.findFieldIfExists(implClass, OUTDATED_FIELD);
        if (outdatedField == null) {
            XposedBridge.log("NiagaraFix: field not found: " + OUTDATED_FIELD);
            return;
        }
        outdatedField.setAccessible(true);

        XC_MethodHook resetFlagHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (param.thisObject == null) return;
                try {
                    if (outdatedField.getBoolean(param.thisObject)) {
                        outdatedField.setBoolean(param.thisObject, false);
                        XposedBridge.log("NiagaraFix: cleared outdated flag");
                    }
                } catch (Throwable t) {
                    XposedBridge.log("NiagaraFix error: " + t);
                }
            }
        };

        XposedBridge.hookAllConstructors(implClass, resetFlagHook);
        XposedBridge.hookAllMethods(implClass, CHECK_METHOD, resetFlagHook);
    }
}
