package casper.ev.open.vehicle;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
final class u0 {
    static final String[] a = {"bcm", "datc", "cluster", "hev", "usm", "power", "micomdata", "tmu"};

    private u0() {
    }

    static List<String> a(Object obj, String str) {
        ArrayList arrayList = new ArrayList();
        for (Method method : obj.getClass().getMethods()) {
            if (b(method) && method.getDeclaringClass() != Object.class) {
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length == 0) {
                    try {
                        arrayList.add(str + method.getName() + "=" + f(method.invoke(obj, null)));
                    } catch (Throwable th) {
                        arrayList.add(str + method.getName() + "!=" + th.getClass().getSimpleName());
                    }
                } else {
                    for (int i = 0; i < 4; i++) {
                        Class<?> cls = parameterTypes[0];
                        try {
                            arrayList.add(str + method.getName() + "[" + i + "]=" + f(method.invoke(obj, cls == Byte.TYPE ? Byte.valueOf((byte) i) : cls == Short.TYPE ? Short.valueOf((short) i) : Integer.valueOf(i))));
                        } catch (Throwable th2) {
                            arrayList.add(str + method.getName() + "[" + i + "]!=" + th2.getClass().getSimpleName());
                        }
                    }
                }
            }
        }
        return arrayList;
    }

    static boolean b(Method method) {
        Class<?> returnType;
        Class<?> cls;
        String name = method.getName();
        if ((!name.startsWith("get") && !name.startsWith("is") && !name.startsWith("able")) || (returnType = method.getReturnType()) == Void.TYPE) {
            return false;
        }
        if (!returnType.isPrimitive() && returnType != String.class && !returnType.isArray() && !Number.class.isAssignableFrom(returnType) && returnType != Boolean.class) {
            return false;
        }
        Class<?>[] parameterTypes = method.getParameterTypes();
        if (parameterTypes.length == 0) {
            return true;
        }
        return parameterTypes.length == 1 && ((cls = parameterTypes[0]) == Integer.TYPE || cls == Byte.TYPE || cls == Short.TYPE);
    }

    static String c() throws Exception {
        Object w = Entry.w("tm_hscan_service");
        if (w == null) {
            return "error=no tm_hscan_service";
        }
        return e(a(w, ""), System.currentTimeMillis());
    }

    static String d() throws Exception {
        long currentTimeMillis = System.currentTimeMillis();
        ArrayList arrayList = new ArrayList();
        for (String str : a) {
            Object w = Entry.w("com.hkmc.micom." + str);
            if (w == null) {
                arrayList.add(str + ".=none");
            } else {
                arrayList.addAll(a(w, str + "."));
            }
        }
        return e(arrayList, currentTimeMillis);
    }

    static String e(List<String> list, long j) {
        Collections.sort(list);
        StringBuilder sb = new StringBuilder();
        sb.append("probe_ms=");
        sb.append(System.currentTimeMillis() - j);
        sb.append('\n');
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            sb.append(it.next());
            sb.append('\n');
        }
        return sb.toString();
    }

    static String f(Object obj) {
        if (obj == null) {
            return "null";
        }
        if (obj instanceof byte[]) {
            return Entry.o((byte[]) obj);
        }
        if (!obj.getClass().isArray()) {
            return String.valueOf(obj).replace('\n', ' ');
        }
        StringBuilder sb = new StringBuilder("[");
        int length = Array.getLength(obj);
        for (int i = 0; i < length && i < 32; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(Array.get(obj, i));
        }
        sb.append(']');
        return sb.toString();
    }
}
