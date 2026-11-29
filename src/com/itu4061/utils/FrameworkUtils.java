package com.itu4061.utils;

import java.io.File;
import java.util.ArrayList;
import java.util.Set;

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
}
