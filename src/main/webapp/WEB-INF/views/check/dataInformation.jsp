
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
	var request, fileId;
	$(document).ready(function() {
		$('#recordTable').DataTable({
			"pagingType" : "full_numbers"
		});

		var start = 1900;
		var end = new Date().getFullYear() - Number(3);
		var options;
		var year = document.getElementById("year");
		for (var y = end; y >= start; y--) {
			options = options + '<option value="'+y+'">' + y + "</option>";
			year.innerHTML = options;
		}
	});

	function formSubmit() {
		var district = document.getElementById("district").value;
		var subDistrict = document.getElementById("subDistrict").value;
		var selectChoice = document.getElementById("selectChoice").value;
		if (district == "" || district == "Select") {
			setContent("Please Select District")
			return false
		}
		if (subDistrict == "" || subDistrict == "Select") {
			setContent("Please Select Sub-District")
			return false
		}
		if(selectChoice=="" || selectChoice =="Select"){
			setContent("Please Select Data Choice")
			return false
		}

		else {
			document.getElementById("dataInformationRequest").submit();
		}
	}

	function selectSubDistrictDropdown() {
		var district = document.getElementById('district');

		var url = "getHelp?help=getSubDistrict&key=subDistrict&value=";
		for (var i = 0; i < district.length; i++) {
			if (district.options[i].selected) {
				url = url + district.options[i].value + ",";
			}
		}
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		try {
			request.onreadystatechange = setSubDistrict;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
			alert(e);
		}
	}

	function setSubDistrict() {
		var subDistrictMenu = document.getElementById("subDistrict");
		var options;
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			subDistrictMenu.innerHTML = options;
		}
	}

	function GenerateReport(sno, right, status) {
		
		 if(status=='volumeNo')
		 document.getElementById('status').value = "VolumesData";
		else if(status=='documentNo')
		 document.getElementById('status').value = "DocumentData";
		else if(status=='DateOfRegistration')
			document.getElementById('status').value = "DateOfRegistrationData";
		else if (status == 'verifiedData')
			document.getElementById('status').value = "verifiedData";
		else if (status == 'uploadedData')
			document.getElementById('status').value = "uploadedData";
		else if(status =='VolumeByYearData')
			document.getElementById('status').value = "VolumeByYearData";

		document.getElementById('generateReportForm').submit();
		document.getElementById('status').value = "";

	}

	function validationReport(sno, right, flage) {
		var isChecked = $("input[type=checkbox]").is(":checked");
		if (isChecked == true)
			document.getElementById('searchReportForm').submit();
		else
			setContent('Please select Volumn No. by check checkbox');
	}

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}

	function checkDistrictSubDistrict() {
		//alert("Inside district validation");
		/* var district = document.getElementById("district"); */
		var district = document.getElementById("district").value;
		var subDistrict = document.getElementById("subDistrict").value;
		if (district == "Select" && subDistrict == "Select") {
			setContent("District cannot be null");
		} else {
			document.getElementById('reportForm').submit();
		}
	}

	function statusAPage() {

		console.log("inside status a page ");
	}

	function report(sno, right, flage) {

		document.getElementById('reportForm').submit();
	}

	function toggle1(source) {
		var checkboxes = document.querySelectorAll('input[type="checkbox"]');
		for (var i = 0; i < checkboxes.length; i++) {
			if (checkboxes[i] != source)
				checkboxes[i].checked = source.checked;
		}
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

<div class="form-style-8" style="padding-top: 15px !important;">
	<div class="container" style="width: 100%">
		<div class="row">
			<div class="col-sm-12">

				<p class="h1 text-center"
					style="font-family: cambria; color: #387403;">DATA INFORMATION
				</p>
			</div>
			&nbsp;&nbsp;
			<div class="col-sm-12">
				<c:if test="${uId eq 'root'}">
					<a href="${pageContext.request.contextPath}/totalDataInformation"><button
							class="btn btn-success"
							style="float: right; margin-right: 10px; cursor: pointer;">
							Total Data Information</button></a>
				</c:if>
			</div>
		</div>
		<form action="dataInformationRequest" id="dataInformationRequest"
			method="POST" class="form-group">
			<div class="row">
				<div class="col-lg-3 col-md-6 col-12">

					<label for="districts"><b>District<span
							style="color: red">&#42;</span>:
					</b></label> <select class="form-control" id="district" name="district"
						onchange="selectSubDistrictDropdown();" required>
						<option class="form-control" value="Select">Select</option>
						<c:forEach items="${allDistricts}" var="district">
							<option class="form-control" value="${district}">${district}</option>
						</c:forEach>
					</select>
				</div>
				<div class="col-lg-3 col-md-6 col-12">
					<label for="subDistrict"><b>Sub-Registrar<span
							style="color: red">&#42;</span>:
					</b></label> <select class="form-control" id="subDistrict" name="subDistrict"
						required>
						<option class="form-control" value="Select">Select</option>
					</select>
				</div>
				<div class="col-lg-3 col-md-6 col-12">
					<label for="subDistrict"><b>Select<span
							style="color: red">&#42;</span>:
					</b></label> <select class="form-control" id="selectChoice" name="selectChoice"
						required>
						<option value="Select">Select</option>
						<option value="VolumeNoByYear">VolumeNoByYear</option>
						<option value="DocumentNo">DocumentNo</option>
						<option value="DateOfRegistration">DateOfRegistration</option>
						<option value="VerifiedBy">Verified Data</option>
						<option value="UploadedData">Uploaded Data</option>
					</select>
				</div>

				<div class="col-lg-3 col-md-6 col-12">
					<br> &nbsp;&nbsp;&nbsp; <input type="button"
						class="btn btn-primary" onclick="formSubmit();" value="Search">
				</div>
			</div>
			<p style="color: red; font-size: 15px;">
				<strong>*Note Point</strong>
			</p>
			<p style="color: blue; font-size: 13px;">Getting Data Information
				Using District And SubDistrict form main Table</p>
		</form>
	</div>
</div>

<!-- end generate report -->
<c:if test="${ not empty VolumesData}">
	<div class="row">
		<div class="col-sm-12">
		
			<form action="generateReportDataInformation" id="generateReportForm"
				method="post" class="form-style-8">
				<table id="recordTable" class="table table-responsive display"
					style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">
					<thead>
						<tr>
							<th>District</th>
							<th>Sub-District</th>
							<th>Year</th>
							<th>Volumes.</th>
						</tr>
					</thead>
					<tbody id="tbody">

						<c:forEach items="${VolumesData}" var="record">
							<tr>
								<td style="background: cadetblue; color: white">${district}</td>
								<td style="background: cadetblue; color: white">${subDistrict}</td>
								<td style="background: cadetblue; color: white">${record.Years}</td>
								<td
										style="background: cadetblue; color: white; cursor: pointer;"><a
										href="${pageContext.request.contextPath}/VolumeRequestByYear?district=${district}&subDistrict=${subDistrict}&Year=${record.Years}=">${record.Volumes}</a></td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				<input type="hidden" name="status" id="status" /> <input
					class="btn btn-primary" style="width: 15% !important;"
					type="button" onclick="GenerateReport('${report}','1','volumeNo')"
					value="Generate Report">
			</form>
		</div>
		<br>
	</div>
</c:if>

<!-- end generate report -->
<c:if test="${ not empty DocumentData}">
	<div class="row">
		<div class="col-sm-12">
			<form action="generateReportDataInformation" id="generateReportForm"
				method="post" class="form-style-8">
				<table id="recordTable" class="table table-responsive display"
					style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">
					<thead>
						<tr>
							<th>District.</th>
							<th>Sub-District.</th>
							<th>FileId.</th>
							<th>VolumeNo.</th>
							<th>DocumentNo.</th>
						</tr>
					</thead>
					<tbody id="tbody">

						<c:forEach items="${DocumentData}" var="record">
							<tr>
								<td style="background: cadetblue; color: white">${record.District}</td>
								<td style="background: cadetblue; color: white">${record.SubDistrict}</td>
								<td style="background: cadetblue; color: white">${record.FileId}</td>
								<td style="background: cadetblue; color: white">${record.VolumeNo}</td>
								<td style="background: cadetblue; color: white">${record.DocumentNo}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				<input type="hidden" name="status" id="status" /> <input
					class="btn btn-primary" style="width: 15% !important;"
					type="button"
					onclick="GenerateReport('${report}','1','documentNo')"
					value="Generate Report">
			</form>
		</div>
		<br>
	</div>
</c:if>

<!-- end generate report -->
<c:if test="${ not empty DateOfRegistrationData}">
	<div class="row">
		<div class="col-sm-12">
			<form action="generateReportDataInformation" id="generateReportForm"
				method="post" class="form-style-8">
				<table id="recordTable" class="table table-responsive display"
					style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">
					<thead>
						<tr>
							<th>District.</th>
							<th>Sub-District.</th>
							<th>FileId.</th>
							<th>DateOfRegistration.</th>
							
						</tr>
					</thead>
					<tbody id="tbody">

						<c:forEach items="${DateOfRegistrationData}" var="record">
							<tr>
								<td style="background: cadetblue; color: white">${record.District}</td>
								<td style="background: cadetblue; color: white">${record.SubDistrict}</td>
								<td style="background: cadetblue; color: white">${record.FileId}</td>
								<td style="background: cadetblue; color: white">${record.dateOfRegistration}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				<input type="hidden" name="status" id="status" /> <input
					class="btn btn-primary" style="width: 15% !important;"
					type="button"
					onclick="GenerateReport('${report}','1','DateOfRegistration')"
					value="Generate Report">
			</form>
		</div>
		<br>
	</div>
</c:if>

<!-- end generate report -->
<c:if test="${ not empty verfiedByData}">
	<div class="row">
		<div class="col-sm-12">
			<form action="generateReportDataInformation" id="generateReportForm"
				method="post" class="form-style-8">
				<table id="recordTable" class="table table-responsive display"
					style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">
					<thead>
						<tr>
							<th>District.</th>
							<th>Sub-District.</th>
							<th>FileId.</th>
							<th>Status.</th>
							<th>VerifiedBy.</th>
							<th>VerifiedDate.</th>
							<th>UploadDate.</th>

						</tr>
					</thead>
					<tbody id="tbody">

						<c:forEach items="${verfiedByData}" var="record">
							<tr>
								<td style="background: cadetblue; color: white">${record.District}</td>
								<td style="background: cadetblue; color: white">${record.SubDistrict}</td>
								<td style="background: cadetblue; color: white">${record.FileId}</td>
								<td style="background: cadetblue; color: white">${record.status}</td>
								<td style="background: cadetblue; color: white">${record.verifiedBy}</td>
								<td style="background: cadetblue; color: white">${record.verifiedDate}</td>
								<td style="background: cadetblue; color: white">${record.uploadDate}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				<input type="hidden" name="status" id="status" /> <input
					class="btn btn-primary" style="width: 15% !important;"
					type="button"
					onclick="GenerateReport('${report}','1','verifiedData')"
					value="Generate Report">
			</form>
		</div>
		<br>
	</div>
</c:if>

<!-- end generate report -->
<c:if test="${ not empty uploadedData}">
	<div class="row">
		<div class="col-sm-12">
			<form action="generateReportDataInformation" id="generateReportForm"
				method="post" class="form-style-8">
				<table id="recordTable" class="table table-responsive display"
					style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">
					<thead>
						<tr>
							<th>District.</th>
							<th>Sub-District.</th>
							<th>FileId.</th>
							<th>Status.</th>
							<th>UploadBy.</th>
							<th>UploadDate.</th>

						</tr>
					</thead>
					<tbody id="tbody">

						<c:forEach items="${uploadedData}" var="record">
							<tr>
								<td style="background: cadetblue; color: white">${record.District}</td>
								<td style="background: cadetblue; color: white">${record.SubDistrict}</td>
								<td style="background: cadetblue; color: white">${record.FileId}</td>
								<td style="background: cadetblue; color: white">${record.status}</td>
								<td style="background: cadetblue; color: white">${record.uploadBy}</td>
								<td style="background: cadetblue; color: white">${record.uploadDate}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				<input type="hidden" name="status" id="status" /> <input
					class="btn btn-primary" style="width: 15% !important;"
					type="button"
					onclick="GenerateReport('${report}','1','uploadedData')"
					value="Generate Report">
			</form>
		</div>
		<br>
	</div>
</c:if>
<!-- end generate report -->
<c:if test="${ not empty VolumeByYearData}">
	<div class="row">
		<div class="col-sm-12">
			<form action="generateReportDataInformation" id="generateReportForm"
				method="post" class="form-style-8">
				<table id="recordTable" class="table table-responsive display"
					style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">
					<thead>
						<tr>
							<th>District</th>
							<th>Sub-District</th>
							<th>Volumes.</th>
						</tr>
					</thead>
					<tbody id="tbody">

						<c:forEach items="${VolumeByYearData}" var="record">
							<tr>
								<td style="background: cadetblue; color: white">${district}</td>
								<td style="background: cadetblue; color: white">${subDistrict}</td>
								<td style="background: cadetblue; color: white">${record}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				<input type="hidden" name="status" id="status" /> <input
					class="btn btn-primary" style="width: 15% !important;"
					type="button" onclick="GenerateReport('${report}','1','VolumeByYearData')"
					value="Generate Report">
			</form>
		</div>
		<br>
	</div>
</c:if>

<style>
hr {
	margin-top: -10px;
	margin-bottom: 10px;
}

tr {
	border-spacing: 5px;
}
</style>
