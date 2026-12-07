
package web;

import java.io.IOException;

import dao.VenteDao;
import dao.StockInsuffisantException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao venteDao;

    @Override
    public void init() {
        venteDao = (VenteDao) getServletContext()
            .getAttribute("venteDao");
    }

    @Override
    protected void doPost(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {

            long produitId = Long.parseLong(
                request.getParameter("produitId")
            );

            int quantite = Integer.parseInt(
                request.getParameter("quantite")
            );

            if (quantite <= 0) {
                throw new IllegalArgumentException();
            }

            venteDao.vendre(produitId, quantite);

            request.getSession().setAttribute(
                "flash",
                "Vente effectuée avec succès"
            );

        } catch (StockInsuffisantException e) {

            request.getSession().setAttribute(
                "flash",
                "Stock insuffisant ou produit introuvable"
            );

        } catch (IllegalArgumentException e)  {

            request.getSession().setAttribute(
                "flash",
                "Quantité invalide"
            );
        }

        response.sendRedirect(
            request.getContextPath() + "/produits"
        );
    }
}
