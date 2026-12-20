<%@ page contentType="text/html; charset=UTF-8" %>
<%@ include file="header.jspf" %>
<h1><c:out value="${empty record ? 'Créer une fiche' : 'Modifier la fiche'}"/></h1>
<form method="post" action="<c:url value='${path}'/>">
<input type="hidden" name="id" value="<c:out value='${record.id}'/>">
<label>Nom<input required name="name" maxlength="100" value="<c:out value='${record.name}'/>"></label>
<c:choose><c:when test="${usersMode}"><label>Email<input type="email" required name="email" value="<c:out value='${record.email}'/>"></label></c:when>
<c:otherwise><label>Référence<input name="sku" required value="<c:out value='${record.sku}'/>"></label>
<label>Prix<input name="price" required type="number" min="0" step="0.01" value="<c:out value='${record.price}'/>"></label></c:otherwise></c:choose>
<button>Enregistrer</button>
</form>
<%@ include file="footer.jspf" %>
