package com.itu4061.utils;

import java.io.File;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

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
}
