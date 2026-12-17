package hmgapi.mods.wireless;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/* loaded from: classes.dex */
final class TrapArgs {
    static final int BAR_ARG = 11;
    static final String BAR_FIELD = "barGraphLevel";
    static final int INT_ARGS = 17;

    private TrapArgs() {
    }

    static Field barField(Class<?> cls) {
        Field field = null;
        for (Class<?> cls2 = cls; cls2 != null && cls2 != Object.class; cls2 = cls2.getSuperclass()) {
            for (Field field2 : cls2.getDeclaredFields()) {
                int modifiers = field2.getModifiers();
                if (!Modifier.isStatic(modifiers) && !field2.isSynthetic()) {
                    if (!Modifier.isPublic(modifiers) || Modifier.isFinal(modifiers) || field2.getType() != Integer.TYPE) {
                        return null;
                    }
                    if (BAR_FIELD.equals(field2.getName()) && cls2 == cls) {
                        field = field2;
                    }
                }
            }
        }
        return field;
    }

    static int intBar(Object[] objArr) {
        int intValue;
        if (objArr == null || objArr.length != INT_ARGS) {
            return -1;
        }
        Object obj = objArr[BAR_ARG];
        if (!(obj instanceof Integer) || (intValue = ((Integer) obj).intValue()) < 0 || intValue > 100) {
            return -1;
        }
        return intValue;
    }

    static Object copy(Object obj) throws Exception {
        Class<?> cls = obj.getClass();
        Object newInstance = cls.newInstance();
        for (Field field : cls.getFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && field.getType() == Integer.TYPE) {
                field.setInt(newInstance, field.getInt(obj));
            }
        }
        return newInstance;
    }

    static Object[] withBar(Object[] objArr, boolean z, Field field, int i) throws Exception {
        Object[] objArr2 = (Object[]) objArr.clone();
        if (z) {
            Object copy = copy(objArr[0]);
            field.setInt(copy, i);
            objArr2[0] = copy;
            return objArr2;
        }
        objArr2[BAR_ARG] = Integer.valueOf(i);
        return objArr2;
    }
}
