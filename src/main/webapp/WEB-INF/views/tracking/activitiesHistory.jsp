<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page contentType="text/html; charset=UTF-8"%>


<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/activitiesHistory.js'/>"></script>

<script type="text/javascript">
	$(document).ready(function() {
		$('#activitiesTable').DataTable({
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
		<div class="col-12">
			<p class="text-danger" style="text-decoration: none !important;">You
				can only freeze once a day**</p>
		</div>
	</div>
	<div class="row">
		<div class="col-2">
			<a onclick="freezeActivite()" id="freezeActiviteButton" href="#"
				class="btn btn-danger btn-sm"> <i id="freezeActiviteIcon"
				class="" style="font-size: 16px;"></i>Freeze Today Record
			</a>
			<c:if test="${uId eq 'root' }">
				<a href="${pageContext.request.contextPath}/freezeActiviesExport"
					class="btn btn-primary btn-sm my-2"> <i class=""
					style="font-size: 16px;"></i>Generate All Record
				</a>
			</c:if>
		</div>

		<div class="col-7 text-center">
			<h3>History Of Freeze Data:</h3>
		</div>
	</div>

	<div class="row mt-5">
		<%-- <diV class="col-4">
			<label for="select">Select Freeze 1st Date: </label> <select
				class="form-select" id="historyDate1" aria-label="date select">
				<option value="">Select</option>
				<c:forEach items="${activitiesDate }" var="data">

					<option value="${data.date }">${ data.date1 }</option>
				</c:forEach>
			</select>
		</div>
 --%>
		<div class="col-3"></div>
		<diV class="col-3">
			<label for="select">Select Month: </label> <select
				class="form-select" id="historyDate2" aria-label="date select">
				<option value="">Select</option>
				<c:forEach items="${activitiesDate }" var="data">
					<option value="${data.date }">${data.date1 }</option>
				</c:forEach>
			</select>
		</div>
		<diV class="col-2">
			<button class="btn-sm btn-info" onclick="searchActivities();"
				style="cursor: pointer;">Search</button>
		</div>
	</div>
	<div class="row m-3">
		<div class="col-12 text-center" id="loaderG" style="display: none">
			<img width="100px" height="100px"
				src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
		</div>
	</div>
</div>
<div class="container form-style-8">
	<div class="row">
		<div class="col-12 text-center ">
			<h3 id="texthead">Record Of Freeze</h3>
		</div>
	</div>

	<div class="row m-3" style="display: none;" id="countTable">
		<div class="col-12">
			<table class="table table-bordered">
				<thead>
					<tr class="table-info">
						<th scope="col">#</th>
						<th scope="col">Total Uploaded File</th>
						<th scope="col">Total Uploaded Pages</th>
						<th scope="col">Total Approved Files By IGRS</th>
						<th scope="col">Approved Percentage</th>

					</tr>
				</thead>
				<tbody id="countTableBody">

				</tbody>
			</table>



		</div>
	</div>


	<div class="row">
		<div class="col-12">
			<table class="table" id="activitiesTable">
				<thead class="bgHeader text-white">
					<tr>
						<th>Sno</th>
						<th>District</th>
						<th>Sub-District</th>
						<th>Uploaded(?)</th>
						<th>Total Pages(?)</th>
						<th>Uploaded(?)</th>
						<th>Total Pages(?)</th>
						<th>Total Uploaded</th>
						<th>Total Pages</th>
					</tr>
				</thead>
				<tbody>
				</tbody>
			</table>
		</div>
	</div>
	<div class="row my-3">
		<div class="col-12 text-danger">
			<p>Note :-</p>
			1. When the calculation of total uploaded is zero and the total pages
			is greater than zero, it means that the data entry was uploaded last
			month but the PDF file is upload this month.(जब कुल अपलोड की गणना
			शून्य हो और कुल पृष्ठ शून्य से अधिक हो, तो इसका मतलब है कि डेटा
			प्रविष्टि पिछले महीने अपलोड की गई थी लेकिन पीडीएफ फाइल इस महीने अपलोड
			की गई है)
		</div>
	</div>

	<div class="row">
		<c:if test="${uId eq 'root' }">
			<div class="col-2">
				<a
					href="${pageContext.request.contextPath}/exportReportActivitiesHistory"
					class="btn btn-primary">Export Status Report</a>
			</div>
		</c:if>
		<div class="col-2">
			<a
				href="${pageContext.request.contextPath}/exportReportActivitiesTable"
				class="btn btn-danger">Export Table Report</a>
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

#activitiesTable {
	overflow: scroll;
	display: inline-block;
	white-space: nowrap;
	width: 100%;
	max-height: 1000px;
	border-collapse: collapse;
}

.bgTd {
	background-color: #00BFFF;
}

.bgHeader {
	background-color: #54a5eb;
}
</style>