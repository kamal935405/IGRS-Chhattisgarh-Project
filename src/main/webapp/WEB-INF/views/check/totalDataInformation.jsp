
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

		/* var url = "getTotalSubDistricts";
		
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
		} */
		
	    
	});
	
	
	function setAllSubDistirct(){
		var url = "getTotalSubDistricts";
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

	function setTotalSubDistrict() {
		var yearMenu = document.getElementById("subDistrict");
		var options;
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			yearMenu.innerHTML = options;
		}
	}
	
	
	
	
	function formSubmit() {
		/* var district = document.getElementById("district").value;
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

		else { */
			document.getElementById("totalDataInformationRequest").submit();
		
	}

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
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
	
	

	function toggle1(source) {
		var checkboxes = document.querySelectorAll('input[type="checkbox"]');
		for (var i = 0; i < checkboxes.length; i++) {
			if (checkboxes[i] != source)
				checkboxes[i].checked = source.checked;
		}
	}
	
	function GenerateTotalDataReport(sno, right, status) {
		
		 if(status=='totalVolumesData')
		 document.getElementById('status').value = "totalVolumesData";
		

		document.getElementById('generateReportForm').submit();
		document.getElementById('status').value = "";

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
					style="font-family: cambria; color: #387403;">TOTAL DATA INFORMATION
				</p>
			</div>
			&nbsp;&nbsp;
			
		</div>
		<form action="totalDataInformationRequest" id="totalDataInformationRequest"
			method="POST" class="form-group">
			<div class="row">
			     <div class="col-lg-3 col-md-6 col-12">
					<label for="districts"><b>District<span
							style="color: red">&#42;</span>:
					</b></label> <select class="form-control" style="height: 150%;"  id="district" name="district"
						onchange="selectSubDistrictDropdown();" required="false" multiple="true">
						<option class="form-control"   >Select</option>
						<c:forEach items="${allDistricts}" var="district" >
							<option class="form-control"  value="${district}">${district}</option>
						</c:forEach>
					</select>
				</div>
			
				<div class="col-lg-3 col-md-6 col-12">
					<td><label for="fileNo"><b>Select Sub-District:</b></label> <select
					class="form-control" style="height: 150%;" id="subDistrict" name="subDistrict"
					required="true" multiple="true" >
						<option class="form-control" value="Select">Select</option>
				</select></td>
				</div>
				
				<div class="col-lg-3 col-md-6 col-12">
					<label for="subDistrict"><b>Select<span
							style="color: red">&#42;</span>:
					</b></label> <select class="form-control" id="selectChoice" name="selectChoice"
						required>
						<option value="Select">Select</option>
						<option value="Total Volumes">Total Volumes</option>
						<option value="Total Files">Total Files</option>
					<!--    under process -->
					<!-- 	<option value="Total Data In Excel">Total Data In Excel</option> -->
						
					</select>
				</div>

				<div class="col-lg-3 col-md-6 col-12">
					<br> &nbsp;&nbsp;&nbsp; <input type="button"
						class="btn btn-primary" onclick="formSubmit();" value="Search">
				</div>
			</div>
			<br><br><br><br><br><br>
			<!-- p style="color: red; font-size: 15px;">
				<strong>*Note Point</strong>
			</p>
			<p style="color: blue; font-size: 13px;">Getting Data Information
				Using District And SubDistrict form main Table</p> -->
		</form>
	</div>
</div>
<c:if test="${ not empty totalVolumes}">
	<div class="row">
		<div class="col-sm-12">
			<form action="generateReportTotalDataInformation" id="generateReportForm"
				method="post" class="form-style-8">
				<table id="recordTable" class="table table-responsive display"
					style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">
					<thead>
						<tr>
							<th>District.</th>
							<th>Sub-District.</th>
							<th>Total Uploaded Volumes.</th>
						</tr>
					</thead>
					<tbody id="tbody">
						<c:forEach items="${totalVolumes}" var="record">
							<tr>
								<td style="background: cadetblue; color: white">${record.District}</td>
								<td style="background: cadetblue; color: white">${record.SubDistrict}</td>
								<td style="background: cadetblue; color: white">${record.Volumes}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				<input type="hidden" name="status" id="status" /> <input
					class="btn btn-primary" style="width: 15% !important;"
					type="button"
					onclick="GenerateTotalDataReport('${report}','1','totalVolumesData')"
					value="Generate Report">
			</form>
		</div>
		<br>
	</div>
</c:if>

<!-- end generate report -->

<c:if test="${ not empty totalFiles}">
	<div class="row">
		<div class="col-sm-12">
			<form action="generateReportTotalDataInformation" id="generateReportForm"
				method="post" class="form-style-8">
				<table id="recordTable" class="table table-responsive display"
					style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">
					<thead>
						<tr>
							<th>District.</th>
							<th>Sub-District.</th>
							<th>Total Uploaded Files.</th>
						</tr>
					</thead>
					<tbody id="tbody">
						<c:forEach items="${totalFiles}" var="record">
							<tr>
								<td style="background: cadetblue; color: white">${record.District}</td>
								<td style="background: cadetblue; color: white">${record.SubDistrict}</td>
								<td style="background: cadetblue; color: white">${record.Files}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				<input type="hidden" name="status" id="status" /> <input
					class="btn btn-primary" style="width: 15% !important;"
					type="button"
					onclick="GenerateTotalDataReport('${report}','1','totalFileData')"
					value="Generate Report">
			</form>
		</div>
		<br>
	</div>
</c:if>

<!-- end generate report -->


<style>
hr {
	margin-top: -10px;
	margin-bottom: 10px;
}

tr {
	border-spacing: 5px;
}
</style>
