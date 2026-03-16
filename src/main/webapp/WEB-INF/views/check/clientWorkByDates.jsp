<%-- 
    Document   : Search Missing volume
    Created on : 13 Sept, 2021, 5:00:32 PM
   
--%>

<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="RegisterForm"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/searchFile.js'/>"></script>
<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>

<script type="text/javascript">
	
	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}

	
	$(document).ready(function() {
		$('#clientWorkData').DataTable({
			"pagingType" : "full_numbers",
			'order' : []
		});
	});
	

	
	/* set max date into from date field */
	window.onload = function() {
		var today = new Date();
		var dd = today.getDate();
		var mm = today.getMonth() + 1; //January is 0!
		var yyyy = today.getFullYear();

		if (dd < 10) {
			dd = '0' + dd;
		}

		if (mm < 10) {
			mm = '0' + mm;
		}
		today = yyyy + '-' + mm + '-' + dd;
		document.getElementById("fromDate").setAttribute("max", today);
	
	}

	function setDateLimit() {
		var myDate = new Date(fromDate.value);
		myDate.setDate(myDate.getDate() + 10);
		var dd = myDate.getDate();
		var mm = myDate.getMonth() + 1; //January is 0!
		var yyyy = myDate.getFullYear();

		if (dd < 10) {
			dd = '0' + dd;
		}

		if (mm < 10) {
			mm = '0' + mm;
		}

		myDate = yyyy + '-' + mm + '-' + dd;
		document.getElementById("toDate").value = "dd-mm-yyyy";
		document.getElementById("toDate").setAttribute("max", myDate);
	}

	function formSubmit() {
		if ((fromDate.value != "" && toDate.value === "") || (toDate.value != "" && fromDate.value === "")) {
		setContent("Please select both date !");
		return;
		}
		document.getElementById("clientWorkReportBetweenDates").submit();
	}
	
</script>



<div id="printModel" class="base-modal"
	style="display: none; z-index: 99999;">
	<a href="#"
		style="text-decoration: none; color: red; font-family: cambria; font-size: 20px;"><span
		onclick="deleteFile();"
		class="base-closebtn base-hover-red base-display-topright">Close
	</span></a>
	<div id="printDiv"
		class="base-modal-content base-card-8 base-animate-zoom"
		style="float: left; width: 50%; height: 99%;"></div>
</div>

<div id="singlePrintModal" class="modal"
	style="display: none; z-index: 100000;">
	<div class="modal-content">
		<div class="modal-header" style="background-color: #387403;"
			id="singlePrintDiv"></div>
	</div>
</div>

<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 200px; top: 15px; left: 30%;">
		<div class="modal-content" style="height: 100%;">
			<div class="modal-header" style="background-color: #387403;">
				<span class="close"
					onclick="document.getElementById('authModal').style.display='none'"
					style="color: #FFFFFF;">&times;</span>
			</div>
			<div class="modal-body"
				style="background-color: #387403; padding-top: 5%;">
				<p style="text-align: center; color: #ffffff;" class="h3"
					id="authContentPara"></p>
			</div>
		</div>
	</div>
</div>




<c:if test="${not empty msg}">
	<div id="modal" class="modal"
		style="display: block; width: 35%; height: 200px; top: 15px; left: 29%;">
		<div class="modal-content" style="height: 100%;">
			<div class="modal-header" style="background-color: #387403;">
				<span class="close"
					onclick="document.getElementById('modal').style.display='none'"
					style="color: #FFFFFF;">&times;</span>

			</div>
			<div class="modal-body"
				style="background-color: #387403; padding-top: 5%;">
				<p style="text-align: center; color: #ffffff;" class="h3"
					id="contentPara">${msg}</p>
			</div>
		</div>
	</div>
</c:if>
<div id="txt" class="desktopDisplay" style="display: none;">
	<jsp:include page="../tiles/checkSubMenu.jsp" />
</div>

<div class="container form-style-8">
	<div class="row">
		<div class="col-lg-12 col-12 text-center">
			<p class="h1 text-center"
				style="font-family: cambria;">Client Work Report</p>

		</div>
		
	</div>
	<form action="clientWorkReportBetweenDates" id="clientWorkReportBetweenDates" method="POST"
		class="form-group">
		<div class="row">
			<div class="col-lg-3 col-md-4 col-6">
			<label><b>Date from</b> </label> <br> <input type="date"
				name="fromDate" id="fromDate" onchange="setDateLimit()"
			    maxlength="10"
				placeholder="dd-mm-yyyy" class="form-control" />

		</div>
		<div class="col-lg-3 col-md-4 col-6">
			<label for="subDistrict"><b>To Date</b></label><br> <input
				type="date" name="toDate"
				placeholder="dd-mm-yyyy" id="toDate" class="form-control" />
		</div>


			<div class="col-lg-3 col-md-4 col-6 mt-4">
				<input type="button" class="btn
				btn-primary"
					onclick="formSubmit();" value="Search">
			</div>
		</div>
		<br>
		<div class="row">
			<div class="col-12 ">
				<p style="color: red; font-size: 13px;">
					<strong>*Note Point</strong><br>Date select between 10 day's only*
				</p>
			</div>
		</div>
	</form>

</div>

<c:if test="${ not empty clientWorkData}">
	<div class="container form-style-8">
		<div class="row">
			<div class="col-12 text-center">
				<p class="font-weight-bold h3">IGRS Data</p>
			</div>
		</div>
		<div class="row mt-2">
			<div class="col-12 ">
				<table class="table table-responsive" id="clientWorkData">
					<thead class="bgTd text-white">
						<tr>
							<th>District</th>
							<th>Sub-District</th>
							<th>Approved Files</th>
							<th>Rejected Files</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach items="${clientWorkData}" var="record">
							<tr>
								<td>${record.district}</td>
								<td>${record.subDistrict}</td>
								<td>${record.approveCount}</td>
								<td>${record.rejectCount}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>

			</div>
		</div>
		<div class="row mt-3">
			<div class="col-12">
				<a
					href="${pageContext.request.contextPath}/clinetWorkReprotByDates"
					class="btn btn-primary">Generate Report</a>
			</div>
		</div>
	</div>
</c:if>

<style>

.btn-primary {
	background-color: #54a5eb !important;
}

hr {
	margin-top: -10px;
	margin-bottom: 10px;
}

tr {
	border-spacing: 5px;
}

.bgTd {
	background-color: #54a5eb;
}
</style>
<script>
	function toggle1(source) {
		var checkboxes = document.querySelectorAll('input[type="checkbox"]');
		for (var i = 0; i < checkboxes.length; i++) {
			if (checkboxes[i] != source)
				checkboxes[i].checked = source.checked;
		}
	}
</script>