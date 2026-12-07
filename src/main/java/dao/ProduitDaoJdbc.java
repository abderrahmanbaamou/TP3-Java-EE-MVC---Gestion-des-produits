
package dao;

import java.sql.*;
import java.util.*;
import model.Produit;

public class ProduitDaoJdbc implements ProduitDao {

    private static final String COLONNES =
        "id, nom, description, prix, stock";

    private Produit versProduit(ResultSet rs) throws SQLException {

        return new Produit(
            rs.getLong("id"),
            rs.getString("nom"),
            rs.getString("description"),
            rs.getBigDecimal("prix"),
            rs.getInt("stock")
        );
    }

    @Override
    public List<Produit> trouverTous() {

        String sql = "SELECT " + COLONNES + " FROM produit ORDER BY nom";

        List<Produit> produits = new ArrayList<>();

        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                produits.add(versProduit(rs));
            }

            return produits;

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la récupération des produits", e);
        }
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {

        String colonne;

        switch (tri == null ? "nom" : tri) {
            case "prix":
                colonne = "prix ASC";
                break;

            case "prix_desc":
                colonne = "prix DESC";
                break;

            case "stock":
                colonne = "stock ASC";
                break;

            default:
                colonne = "nom ASC";
        }

        String sql = "SELECT " + COLONNES
            + " FROM produit"
            + " WHERE LOWER(nom) LIKE LOWER(?)"
            + " OR LOWER(COALESCE(description, '')) LIKE LOWER(?)"
            + " ORDER BY " + colonne;

        List<Produit> produits = new ArrayList<>();

        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String recherche = "%" + (motCle == null ? "" : motCle) + "%";

            ps.setString(1, recherche);
            ps.setString(2, recherche);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produits.add(versProduit(rs));
                }
            }

            return produits;

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche des produits", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {

        String sql = "SELECT " + COLONNES + " FROM produit WHERE id = ?";

        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(versProduit(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche du produit", e);
        }
    }

    @Override
    public Produit creer(Produit produit) {

        String sql = "INSERT INTO produit (nom, description, prix, stock)"
            + " VALUES (?, ?, ?, ?)";

        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    produit.setId(rs.getLong(1));
                }
            }

            return produit;

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la création du produit", e);
        }
    }

    @Override
    public void modifier(Produit produit) {

        String sql = "UPDATE produit SET nom = ?, description = ?,"
            + " prix = ?, stock = ? WHERE id = ?";

        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());

            int lignes = ps.executeUpdate();

            if (lignes == 0) {
                throw new DonneesException("Produit introuvable");
            }

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la modification du produit", e);
        }
    }

    @Override
    public void supprimer(long id) {

        String sql = "DELETE FROM produit WHERE id = ?";

        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {

            if ("23503".equals(e.getSQLState())) {
                throw new ContrainteException(
                    "Impossible de supprimer ce produit car il possède des ventes",
                    e
                );
            }

            throw new DonneesException("Erreur lors de la suppression du produit", e);
        }
    }
}
