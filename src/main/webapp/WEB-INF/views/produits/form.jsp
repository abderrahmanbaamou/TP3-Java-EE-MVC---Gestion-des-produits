
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Formulaire produit</title>
</head>
<body>

<h1>
    <c:choose>
        <c:when test="${not empty produit}">Modifier un produit</c:when>
        <c:otherwise>Ajouter un produit</c:otherwise>
    </c:choose>
</h1>

<form method="post"
      action="${pageContext.request.contextPath}/produits">

    <input type="hidden"
           name="id"
           value="<c:out value='${not empty produit ? produit.id : id}'/>">

    <p>
        <label>Nom :</label>

        <input type="text"
               name="nom"
               maxlength="50"
               value="<c:out value='${not empty produit ? produit.nom : nom}'/>">

        <span style="color:red">
            <c:out value="${erreurs.nom}"/>
        </span>
    </p>

    <p>
        <label>Description :</label>

        <textarea name="description"
                  maxlength="255"><c:out value="${not empty produit ? produit.description : description}"/></textarea>

        <span style="color:red">
            <c:out value="${erreurs.description}"/>
        </span>
    </p>

    <p>
        <label>Prix :</label>

        <input type="number"
               name="prix"
               step="0.01"
               min="0.01"
               value="<c:out value='${not empty produit ? produit.prix : prix}'/>">

        <span style="color:red">
            <c:out value="${erreurs.prix}"/>
        </span>
    </p>

    <p>
        <label>Stock :</label>

        <input type="number"
               name="stock"
               min="0"
               value="<c:out value='${not empty produit ? produit.stock : stock}'/>">

        <span style="color:red">
            <c:out value="${erreurs.stock}"/>
        </span>
    </p>

    <button type="submit">Enregistrer</button>

</form>

<p>
    <a href="${pageContext.request.contextPath}/produits">
        Retour à la liste
    </a>
</p>

</body>
</html>
