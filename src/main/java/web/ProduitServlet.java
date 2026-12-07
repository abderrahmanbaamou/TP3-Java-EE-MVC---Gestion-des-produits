
package web;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import dao.ContrainteException;
import dao.ProduitDao;
import model.Produit;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDao dao;

    @Override
    public void init() {
        dao = (ProduitDao) getServletContext()
            .getAttribute("produitDao");
    }

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("nouveau".equals(action)) {

            request.getRequestDispatcher(
                "/WEB-INF/views/produits/form.jsp"
            ).forward(request, response);

        } else if ("modifier".equals(action)) {

            try {
                long id = Long.parseLong(request.getParameter("id"));

                Optional<Produit> produit = dao.trouverParId(id);

                if (!produit.isPresent()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                request.setAttribute("produit", produit.get());

                request.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
                ).forward(request, response);

            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }

        } else {

            String motCle = request.getParameter("motCle");
            String tri = request.getParameter("tri");

            request.setAttribute(
                "produits",
                dao.rechercher(motCle, tri)
            );

            request.setAttribute("motCle", motCle);
            request.setAttribute("tri", tri);

            request.getRequestDispatcher(
                "/WEB-INF/views/produits/list.jsp"
            ).forward(request, response);
        }
    }

    @Override
    protected void doPost(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("supprimer".equals(action)) {

            try {
                long id = Long.parseLong(request.getParameter("id"));

                dao.supprimer(id);

                request.getSession().setAttribute(
                    "flash", "Produit supprimé avec succès"
                );

            } catch (ContrainteException e) {

                request.getSession().setAttribute(
                    "flash", e.getMessage()
                );

            } catch (NumberFormatException e) {

                request.getSession().setAttribute(
                    "flash", "Identifiant invalide"
                );
            }

            response.sendRedirect(
                request.getContextPath() + "/produits"
            );

            return;
        }

        Map<String, String> erreurs = new HashMap<>();

        String idParam = request.getParameter("id");
        String nom = request.getParameter("nom");
        String description = request.getParameter("description");
        String prixParam = request.getParameter("prix");
        String stockParam = request.getParameter("stock");

        if (nom == null || nom.trim().length() < 2
                || nom.trim().length() > 50) {
            erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères");
        }

        if (description != null && description.length() > 255) {
            erreurs.put("description", "Maximum 255 caractères");
        }

        BigDecimal prix = null;

        try {
            prix = new BigDecimal(prixParam);

            if (prix.compareTo(BigDecimal.ZERO) <= 0
                    || prix.scale() > 2
                    || prix.precision() > 10) {
                erreurs.put("prix", "Le prix doit être positif et avoir au maximum 2 décimales");
            }

        } catch (Exception e) {
            erreurs.put("prix", "Prix invalide");
        }

        int stock = 0;

        try {
            if (stockParam != null && !stockParam.trim().isEmpty()) {
                stock = Integer.parseInt(stockParam);

                if (stock < 0) {
                    erreurs.put("stock", "Le stock doit être positif ou égal à zéro");
                }
            }
        } catch (NumberFormatException e) {
            erreurs.put("stock", "Stock invalide");
        }

        if (!erreurs.isEmpty()) {

            request.setAttribute("erreurs", erreurs);
            request.setAttribute("nom", nom);
            request.setAttribute("description", description);
            request.setAttribute("prix", prixParam);
            request.setAttribute("stock", stockParam);
            request.setAttribute("id", idParam);

            request.getRequestDispatcher(
                "/WEB-INF/views/produits/form.jsp"
            ).forward(request, response);

            return;
        }

        try {

            if (idParam == null || idParam.trim().isEmpty()) {

                Produit produit = new Produit(
                    0L,
                    nom.trim(),
                    description,
                    prix,
                    stock
                );

                dao.creer(produit);

                request.getSession().setAttribute(
                    "flash", "Produit ajouté avec succès"
                );

            } else {

                long id = Long.parseLong(idParam);

                Produit produit = new Produit(
                    id,
                    nom.trim(),
                    description,
                    prix,
                    stock
                );

                dao.modifier(produit);

                request.getSession().setAttribute(
                    "flash", "Produit modifié avec succès"
                );
            }

            response.sendRedirect(
                request.getContextPath() + "/produits"
            );

        } catch (NumberFormatException e) {

            request.setAttribute("erreurs", erreurs);
            request.setAttribute("erreurGenerale", "Identifiant invalide");

            request.getRequestDispatcher(
                "/WEB-INF/views/produits/form.jsp"
            ).forward(request, response);
        }
    }
}
 