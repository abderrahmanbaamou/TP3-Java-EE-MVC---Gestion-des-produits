
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Erreur base de données</title>
</head>
<body>

    <h1>Erreur de base de données</h1>

    <p>Une erreur est survenue lors de l'accès aux données.</p>

    <a href="${pageContext.request.contextPath}/produits">
        Retour aux produits
    </a>

</body>
</html>
