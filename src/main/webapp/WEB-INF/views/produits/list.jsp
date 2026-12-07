
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Liste des produits</title>
</head>
<body>

<h1>Gestion des produits</h1>

<c:if test="${not empty sessionScope.flash}">
    <p><c:out value="${sessionScope.flash}"/></p>
    <c:remove var="flash" scope="session"/>
</c:if>

<form method="get" action="${pageContext.request.contextPath}/produits">

    <input type="text"
           name="motCle"
           value="<c:out value='${motCle}'/>"
           placeholder="Rechercher un produit">

    <select name="tri">
        <option value="nom" ${tri == 'nom' ? 'selected' : ''}>Nom</option>
        <option value="prix" ${tri == 'prix' ? 'selected' : ''}>Prix croissant</option>
        <option value="prix_desc" ${tri == 'prix_desc' ? 'selected' : ''}>Prix décroissant</option>
        <option value="stock" ${tri == 'stock' ? 'selected' : ''}>Stock</option>
    </select>

    <button type="submit">Rechercher</button>
</form>

<p>
    <a href="${pageContext.request.contextPath}/produits?action=nouveau">
        Ajouter un produit
    </a>
</p>

<table border="1" cellpadding="8">

    <thead>
        <tr>
            <th>ID</th>
            <th>Nom</th>
            <th>Description</th>
            <th>Prix</th>
            <th>Stock</th>
            <th>Actions</th>
            <th>Vente</th>
        </tr>
    </thead>

    <tbody>

        <c:forEach var="p" items="${produits}">

            <tr>
                <td><c:out value="${p.id}"/></td>
                <td><c:out value="${p.nom}"/></td>
                <td><c:out value="${p.description}"/></td>

                <td>
                    <fmt:formatNumber value="${p.prix}"
                                      minFractionDigits="2"/>
                </td>

                <td>
                    <c:choose>
                        <c:when test="${p.stock == 0}">
                            <span style="color:red">Rupture de stock</span>
                        </c:when>
                        <c:otherwise>
                            <c:out value="${p.stock}"/>
                        </c:otherwise>
                    </c:choose>
                </td>

                <td>
                    <a href="${pageContext.request.contextPath}/produits?action=modifier&id=${p.id}">
                        Modifier
                    </a>

                    <form method="post"
                          action="${pageContext.request.contextPath}/produits">

                        <input type="hidden" name="action" value="supprimer">
                        <input type="hidden" name="id" value="${p.id}">

                        <button type="submit">Supprimer</button>
                    </form>
                </td>

                <td>
                    <form method="post"
                          action="${pageContext.request.contextPath}/ventes">

                        <input type="hidden"
                               name="produitId"
                               value="${p.id}">

                        <input type="number"
                               name="quantite"
                               min="1"
                               max="${p.stock}"
                               required>

                        <button type="submit"
                                ${p.stock == 0 ? 'disabled' : ''}>
                            Vendre
                        </button>
                    </form>
                </td>
            </tr>

        </c:forEach>

        <c:if test="${empty produits}">
            <tr>
                <td colspan="7">Aucun produit trouvé</td>
            </tr>
        </c:if>

    </tbody>

</table>

<p>
    <a href="${pageContext.request.contextPath}/dashboard">
        Retour au dashboard
    </a>
</p>

</body>
</html>
