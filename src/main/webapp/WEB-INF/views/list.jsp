<%@ page contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1><c:out value="${usersMode ? 'Utilisateurs' : 'Produits'}"/></h1>
<c:url var="newUrl" value="${path}"><c:param name="action" value="new"/></c:url><a href="${newUrl}">Ajouter</a>
<form method="get" action="<c:url value='${path}'/>"><label>Recherche <input name="q" value="<c:out value='${param.q}'/>" placeholder="<c:out value="${usersMode ? 'Email' : 'Référence ou nom'}"/>"></label><button>Filtrer</button></form>
<table><thead><tr><th>Nom</th><th><c:out value="${usersMode ? 'Email' : 'Référence'}"/></th><c:if test="${!usersMode}"><th>Prix</th></c:if><th>Actions</th></tr></thead>
<tbody><c:forEach var="item" items="${rows}"><tr><td><c:out value="${item.name}"/></td>
<td><c:out value="${usersMode ? item.email : item.sku}"/></td>
<c:if test="${!usersMode}"><td><c:out value="${item.price}"/></td></c:if>
<td><c:url var="editUrl" value="${path}"><c:param name="action" value="edit"/><c:param name="id" value="${item.id}"/></c:url>
<a href="${editUrl}">Modifier</a><form method="post" action="<c:url value='${path}'/>">
<input type="hidden" name="id" value="${item.id}"><button name="action" value="delete">Supprimer</button></form></td></tr></c:forEach></tbody></table>
<%@ include file="footer.jspf" %>
