<%-- 
    Document   : Details of verify user
    Author     : Ankush kumar
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>
<script type="text/javascript">
	$(document).ready(function() {
		$('#userTableVerify').DataTable({
			"pagingType" : "full_numbers"
		});
	});
</script>

<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content" style="width: 40%;">
			<div class="base-container">
				<br>
				<p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="btn btn-success"
					style="margin-left: 45%; margin-bottom: 5%; cursor: pointer;"
					onclick="document.getElementById('myModal').style.display='none'">
					<p class="h5" style="font-family: cambria; text-align: center;">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>

<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 150px; top: 15px; margin-left: 435px;">
		<div class="modal-header" style="background-color: #387403;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none'"
				style="color: #FFFFFF; margin-left: 385px; cursor: pointer;">&times;</span>
		</div>
		<p style="text-align: center; color: #ffffff;" class="h3 mt-3"
			id="authContentPara"></p>

	</div>
</div>

<jsp:include page="../tiles/userVerifySubMenu.jsp" />



<p class="h2" style="text-align: center; color: #567080;">Verify
	User Details</p>
<div class="form-style-8">


	<table id="userTableVerify" class="display" style="width: 100%">
		<thead
			style="font-size: 15px; background-color: #2874A6; white-space: nowrap;">
			<tr style="color: white">
				<th>District</th>
				<th>Sub-District</th>
				<th>User-Id</th>
				<th>Date</th>
				<th>Approve</th>
				<th>Reject</th>
			</tr>
		</thead>
		<tbody id="tbody" style="background: #e6f2ff;">
			<c:forEach items="${allData}" var="data">
				<tr>
					<td>${district}</td>
					<td>${subDistrict}</td>
					<td>${userId}</td>
					<td>${data.date}</td>
					<td>${data.neelApprove}</td>
					<td>${data.neelReject}</td>
			</c:forEach>
		</tbody>
	</table>
	<a class="nav-link" href="${pageContext.request.contextPath}/generateForUserDetails?district=${district}&subDistrict=${subDistrict}&userId=${userId} ">
						<input class="btn btn-success" type="button" 
							value="Verify User Report" ></a>
</div>

