<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page contentType="text/html; charset=UTF-8"%>

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/activitiesHistory.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/tracklogs.js'/>"></script>

<script type="text/javascript">
	$(document).ready(function() {
		$('#subDistrictTrackTable').DataTable({
			pagingType : "full_numbers",
			order : [ [ 0, 'desc' ] ],
		});
	});
</script>

<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 150px; top: 15px;">
		<div class="modal-header"
			style="background-color: #387403; height: 88px; display: contents;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none';"
				style="color: #FFFFFF; cursor: pointer;">&times;</span>
			<p
				style="text-align: center; color: #ffffff; text-decoration: none !important;"
				class="h3" id="authContentPara"></p>
		</div>
	</div>
</div>

<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content" style="width: 40%;">
			<div class="base-container">
				<br>
				<p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="confBtn"
					style="margin-left: 45%; background-color: #009ee5; color: #ffffff;"
					onclick="document.getElementById('myModal').style.display='none'">
					<p class="h6" style="text-align: center;">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>

<div id="txt" class="desktopDisplay" style="display: none;">
	<jsp:include page="../tiles/dashboardSubMenu.jsp" />
</div>

<div class="container form-style-8">
	<div class="row">
		<div class="col-12 text-center">
			<h3 class="font-weight-bold">Track District ${district} and
				Sub-District ${subDistrict }</h3>
		</div>
	</div>
	<div class="row">
		<div class="col-12">

			<table class="table table-responsive table-hover"
				id="subDistrictTrackTable">
				<thead>
					<tr>
						<!-- <th>District</th>-->
						<c:if test="${uId eq 'root' }">
							<th>Select <input type="checkbox"
								onclick="selectAllCheckBoxes(this)"></th>
						</c:if>
						<th>Year</th>
						<c:if test="${uId eq 'root' }">
							<th>NEEL QC</th>
						</c:if>
						<th>IGRS QC</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${trackSubDistrictData}" var="data">
						<tr class=" ${uId eq 'root'?'clickable-row':'' }">

							<c:if test="${uId eq 'root' }">
								<td><input type="checkbox"
									value="${district},${subDistrict },${data.year},"></td>
							</c:if>
							<td
								data-href="${pageContext.request.contextPath}/trackLots?district=${district}&subDistrict=${subDistrict}&lotName=${data.year}">
								${data.year}</td>
							<c:if test="${uId eq 'root' }">
								<td
									data-href="${pageContext.request.contextPath}/trackLots?district=${district}&subDistrict=${subDistrict}&lotName=${data.year}">
									${data.percentageNeel}%</td>
							</c:if>
							<td
								data-href="${pageContext.request.contextPath}/trackLots?district=${district}&subDistrict=${subDistrict}&lotName=${data.year}">
								${data.percentageIgrs}%</td>

						</tr>
					</c:forEach>
				</tbody>
			</table>
		</div>
	</div>
	<div class="row col-12 text-center">
		<div id="loader" style="display: none">
			<img width="100" height="100"
				src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
		</div>
	</div>
	<div class="row m-2">
		<div class="col-12">
			<a
				href="${pageContext.request.contextPath}/exportTrackIgrsReport?key=SubDistrict"
				class="btn btn-primary">Export into Excel</a>
			<c:if test="${uId eq 'root' }">
				<a class="btn btn-danger" onclick="statusDiffrenceBulk()"><i
					class='fa fa-refresh fa-spin d-none' id="refreshPage"
					aria-hidden='true' style='color: blue;'></i> update Status</a>
			</c:if>
		</div>
	</div>


</div>
<script>
	$("td").on('click', function() {

		if (!$(this).index()) {
			return;
		} else {
			window.location = $(this).data("href");
		}
	});

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}
</script>
<style>
.clickable-row:hover {
	cursor: pointer;
}
</style>