
package dao;

import java.util.List;
import model.Produit;

public class TestConnexion {

    public static void main(String[] args) {

        try {
            ProduitDaoJdbc dao = new ProduitDaoJdbc();

            List<Produit> produits = dao.rechercher("", "nom");

            System.out.println("Recherche réussie !");
            System.out.println("Nombre de produits : " + produits.size());

            for (Produit p : produits) {
                System.out.println(
                    p.getId() + " - " +
                    p.getNom() + " - " +
                    p.getPrix()
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
