package br.com.framework.core;

import br.com.framework.annotations.Controller;
import br.com.framework.annotations.DeleteMapping;
import br.com.framework.annotations.GetMapping;
import br.com.framework.annotations.PostMapping;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class Roteador {

    private final Map<String, EntradaRota> rotas = new HashMap<>();

    private static class EntradaRota {
        Object instancia;
        Method metodo;
        String padraoUrl;

        EntradaRota(Object instancia, Method metodo, String padraoUrl) {
            this.instancia = instancia;
            this.metodo = metodo;
            this.padraoUrl = padraoUrl;
        }
    }

    public void registrar(Object controller) {
        Class<?> classe = controller.getClass();

        if (!classe.isAnnotationPresent(Controller.class)) {
            throw new IllegalArgumentException(classe.getSimpleName() + " não tem @Controller.");
        }

        for (Method metodo : classe.getDeclaredMethods()) {
            if (metodo.isAnnotationPresent(GetMapping.class)) {
                String caminho = metodo.getAnnotation(GetMapping.class).value();
                rotas.put("GET " + caminho, new EntradaRota(controller, metodo, caminho));
                System.out.println("  GET  " + caminho + " -> " + metodo.getName() + "()");
            }

            if (metodo.isAnnotationPresent(PostMapping.class)) {
                String caminho = metodo.getAnnotation(PostMapping.class).value();
                rotas.put("POST " + caminho, new EntradaRota(controller, metodo, caminho));
                System.out.println("  POST  " + caminho + " -> " + metodo.getName() + "()");
            }

            if (metodo.isAnnotationPresent(DeleteMapping.class)) {
                String caminho = metodo.getAnnotation(DeleteMapping.class).value();
                rotas.put("DELETE " + caminho, new EntradaRota(controller, metodo, caminho));
                System.out.println("  DELETE  " + caminho + " -> " + metodo.getName() + "()");
            }
        }
    }

    public HttpResponse processar(HttpRequest req) {
        String chaveExata = req.getMethod() + " " + req.getPath();

        if (rotas.containsKey(chaveExata)) {
            return invocar(rotas.get(chaveExata), req);
        }

        for (Map.Entry<String, EntradaRota> entry : rotas.entrySet()) {
            EntradaRota entrada = entry.getValue();
            if (matchComParametro(req, entrada)) {
                return invocar(entrada, req);
            }
        }

        return HttpResponse.notFound("{\"erro\":\"rota não encontrada: " + req.getMethod() + " " + req.getPath() + "\"}");
    }

    public boolean matchComParametro(HttpRequest req, EntradaRota entrada) {
        String[] partesPadrao = entrada.padraoUrl.split("/");
        String[] partesUrl = req.getPath().split("/");

        if (partesPadrao.length != partesUrl.length) return false;

        String metodoHttp = "";
        if (entrada.metodo.isAnnotationPresent(GetMapping.class)) metodoHttp = "GET";
        if (entrada.metodo.isAnnotationPresent(PostMapping.class)) metodoHttp = "POST";
        if (entrada.metodo.isAnnotationPresent(DeleteMapping.class)) metodoHttp = "DELETE";

        if (!metodoHttp.equals(req.getMethod())) return false;

        for (int i = 0; i < partesPadrao.length; i++) {
            String segmento = partesPadrao[i];

            if (segmento.startsWith("{") && segmento.endsWith("}")) {
                String nomeParam = segmento.substring(1, segmento.length() - 1);
                req.addPathParams(nomeParam, partesUrl[i]);
            } else if (!segmento.equals(partesUrl[i])) {
                return false;
            }
        }

        return true;
    }

    private HttpResponse invocar(EntradaRota entrada, HttpRequest req) {
        try {
            Class<?>[] parametros = entrada.metodo.getParameterTypes();

            Object resultado;
            if (parametros.length == 0) {
                resultado = entrada.metodo.invoke(entrada.instancia);
            } else if (parametros.length == 1 && parametros[0] == HttpRequest.class) {
                resultado = entrada.metodo.invoke(entrada.instancia, req);
            } else {
                return HttpResponse.badRequest("{\"erro\":\"assinatura de método inválida\"}");
            }

            if (resultado instanceof HttpResponse) {
                return (HttpResponse) resultado;
            }

            return HttpResponse.badRequest("{\"erro\":\"método não retornou HttpResponse\"}");
        } catch (Exception e) {
            System.out.println("Erro ao invocar método: " + e.getMessage());
            return HttpResponse.badRequest("{\"erro\":\"erro interno\"}");
        }
    }
}
