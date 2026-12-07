
package listener;

import dao.ProduitDao;
import dao.ProduitDaoJdbc;
import dao.VenteDao;
import dao.VenteDaoJdbc;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {

        ServletContext context = event.getServletContext();

        ProduitDao produitDao = new ProduitDaoJdbc();
        VenteDao venteDao = new VenteDaoJdbc();

        context.setAttribute("produitDao", produitDao);
        context.setAttribute("venteDao", venteDao);
    }
}
