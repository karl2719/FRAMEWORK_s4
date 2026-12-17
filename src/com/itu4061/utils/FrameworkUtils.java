package com.itu4061.utils;

import java.io.File;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.itu4061.throwable.exception.InnerRequestException;

import jakarta.servlet.http.HttpServletRequest;

public class FrameworkUtils {
    public static void scanForViewJsp(File dir, String root, ArrayList<String> result) {
        for (File file : dir.listFiles()) {
            if (file.isDirectory()) {
                scanForViewJsp(file, root, result);
            } else if (file.getName().endsWith(".jsp")) {
                String classname = file.getAbsolutePath()
                        .replace(root, "");
                result.add("/" + classname);
            }
        }
    }

    public static boolean likePrimitive(Class<?> class1) {
        Set<Class<?>> primitive = Set.of(
                String.class,
                int.class, Integer.class,
                long.class, Long.class,
                double.class, Double.class,
                float.class, Float.class,
                boolean.class, Boolean.class,
                byte.class, Byte.class,
                char.class, Character.class,
                short.class, Short.class);

        if (primitive.contains(class1)) {
            return true ;
        }
        return false ;
    }
    public static String[] containsValueFor(HttpServletRequest request , String prefixe){
        HashMap<String,String[] > re = new HashMap<>(request.getParameterMap());
        ArrayList<String> res = new ArrayList<String>() ;
        for (String key : re.keySet()) {
            if (key.startsWith(prefixe)) {
                res.add(key) ;
            }
        }
        return res.toArray(new String[0]) ;

    }

    public  static  Object castRequestParameter(String value, Class<?> targetType) throws InnerRequestException {
        try {
            if (targetType == String.class) {
                return value;
            }
            if (targetType == int.class || targetType == Integer.class) {
                return Integer.valueOf(value);
            }
            if (targetType == long.class || targetType == Long.class) {
                return Long.valueOf(value);
            }
            if (targetType == double.class || targetType == Double.class) {
                return Double.valueOf(value);
            }
            if (targetType == float.class || targetType == Float.class) {
                return Float.valueOf(value);
            }
            if (targetType == short.class || targetType == Short.class) {
                return Short.valueOf(value);
            }
            if (targetType == byte.class || targetType == Byte.class) {
                return Byte.valueOf(value);
            }
            if (targetType == boolean.class || targetType == Boolean.class) {
                if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
                    throw new IllegalArgumentException("valeur booleenne invalide");
                }
                return Boolean.valueOf(value);
            }
            if (targetType == char.class || targetType == Character.class) {
                if (value.length() != 1) {
                    throw new IllegalArgumentException("un caractere est attendu");
                }
                return value.charAt(0);
            }
            if (targetType.isEnum()) {
                @SuppressWarnings({ "rawtypes", "unchecked" })
                Object enumValue = Enum.valueOf((Class<? extends Enum>) targetType, value);
                return enumValue;
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(" (type attendu : " + targetType.getSimpleName() + ")");
        }

        throw new InnerRequestException("Type de parametre non supporte \n " + " Targe type : " + targetType.getName());
    }

}
