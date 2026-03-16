<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page contentType="text/html; charset=UTF-8"%>

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/activitiesHistory.js'/>"></script>

<script type="text/javascript">
	$(document).ready(function() {
		$('#scanningTable').DataTable({
			"pagingType" : "full_numbers",
			'order' : []
		});
	});

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}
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
			<p class="font-weight-bold h3">Daily Progress Report</p>
		</div>
	</div>

	<hr>
	<div class="row">
		<div class="col-12 text-center">
			<div id="loaderG" style="display: none;">
				<img
					src="${pageContext.request.contextPath}/staticResources/images/ajax-loader (1).gif" />
				<p id="showNumber" class="h3">Please wait...</p>
			</div>
		</div>
	</div>
	<div class="row mt-5">

		<div class="col-12 ">
			<table class="table table-responsive" id="scanningTable">
				<thead class="bgTd text-white">
					<tr >
					    <th rowspan="3" style="vertical-align : middle;text-align:center;" >District Name</th>
						<th rowspan="3" style="vertical-align : middle;text-align:center;">Sub-District Name</th>
						<th colspan="1" scope="colgroup" style="text-align: center;">Data Entry</th>
						<th colspan="3" scope="colgroup" style="text-align: center;">Verification Status By IGRS</th>
						<th colspan="3" scope="colgroup" style="text-align: center;">Rejection Status By IGRS</th>
						<th rowspan="2" style="vertical-align : middle;text-align:center;">Total No.s of Pages Over Portal</th>
					</tr>
					<tr>
                        <th colspan="1" scope="colgroup" style="text-align: center;">Total Data Entry Done Over Portal</th>
						<th colspan="2" scope="colgroup" style="vertical-align : middle;text-align:center;">Total Verification Done By IGRS Department</th>
						<th colspan="1" scope="colgroup" style="text-align: center;">Previous Day Verification Done By IGRS Department</th>
						<th colspan="2" scope="colgroup" style="vertical-align : middle;text-align:center;">Total Rejection Done By IGRS Department</th>
						<th colspan="1" scope="colgroup" style="text-align: center;">Previous Day Rejection Done By IGRS Department</th>
					</tr>
					<tr>
						<th>Documents In No.s</th>
						<th>Documents In No.s</th>
						<th>Documents In %</th>
						<th>Documents In No.s</th>
						<th>Documents In No.s</th>
						<th>Documents In %</th>
						<th>Documents In No.s</th>
						<th>Pages In No.s</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${dailyProgressData}" var="record">
						<tr>
							<td >${record.districtName}</td>
							<td >${record.subDistrictName}</td>
							<td >${record.fileCount}</td>
							<td >${record.approvedCount}</td>
							<td >${record.approvedPercentageByIgrs}</td>
							<td >${record.yesterdayApprovedFiles}</td>
							<td >${record.rejectedCount}</td>
							<td >${record.rejectPercentageByIgrs}</td>
							<td >${record.yesterdayRejectedFiles}</td>
							<td >${record.totalPageCount}</td>
						</tr>
					</c:forEach>

				</tbody>
			</table>
		</div>
	</div>
	<div class="row mt-3">
		<div class="col-12">
			<a
				href="${pageContext.request.contextPath}/downloadDailyProgressReport"
				class="btn btn-primary">Export To Excel</a>
		</div>
	</div>
</div>
<style>
.modal-content {
	width: 35%;
	height: 150px;
	top: -100px !important;
	margin: 10% 32%;
}

.modal-header {
	background-color: #387403;
	height: inherit;
}

.bgTd {
	background-color: #54a5eb;
}



table>*>tr>* {
	border: 1px inset #bbb;
}

table {border-collapse:collapse; table-layout:fixed; width:200px;border: 1px outset #bbb;}

       table td { width:100px; word-wrap:break-word;}


/* Right-align budget numbers in the first column: */
table>tbody>tr>td:first-child {
	text-align: center;
}
</style>
