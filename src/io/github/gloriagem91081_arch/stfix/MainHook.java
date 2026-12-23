package io.github.gloriagem91081_arch.stfix;
import android.telephony.TelephonyManager;
import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
public class MainHook extends XposedModule {
    private static final Set<String> TARGETS = new HashSet<String>();
    static {
        String[] names = {
            "getCallState", "getCallStateForSubscription", "getCallStateForSlot",
            "getEquivalentHomePlmns", "getSimOperator", "getSimOperatorName",
            "getNetworkOperator", "getNetworkOperatorName", "getSimCountryIso",
            "getNetworkCountryIso", "getDataNetworkType", "getVoiceNetworkType",
            "getNetworkType", "getPhoneType", "getSimState", "getDataState",
            "getDataActivity", "isNetworkRoaming", "getSubscriberId",
            "getDeviceId", "getImei", "getMeid", "getLine1Number",
            "getVoiceMailNumber", "getGroupIdLevel1", "getSimSerialNumber",
            "getAllCellInfo", "getCellLocation", "getServiceState",
            "getSignalStrength", "getActiveModemCount", "getPhoneCount",
            "getSimCount", "getNetworkSpecifier", "getDataEnabled",
            "isDataEnabled", "getSimSpecificCarrierId", "getSimCarrierId",
            "getCarrierIdFromSimMccMnc", "getMmsUserAgent", "getMmsUAProfUrl",
            "getNai", "getCdmaMin", "getCdmaPrlVersion", "getEsn",
            "getVoiceMailAlphaTag", "isSmsCapable", "isVoiceCapable",
            "getCurrentPhoneType", "getLteOnCdmaMode", "getCdmaEriIconIndex",
            "getCdmaEriIconMode", "getCdmaEriText", "getIsimDomain",
            "getIsimImpi", "getIsimImpu", "getSubscriberIdForPhone",
            "getDeviceSoftwareVersion", "getManufacturerCode"
        };
        for (String n : names) TARGETS.add(n);
    }
    @Override public void onModuleLoaded(ModuleLoadedParam param) {
        try { log(4, "StFix", "loaded " + param.getProcessName()); } catch (Throwable ignored) {}
    }
    @Override public void onPackageReady(PackageReadyParam param) {
        try {
            if (!"org.zwanoo.android.speedtest".equals(param.getPackageName())) return;
            XposedInterface.Hooker safe = new XposedInterface.Hooker() {
                @Override public Object intercept(XposedInterface.Chain chain) {
                    Class<?> rt = ((Method) chain.getExecutable()).getReturnType();
                    if (rt == int.class || rt == Integer.class) return Integer.valueOf(0);
                    if (rt == long.class || rt == Long.class) return Long.valueOf(0L);
                    if (rt == boolean.class || rt == Boolean.class) return Boolean.FALSE;
                    if (rt == String.class) return "";
                    if (java.util.List.class.isAssignableFrom(rt)) return new ArrayList<Object>();
                    if (rt.isArray()) return java.lang.reflect.Array.newInstance(rt.getComponentType(), 0);
                    return null;
                }
            };
            Set<String> seen = new HashSet<String>();
            int found = 0, hooked = 0;
            Class<?> cls = TelephonyManager.class;
            while (cls != null) {
                Method[] methods;
                try { methods = cls.getDeclaredMethods(); }
                catch (Throwable t) { methods = new Method[0]; }
                for (Method m : methods) {
                    String name = m.getName();
                    if (!TARGETS.contains(name) && !name.contains("getCallState")) continue;
                    String sig = cls.getName() + "#" + name + "(";
                    Class<?>[] pts = m.getParameterTypes();
                    for (int i = 0; i < pts.length; i++) {
                        if (i > 0) sig += ",";
                        sig += pts[i].getName();
                    }
                    sig += ")->" + m.getReturnType().getName();
                    if (!seen.add(sig)) continue;
                    found++;
                    try {
                        m.setAccessible(true);
                        hook(m).intercept(safe);
                        hooked++;
                        log(4, "StFix", "hooked " + sig);
                    } catch (Throwable t) {
                        try { log(6, "StFix", "hook failed " + sig, t); } catch (Throwable ignored) {}
                    }
                }
                cls = cls.getSuperclass();
            }
            try { log(4, "StFix", "done found=" + found + " hooked=" + hooked); } catch (Throwable ignored) {}
            // Guard GMS ads CustomTabs service-connection callback NPE:
            // Parcel.createExceptionOrNull NPE <- ads customtabs onServiceConnected
            // <- LoadedApk$ServiceDispatcher.doConnected (main thread crash)
            XposedInterface.Hooker guard = new XposedInterface.Hooker() {
                @Override public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    try {
                        return chain.proceed();
                    } catch (NullPointerException npe) {
                        try { log(5, "StFix", "swallowed NPE in service callback", npe); } catch (Throwable ignored) {}
                        return null;
                    }
                }
            };
            // Block binding to Google ads CustomTabs service inside Speedtest:
            // China IP direct cannot reach Google, failed connection crashes app.
            XposedInterface.Hooker bindGuard = new XposedInterface.Hooker() {
                @Override public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    try {
                        for (Object arg : chain.getArgs()) {
                            if (arg instanceof android.content.Intent) {
                                android.content.Intent in = (android.content.Intent) arg;
                                String s = String.valueOf(in.getComponent()) + " " + in.getPackage() + " " + in.getAction();
                                String low = s.toLowerCase();
                                if (low.contains("com.google.android.gms") &&
                                    (low.contains("ads") || low.contains("customtabs") || low.contains("custom_tabs"))) {
                                    try { log(5, "StFix", "blocked gms ads bindService " + s); } catch (Throwable ignored) {}
                                    return Boolean.FALSE;
                                }
                            }
                        }
                    } catch (Throwable ignored) {}
                    return chain.proceed();
                }
            };
            try {
                Class<?> cw = Class.forName("android.content.ContextWrapper");
                for (Method m : cw.getDeclaredMethods()) {
                    if (!m.getName().startsWith("bindService")) continue;
                    try {
                        m.setAccessible(true);
                        hook(m).intercept(bindGuard);
                        log(4, "StFix", "bind guard hooked " + m.getName());
                    } catch (Throwable t) {
                        try { log(6, "StFix", "bind guard failed " + m.getName(), t); } catch (Throwable ignored) {}
                    }
                }
            } catch (Throwable t) {
                try { log(6, "StFix", "bind guard class failed", t); } catch (Throwable ignored) {}
            }
            String[] guardClasses = {
                "android.app.LoadedApk$ServiceDispatcher",
                "android.app.LoadedApk$ServiceDispatcher$RunConnection"
            };
            for (String cn : guardClasses) {
                try {
                    Class<?> gc = Class.forName(cn);
                    for (Method m : gc.getDeclaredMethods()) {
                        String n = m.getName();
                        if (!n.equals("doConnected") && !n.equals("run") && !n.equals("onServiceConnected")) continue;
                        try {
                            m.setAccessible(true);
                            hook(m).intercept(guard);
                            log(4, "StFix", "guard hooked " + cn + "#" + n);
                        } catch (Throwable t) {
                            try { log(6, "StFix", "guard hook failed " + cn + "#" + n, t); } catch (Throwable ignored) {}
                        }
                    }
                } catch (Throwable t) {
                    try { log(6, "StFix", "guard class failed " + cn, t); } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable t) {
            try { log(6, "StFix", "setup failed", t); } catch (Throwable ignored) {}
        }
    }
}
