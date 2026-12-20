package edu.mlia.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.hibernate.exception.ConstraintViolationException;

@WebServlet(urlPatterns={"/users","/products"})
public class CatalogueServlet extends HttpServlet {
    private final UserDao users=new UserDao();
    private final ProductDao products=new ProductDao();

    @Override
    protected void doGet(HttpServletRequest request,HttpServletResponse response) throws ServletException,IOException {
        boolean user="/users".equals(request.getServletPath());
        request.setAttribute("usersMode",user);
        request.setAttribute("path",request.getServletPath());
        try {
            String action=request.getParameter("action");
            if ("new".equals(action) || "edit".equals(action)) {
                Object row="edit".equals(action) ? Database.transaction(getServletContext(),session -> {
                    long id=id(request);
                    if(user) return users.get(session,id).orElseThrow();
                    return products.get(session,id).orElseThrow();
                }) : null;
                request.setAttribute("record",row);
                request.getRequestDispatcher("/WEB-INF/views/form.jsp").forward(request,response);
                return;
            }
            String q=request.getParameter("q");
            request.setAttribute("rows",Database.transaction(getServletContext(),session -> {
                boolean noFilter=q==null || q.isBlank();
                if(user) return noFilter ? users.list(session) : users.byEmail(session,q.strip());
                return noFilter ? products.list(session) : products.keyword(session,q.strip());
            }));
            request.getRequestDispatcher("/WEB-INF/views/list.jsp").forward(request,response);
        } catch (NoSuchElementException missing) {
            response.sendError(404);
        } catch (IllegalArgumentException badId) {
            response.sendError(400,"Identifiant invalide.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        boolean user="/users".equals(request.getServletPath());
        try {
            Database.transaction(getServletContext(),session -> {
                boolean deleting="delete".equals(request.getParameter("action"));
                String raw=request.getParameter("id");
                boolean creating=raw==null || raw.isBlank();
                if(deleting) {
                    boolean removed=(user ? users : products).delete(session,id(request));
                    if(!removed) throw new NoSuchElementException();
                } else if(user) {
                    User item=creating ? new User() : users.get(session,id(request)).orElseThrow();
                    item.setName(required(request,"name",100));
                    String email=required(request,"email",254).toLowerCase(Locale.ROOT);
                    if(!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("Adresse invalide.");
                    item.setEmail(email);
                    if(creating) users.save(session,item);
                } else {
                    Product item=creating ? new Product() : products.get(session,id(request)).orElseThrow();
                    item.setName(required(request,"name",100));
                    item.setSku(required(request,"sku",80));
                    BigDecimal price=new BigDecimal(required(request,"price",25));
                    if(price.signum()<0||price.scale()>2||price.precision()-price.scale()>12)
                        throw new IllegalArgumentException("Prix invalide.");
                    item.setPrice(price);
                    if(creating) products.save(session,item);
                }
                return null;
            });
            response.sendRedirect(request.getContextPath()+request.getServletPath());
        } catch (NoSuchElementException missing) {
            response.sendError(404);
        } catch (ConstraintViolationException duplicate) {
            response.sendError(409,"Une fiche utilise déjà cet email ou cette référence.");
        } catch (IllegalArgumentException invalid) {
            response.sendError(400,"Vérifiez les champs du formulaire.");
        }
    }

    private static long id(HttpServletRequest request) {
        String value=request.getParameter("id");
        if(value==null) throw new IllegalArgumentException("Identifiant requis.");
        return Long.parseLong(value);
    }

    private static String required(HttpServletRequest request,String name,int max) {
        String value=request.getParameter(name);
        if(value==null||value.isBlank()||value.length()>max) throw new IllegalArgumentException(name);
        return value.strip();
    }
}
