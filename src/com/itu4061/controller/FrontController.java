package com.itu4061.controller;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;

import com.itu4061.annotation.ApiRest;
import com.itu4061.annotation.Auth;
import com.itu4061.annotation.ViewFile;
import com.itu4061.annotation.Controlleur;
import com.itu4061.annotation.GetUrl;
import com.itu4061.annotation.ObjectParam;
import com.itu4061.annotation.Param;
import com.itu4061.annotation.PostUrl;
import com.itu4061.map.MethodMapping;
import com.itu4061.map.SessionMapping;
import com.itu4061.throwable.ThrowRedirect;
import com.itu4061.throwable.exception.FrameworkException4061;
import com.itu4061.throwable.exception.InnerRequestException;
import com.itu4061.utils.FrameworkUtils;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.net.URL;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

@WebServlet(urlPatterns = "/*", loadOnStartup = Integer.MAX_VALUE)
public class FrontController extends HttpServlet {
    public ArrayList<Class<?>> classeAnnoted = new ArrayList<Class<?>>();
    public ArrayList<String> allWebappClassName;

    public HashMap<String, MethodMapping<GetUrl>> urlGetMapping;
    public HashMap<String, MethodMapping<PostUrl>> urlPostMapping;
    public ArrayList<String> jspFileList;

    @Override
    public void init() throws ServletException {
        super.init();
        allWebappClassName = (ArrayList<String>) getServletContext().getAttribute("AllWebappClasses");
        urlGetMapping = (HashMap<String, MethodMapping<GetUrl>>) getServletContext().getAttribute("getMappingUrl");
        urlPostMapping = (HashMap<String, MethodMapping<PostUrl>>) getServletContext().getAttribute("postMappingUrl");
        jspFileList = (ArrayList<String>) getServletContext().getAttribute("jspFiles");

        // if (allWebappClassName == null || urlGetMapping == null || urlPostMapping ==
        // null) {
        // StringBuilder messageBuilder = new StringBuilder() ;
        // messageBuilder.
        // }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, java.io.IOException {

        processRequest(request, response, urlGetMapping);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, java.io.IOException {

        processRequest(request, response, urlPostMapping);

    }

    private void processRequest(HttpServletRequest request, HttpServletResponse response, Map<?, ?> urlMap) {
        System.out.println(getRequestURI(request));

        MethodMapping methodMapping = null;

        methodMapping = (MethodMapping) urlMap.get("/" + getRequestURI(request));

        if (methodMapping == null && jspFileList.contains("/" + getRequestURI(request)) == false) {

            try {
                response.sendError(404, getRequestURI(request));
                System.out.println("/" + getRequestURI(request) + " : " + "Erreur 404");
                return;

            } catch (Exception e) {
                System.out.println(e.getMessage());
                System.out.println(e.getMessage() + " : " + e.getStackTrace());
            }
        }

        if (methodMapping != null) {

            Class<?> class1 = methodMapping.getSource();

            Object o = getBeanInstanceOf(class1);

            Method method = methodMapping.getMethod();

            if (method.isAnnotationPresent(Auth.class)) {
                Auth auth = method.getAnnotation(Auth.class);
                String[] authValues = auth.value();
                String key = auth.key();

                SessionMapping session = getBeanSession(request.getSession());
                boolean isAuthenticated = false;
                if (authValues.length == 0) {
                    isAuthenticated = true;
                } else {
                    String sessionValue = (String) session.getParametter(key);
                    for (String authValue : authValues) {
                        if (sessionValue != null && sessionValue.toUpperCase().equals(authValue.toUpperCase())) {
                            isAuthenticated = true;
                            break;
                        }
                    }
                }
                if (!isAuthenticated) {
                    try {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé");
                    } catch (java.io.IOException responseException) {
                        throw new RuntimeException(responseException);
                    }
                    return;
                }
            }

            Parameter[] params = method.getParameters();

            System.out.println(method.getName());

            for (int i = 0; i < params.length; i++) {
                if (!params[i].isAnnotationPresent(Param.class)) {

                    System.out.println(params[i].getName() + " : " + params[i].getType().getSimpleName());
                } else {
                    System.out.println(
                            params[i].getAnnotation(Param.class).value() + " : " + params[i].getType().getSimpleName());
                }
            }

            Object[] args;
            try {
                args = getRequestParameters(request, params);
            } catch (Exception e) {
                try {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
                } catch (java.io.IOException responseException) {
                    responseException.initCause(e);
                    throw new RuntimeException(responseException);
                }
                return;
            }

            if (method.isAnnotationPresent(ViewFile.class)) {
                try {
                    String view = method.getDeclaredAnnotation(ViewFile.class).view();
                    if (!jspFileList.contains(view)) {
                        System.out.println("erreur --> view : " + view + " inexistant");
                        return;
                    }
                    RequestDispatcher dispatcher = request.getRequestDispatcher(view);
                    Object rez;
                    try {
                        rez = method.invoke(o, args);
                    } catch (InvocationTargetException e) {
                        Throwable cause = e.getCause();

                        if (cause instanceof ThrowRedirect redirect) {
                            try {
                                response.sendRedirect(redirect.getPath());
                            } catch (IOException io) {
                                System.out.println(" Erreur lors de la redirecgion : " + io.getMessage());
                            }
                        } else {
                            System.out.println("Erreur lors de l'exécution de la méthode "
                                    + method.getName() + " : "
                                    + (cause != null ? cause.getMessage() : e.getMessage()));
                        }
                        return;
                    } catch (IllegalAccessException e) {
                        System.out.println("Erreur d'accès à la méthode " + method.getName()
                                + " : " + e.getMessage());
                        return;
                    }
                    request.setAttribute("return", rez);
                    System.out.println(view);
                    dispatcher.forward(request, response);

                } catch (Exception e) {
                    System.out.println(e.getMessage());

                }
            } else if (method.isAnnotationPresent(ApiRest.class)
                    || class1.getAnnotation(Controlleur.class).type().equals("REST")) {
                try {
                    Object rez;
                    try {
                        rez = method.invoke(o, args);
                    } catch (InvocationTargetException e) {
                        Throwable cause = e.getCause();

                        if (cause instanceof ThrowRedirect redirect) {
                            try {
                                response.sendRedirect(redirect.getPath());
                            } catch (IOException io) {
                                System.out.println(" Erreur lors de la redirecgion : " + io.getMessage());
                            }
                        } else {
                            System.out.println("Erreur lors de l'exécution de la méthode "
                                    + method.getName() + " : "
                                    + (cause != null ? cause.getMessage() : e.getMessage()));
                        }
                        return;
                    }

                    Gson gson = new Gson();
                    String json = gson.toJson(rez);

                    response.setContentType("application/json");
                    response.getWriter().println(json);
                }

                catch (IllegalAccessException e) {
                    System.out.println("Erreur d'accès à la méthode " + method.getName()
                            + " : " + e.getMessage());
                } catch (IOException e) {
                    System.out.println("Erreur lors de l'écriture de la réponse REST : "
                            + e.getMessage());
                }
            }

            else {
                try {
                    method.invoke(o, args);
                } catch (InvocationTargetException e) {
                    Throwable cause = e.getCause();

                    if (cause instanceof ThrowRedirect redirect) {
                        try {
                            response.sendRedirect(redirect.getPath());
                        } catch (IOException io) {
                            System.out.println(" Erreur lors de la redirecgion : " + io.getMessage());
                        }
                    } else {
                        System.out.println("Erreur lors de l'exécution de la méthode "
                                + method.getName() + " : "
                                + (cause != null ? cause.getMessage() : e.getMessage()));
                    }
                    return;
                } catch (IllegalAccessException accessEx) {
                    System.out.println("Erreur d'accès à la méthode " + method.getName()
                            + " : " + accessEx.getMessage());
                }
            }
        }

    }

    private Object[] getRequestParameters(HttpServletRequest request, Parameter[] params)
            throws InnerRequestException, FrameworkException4061 {
        Object[] args = new Object[params.length];

        for (int i = 0; i < params.length; i++) {
            Parameter parameter = params[i];
            if (parameter.isAnnotationPresent(Param.class) && parameter.isAnnotationPresent(ObjectParam.class)) {
                System.out.println("annonte 2 fois= : " + parameter.getName() + " ......\n\n\n\n\n\n\n\n ");
                continue;
            }
            Param param = parameter.getAnnotation(Param.class);
            ObjectParam objectParam = parameter.getAnnotation(ObjectParam.class);

            if (param != null && objectParam == null) {
                String value = request.getParameter(param.value());
                if (value == null) {
                    throw new InnerRequestException("Parametre de requete manquant : " + param.value());
                }
                try {
                    args[i] = FrameworkUtils.castRequestParameter(value, parameter.getType());

                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Valeur invalide pour le parametre " + param.value(), e);
                } catch (InnerRequestException e) {
                    throw new InnerRequestException("erreur sur leject  cast du : " + param.value(), e);
                }

            } else if (param == null && objectParam != null) {
                Class<?> paramClass = parameter.getType();
                Object p = null;

                try {
                    p = paramClass.getDeclaredConstructor().newInstance();
                    bindObjectParamter(request, p, objectParam.prefix());
                    args[i] = p;

                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }

            } else if (parameter.getType() == SessionMapping.class) {
                SessionMapping p = getBeanSession(request.getSession());
                args[i] = p;
                System.out.println(args[i].getClass());
                continue;
            }

            else {
                throw new InnerRequestException("Le parametre " + parameter.getName()
                        + " doit etre annote avec @Param");
            }
        }

        return args;

    }

    private void bindObjectParamter(HttpServletRequest request, Object parameter, String suffix) {
        if (FrameworkUtils.containsValueFor(request, suffix).length == 0) {
            return;
        }

        Field[] fields = parameter.getClass().getDeclaredFields();
        for (Field f : fields) {
            String parameterValue = null;
            String childsuffix = f.getName().toLowerCase();
            parameterValue = request.getParameter(suffix + "." + childsuffix);
            f.setAccessible(true);

            if (FrameworkUtils.likePrimitive(f.getType())) {
                if (request.getParameter(suffix + "." + childsuffix) == null) {
                    continue;
                }
                try {
                    f.set(parameter, FrameworkUtils.castRequestParameter(parameterValue, f.getType()));

                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            } else {
                Object value = null;
                if (FrameworkUtils.containsValueFor(request, suffix + "." + childsuffix).length == 0) {
                    continue;
                }

                try {
                    value = f.get(parameter);
                    if (value == null) {
                        value = f.getType().getDeclaredConstructor().newInstance();
                        f.set(parameter, value);
                    }
                    bindObjectParamter(request, value, suffix + "." + childsuffix);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }

            }

        }
    }

    private String getRequestURI(HttpServletRequest request) {
        return request.getRequestURI().replace(request.getContextPath() + "/", "");
    }

    private Object getBeanInstanceOf(Class<?> classe) {
        ServletContext context = this.getServletContext();
        Object o = null;
        o = context.getAttribute(classe.getName());
        if (o != null) {
            return o;
        } else {
            try {
                o = classe.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                System.out.println(e.getMessage());
                System.out.println(e.getMessage());
                return null;
            }
            context.setAttribute(classe.getName(), o);
            return o;
        }
    }

    private SessionMapping getBeanSession(HttpSession session) {
        SessionMapping p;
        p = (SessionMapping) getServletContext().getAttribute(session.getId());
        if (p == null) {
            p = new SessionMapping(session);
            getServletContext().setAttribute(session.getId(), p);
        }
        return p;
    }
}