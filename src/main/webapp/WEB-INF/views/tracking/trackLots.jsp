<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page contentType="text/html; charset=UTF-8"%>

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/activitiesHistory.js'/>"></script>

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/activitiesHistory.js'/>"></script>
		<script type="text/javascript" src="<c:url value='/staticResources/scripts/tracklogs.js'/>"></script>


<script type="text/javascript">

$("input").removeClass('.clickable-row');
	$(document).ready(function() {
		$('#subDistrictTrackTable').DataTable({
			"pagingType" : "full_numbers"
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
			<h3 class="font-weight-bold">Track Lot District ${district} and
				Sub-District ${subDistrict }</h3>
		</div>
	</div>
	<div class="row">
		<div class="col-12">
			<table class="table table-responsive" id="subDistrictTrackTable">
				<thead>
					<tr>
						<th>Select <input type="checkbox" onclick="selectAllCheckBoxes(this)"></th>
						<th>Year</th>
						<th>File Id</th>
						
						<th>Main Status</th>
						<th>Bulk QC Status</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${trackLotsData}" var="data">
						<tr class=" ">
									<td><input type="checkbox"
											value="${data.lotsId},${data.fileId},${data.mainStatus},${district},${subDistrict }">
									</td>
							<td>${data.lotsId}</td>
							<td>${data.fileId}</td>
							
							<td>${data.mainStatus}</td>
							<td>${data.pageStatus}</td>
						</tr>
					</c:forEach>
				</tbody>
			</table>
		</div>
	</div>
	<div class="row m-2">
		<div class="col-12">
			<a
				href="${pageContext.request.contextPath}/exportTrackIgrsReport?key=lots"
				class="btn btn-primary">Export into Excel</a>
				<a class="btn btn-danger" onclick="statusDiffrence()"><i class='fa fa-refresh fa-spin d-none' id="refreshPage" aria-hidden='true' style='color: blue;'></i> update Status</a>
		</div>
	</div>
</div>
<style>
.bg-edc0c4 {
	background-color: #edc0c4 !important;
}
</style>
