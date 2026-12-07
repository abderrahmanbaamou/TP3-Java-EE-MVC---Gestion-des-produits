
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {

        String updateSql =
            "UPDATE produit SET stock = stock - ?"
            + " WHERE id = ? AND stock >= ?";

        String insertSql =
            "INSERT INTO vente (produit_id, quantite, prix_unitaire)"
            + " SELECT id, ?, prix FROM produit WHERE id = ?";

        try (Connection cn = FabriqueConnexion.getConnexion()) {

            cn.setAutoCommit(false);

            try {

                int lignes;

                try (PreparedStatement ps = cn.prepareStatement(updateSql)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);

                    lignes = ps.executeUpdate();
                }

                if (lignes == 0) {
                    throw new StockInsuffisantException(
                        "Stock insuffisant ou produit introuvable"
                    );
                }

                try (PreparedStatement ps = cn.prepareStatement(insertSql)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);

                    ps.executeUpdate();
                }

                cn.commit();

            } catch (Exception e) {

                try {
                    cn.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }

                throw new DonneesException("Erreur pendant la vente", e);
            }

        } catch (SQLException e) {
            throw new DonneesException("Erreur de connexion pendant la vente", e);
        }
    }
}
