
package dao;

import java.util.*;
import model.Produit;

public class ProduitDaoMemoire implements ProduitDao {

    private final Map<Long, Produit> produits = new HashMap<>();
    private long compteur = 1;

    @Override
    public synchronized List<Produit> trouverTous() {
        return new ArrayList<>(produits.values());
    }

    @Override
    public synchronized List<Produit> rechercher(String motCle, String tri) {

        String recherche = motCle == null ? "" : motCle.toLowerCase();

        List<Produit> resultat = new ArrayList<>();

        for (Produit p : produits.values()) {
            if (p.getNom().toLowerCase().contains(recherche)
                    || (p.getDescription() != null
                    && p.getDescription().toLowerCase().contains(recherche))) {
                resultat.add(p);
            }
        }

        Comparator<Produit> comparateur;

        switch (tri == null ? "nom" : tri) {
            case "prix":
                comparateur = Comparator.comparing(Produit::getPrix);
                break;

            case "prix_desc":
                comparateur = Comparator.comparing(Produit::getPrix).reversed();
                break;

            case "stock":
                comparateur = Comparator.comparingInt(Produit::getStock);
                break;

            default:
                comparateur = Comparator.comparing(
                    Produit::getNom,
                    String.CASE_INSENSITIVE_ORDER
                );
        }

        resultat.sort(comparateur);

        return resultat;
    }

    @Override
    public synchronized Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public synchronized Produit creer(Produit produit) {

        long id = compteur++;

        Produit nouveau = new Produit(
            id,
            produit.getNom(),
            produit.getDescription(),
            produit.getPrix(),
            produit.getStock()
        );

        produits.put(id, nouveau);

        return nouveau;
    }

    @Override
    public synchronized void modifier(Produit produit) {

        if (!produits.containsKey(produit.getId())) {
            throw new DonneesException("Produit introuvable");
        }

        produits.put(produit.getId(), produit);
    }

    @Override
    public synchronized void supprimer(long id) {
        produits.remove(id);
    }
}
