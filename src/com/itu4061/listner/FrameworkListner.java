package com.itu4061.listner;

import java.io.File;
import java.net.URL;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.itu4061.annotation.Controlleur;
import com.itu4061.annotation.GetUrl;
import com.itu4061.annotation.PostUrl;
import com.itu4061.map.MethodMapping;
import com.itu4061.utils.FrameworkUtils;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class FrameworkListner implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {

        System.out.println("Demarrage de l application");
        ServletContext servletContext = event.getServletContext();

        System.out.println("recherche des WebppClasses");
        ArrayList<String> allWebappclasses = new ArrayList<>();
        try {
            allWebappclasses = getAllWebappClasses();
            servletContext.setAttribute("AllWebappClasses", allWebappclasses);
            System.err.println("------------------Classes trouves dans le projets -------------------- ");
            for (String nomClasse : allWebappclasses) {
                System.out.println(nomClasse);
            }
            System.err.println("------------------Classes trouves dans le projets -------------------- ");
        } catch (Exception e) {
            // TODO: handle exception
            System.out.println(e.getMessage());
            e.printStackTrace();
        }

        System.out.println("------------------chargement des Url------------------");

        Map<String, MethodMapping<PostUrl>> urlPostMapping = new HashMap<String, MethodMapping<PostUrl>>();
        try {
            System.out.println("POST : ....");
            urlPostMapping = urlPostControllerMapping(allWebappclasses);
            servletContext.setAttribute("postMappingUrl", urlPostMapping);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
        Map<String, MethodMapping<GetUrl>> urlGetMapping = new HashMap<String, MethodMapping<GetUrl>>();

        try {
            System.out.println("GET : ....");
            urlGetMapping = urlGetControllerMapping(allWebappclasses);
            servletContext.setAttribute("getMappingUrl", urlGetMapping);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }

        System.out.println("----------------------- Recherche des fichier Jsp --------------------");

        try {
            ArrayList<String> jspfiles = getAllJSPFile(servletContext) ;
            servletContext.setAttribute("jspFiles", jspfiles);
            System.out.println("fichier trouvee : ....");
            for (String jsp : jspfiles) {
                System.out.println(jsp);
            }
        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    public ClassLoader getClassLoader() {
        return Thread.currentThread().getContextClassLoader();
    }

    public ArrayList<Class<?>> getLoadedWebappClasses() throws Exception {
        ClassLoader classLoader = getClassLoader();

        Package[] packages = classLoader.getDefinedPackages();
        ArrayList<Class<?>> webAppClasses = new ArrayList<Class<?>>();

        for (Package pack : packages) {
            if (!pack.getName().contains("com")) {
                String relativePath = pack.getName().replace('.', '/');
                URL packRessources = classLoader.getResource(relativePath);
                File directoryPack = new File(packRessources.getFile());

                for (File classLoaded : directoryPack.listFiles()) {
                    String classname = pack.getName() + "." + classLoaded.getName().replace(".class", "");
                    try {
                        webAppClasses.add(Class.forName(classname));
                    } catch (Exception e) {
                        throw new Exception("Class not found : " + classname);
                    }
                }
            } else {
                continue;
            }
        }
        return webAppClasses;

    }

    private ArrayList<String> getAllWebappClasses() {

        ClassLoader loader = getClassLoader();
        String path = loader.getResource("").getPath();
        ArrayList<String> result = new ArrayList<>();
        scanForClasses(new File(loader.getResource("").getFile()), path, result);

        return result;
    }

    private void scanForClasses(File dir, String root, ArrayList<String> result) {

        for (File file : dir.listFiles()) {

            if (file.isDirectory()) {
                scanForClasses(file, root, result);
            } else if (file.getName().endsWith(".class")) {
                String classname = file.getAbsolutePath()
                        .replace(root, "")
                        .replace(File.separator, ".")
                        .replace(".class", "");
                result.add(classname);
                System.out.println();
            }
        }
    }

    private ArrayList<Class<?>> getAnnotatedClassesBy(ArrayList<String> classes,
            Class<? extends Annotation> annotation) {
        ArrayList<Class<?>> rez = new ArrayList<Class<?>>();

        for (String name : classes) {
            Class<?> cls = null;

            try {
                cls = Class.forName(name, false, getClassLoader());
            } catch (Exception e) {
                System.out.println(e.getMessage() + " : ClassNotFound => ");
                continue;
            }

            if (cls != null) {
                Annotation ann = null;
                try {
                    ann = cls.getAnnotation(annotation);
                } catch (Exception e) {
                }

                if (ann != null) {
                    rez.add(cls);
                } else {
                    System.out.println(
                            "</br>" + cls.getName() + "is not annotated by :" + annotation.getName() + "</br>");
                }

            } else {

            }
        }
        return rez;
    }

    private Map<String, MethodMapping<PostUrl>> urlPostControllerMapping(ArrayList<String> classes) {
        Map<String, MethodMapping<PostUrl>> rez = new HashMap<>();
        ArrayList<Class<?>> controllers = getAnnotatedClassesBy(classes, Controlleur.class);

        for (Class<?> cont : controllers) {
            Controlleur src = cont.getAnnotation(Controlleur.class);

            for (Method m : cont.getMethods()) {
                if (m.isAnnotationPresent(PostUrl.class)) {

                    PostUrl postUrl = m.getAnnotation(PostUrl.class);
                    String key = src.mapping() + postUrl.url();
                    try {
                        MethodMapping methodMapping = new MethodMapping<Annotation>(m, cont, postUrl);
                        rez.put(key, methodMapping);
                        System.out.println("route dispo : " + key + " .... methode : "
                                + methodMapping.getMethod().getName() + ":" + methodMapping.getSource().getName());

                    } catch (Exception e) {
                        System.out.println(e.getMessage());

                    }
                }
            }
        }
        return rez;
    }

    private Map<String, MethodMapping<GetUrl>> urlGetControllerMapping(ArrayList<String> classes) {
        Map<String, MethodMapping<GetUrl>> rez = new HashMap<>();
        ArrayList<Class<?>> controllers = getAnnotatedClassesBy(classes, Controlleur.class);

        for (Class<?> cont : controllers) {
            Controlleur src = cont.getAnnotation(Controlleur.class);

            for (Method m : cont.getMethods()) {
                if (m.isAnnotationPresent(GetUrl.class)) {

                    GetUrl getUrl = m.getAnnotation(GetUrl.class);
                    String key = src.mapping() + getUrl.url();
                    try {
                        MethodMapping methodMapping = new MethodMapping<Annotation>(m, cont, getUrl);
                        rez.put(key, methodMapping);
                        System.out.println("route dispo : " + key + " .... methode : "
                                + methodMapping.getMethod().getName() + ":" + methodMapping.getSource().getName());
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                }
            }
        }
        return rez;
    }

    private ArrayList<String> getAllJSPFile(ServletContext sc) {

        ArrayList<String> resuList = new ArrayList<>();
        FrameworkUtils.scanForViewJsp(new File(sc.getRealPath("")),
                sc.getRealPath(""), resuList);
        return resuList ;

    }

}
