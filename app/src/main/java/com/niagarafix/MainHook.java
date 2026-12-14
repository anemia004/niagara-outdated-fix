package com.niagarafix;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class MainHook implements IXposedHookLoadPackage {
    private static final String TARGET_PKG = "bitpit.launcher";
    private static final String VERSION_TYPE = "b.wsh62ilc9xRS";
    private static final String KOIN_SCOPE = "b.y353mDkrDoyHrMkJ3kVh0";
    private static final String KOIN_GET = "busyNyRPCiEaH4zSYX7sPMFvC";
    private static final String OUTDATED_FIELD = "W4OKvuvEHnsaEZS4zyJ8BUUPpxba";

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        if (!TARGET_PKG.equals(lpparam.packageName)) return;

        XposedBridge.log("NiagaraFix: hooked " + lpparam.packageName);

        final Class<?> versionType = XposedHelpers.findClassIfExists(VERSION_TYPE, lpparam.classLoader);
        if (versionType == null) {
            XposedBridge.log("NiagaraFix: " + VERSION_TYPE + " not found");
            return;
        }

        XposedBridge.log("NiagaraFix: type=" + versionType.getName()
                + " iface=" + versionType.isInterface()
                + " abstract=" + Modifier.isAbstract(versionType.getModifiers())
                + " super=" + versionType.getSuperclass()
                + " fields=" + versionType.getDeclaredFields().length
                + " methods=" + versionType.getDeclaredMethods().length);

        final Set<String> hookedClasses = Collections.newSetFromMap(
                new ConcurrentHashMap<String, Boolean>());

        if (!versionType.isInterface() && !Modifier.isAbstract(versionType.getModifiers())) {
            if (hookedClasses.add(versionType.getName())) {
                XposedBridge.hookAllConstructors(versionType, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        forceNotOutdated(param.thisObject, "ctor", true);
                    }
                });
                hookNonAbstractMethods(versionType);
            }
        }

        Class<?> koinScope = XposedHelpers.findClassIfExists(KOIN_SCOPE, lpparam.classLoader);
        if (koinScope == null) {
            XposedBridge.log("NiagaraFix: Koin scope " + KOIN_SCOPE + " not found");
            return;
        }

        XposedBridge.hookAllMethods(koinScope, KOIN_GET, new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                Object res = param.getResult();
                if (res != null && versionType.isInstance(res)) {
                    boolean isNew = hookedClasses.add(res.getClass().getName());
                    forceNotOutdated(res, "koin", isNew);
                    if (isNew) {
                        dumpHierarchy(res.getClass(), res);
                        hookNonAbstractMethods(res.getClass());
                    }
                }
            }
        });
        XposedBridge.log("NiagaraFix: hooked Koin resolver " + KOIN_SCOPE);
    }

    private void hookNonAbstractMethods(Class<?> cls) {
        final Field targetField = XposedHelpers.findFieldIfExists(cls, OUTDATED_FIELD);
        if (targetField != null) {
            targetField.setAccessible(true);
        }
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (final Method m : c.getDeclaredMethods()) {
                int mod = m.getModifiers();
                if (Modifier.isAbstract(mod) || Modifier.isNative(mod)) continue;
                try {
                    XposedBridge.hookMethod(m, new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            if (param.thisObject != null && targetField != null) {
                                try {
                                    if (targetField.getBoolean(param.thisObject)) {
                                        targetField.setBoolean(param.thisObject, false);
                                        XposedBridge.log("NiagaraFix: reset " + OUTDATED_FIELD
                                                + " after " + m.getName());
                                    }
                                } catch (Throwable ignored) {}
                            }
                        }
                    });
                } catch (Throwable ignored) {}
            }
        }
    }

    private void forceNotOutdated(Object instance, String source, boolean alwaysLog) {
        try {
            Field f = XposedHelpers.findFieldIfExists(instance.getClass(), OUTDATED_FIELD);
            if (f != null) {
                f.setAccessible(true);
                boolean before = f.getBoolean(instance);
                f.setBoolean(instance, false);
                if (alwaysLog || before) {
                    XposedBridge.log("NiagaraFix[" + source + "]: " + OUTDATED_FIELD
                            + " was " + before + ", forced false on " + instance.getClass().getName());
                }
            } else if (alwaysLog) {
                XposedBridge.log("NiagaraFix[" + source + "]: field " + OUTDATED_FIELD
                        + " missing on " + instance.getClass().getName());
            }
        } catch (Throwable t) {
            XposedBridge.log("NiagaraFix[" + source + "] err: " + t);
        }
    }

    private void dumpHierarchy(Class<?> cls, Object instance) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            XposedBridge.log("NiagaraFix class: " + c.getName());
            for (Field f : c.getDeclaredFields()) {
                String val = "";
                if (instance != null) {
                    try {
                        f.setAccessible(true);
                        val = " = " + String.valueOf(f.get(instance));
                    } catch (Throwable ignored) {}
                }
                XposedBridge.log("NiagaraFix  field: " + f.getType().getSimpleName() + " " + f.getName() + val);
            }
            for (Method m : c.getDeclaredMethods()) {
                XposedBridge.log("NiagaraFix  method: " + m.getName() + "() -> " + m.getReturnType().getSimpleName());
            }
        }
    }
}
