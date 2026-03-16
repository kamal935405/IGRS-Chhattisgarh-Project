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
		if (district == "" || district == "Select") {
			setContent("Please Select District")
			return false
		}
		if (subDistrict == "" || subDistrict == "Select") {
			setContent("Please Select Sub-District")
			return false
		}

		else {
			document.getElementById("fileidDataCorrection").submit();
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

	function report(sno, right, flage) {
		document.getElementById('searchReportForm').submit();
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
		document.getElementById('incorrectFileIdReport').submit();
	}

	function bulkCorrectionData(sno, right, status) {

		var table = document.getElementById('recordTable');
		var allCheckBox = document.getElementsByName('snos1');
		var rowCount = table.rows.length;

		if (rowCount > 1) {
			if (status == 'bulkCorrectionFileIds') {

				var isChecked = $("input[type=checkbox]").is(":checked");

				if (isChecked == true) {

					document.getElementById('status').value = "bulkCorrectionFileIds";

					document.getElementById('incorrectFileIdReport').submit();

					document.getElementById('status').value = "";

					//remove selected 
					for (var i = 0; i < allCheckBox.length; i++) {
						isCheckBoxChecked = allCheckBox[i].checked;
						if (isCheckBoxChecked) {
							document.getElementById('recordTable').deleteRow(
									i + 1);
							i = i - 1;
							;
						}
					}

				} else {
					setContent('Please Select Atleast Record by check checkbox');
				}
			} else {
				setContent('Something went wrong');
			}
		} else {
			setContent('Please Search Atleast One Record');
		}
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
					style="font-family: cambria; color: #387403;">FILE ID DATA
					CORRECTION</p>
			</div>
			&nbsp;&nbsp;
			<div class="col-sm-12">

				<c:if test="${uId eq 'root'}">
                        <a href="${pageContext.request.contextPath}/srLocationCorrection"><button
                                class="btn btn-success"
                                style="float: right; margin-right: 10px; cursor: pointer;">SR Location Correction</button></a>
                    </c:if>

                    <c:if test="${uId eq 'root'}">
                        <a href="${pageContext.request.contextPath}/dateOfRegistrationCorrection"><button
                                class="btn btn-success"
                                style="float: right; margin-right: 10px; cursor: pointer;">Date Of Registration Correction
                                </button></a>
                    </c:if>
			</div>
			
			
			


			<%-- <div class="col-lg-6 col-12">

			<a href="${pageContext.request.contextPath}/mismatchVolume"><button
					class="btn btn-success" style="float: right; cursor: pointer;">Mismatch
					Volume</button></a>
		</div> --%>
		</div>
		<form action="fileidDataCorrection" id="fileidDataCorrection"
			method="POST" class="form-group">
			<div class="row">
				<div class="col-lg-4 col-md-6 col-12">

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
				<div class="col-lg-4 col-md-6 col-12">
					<label for="subDistrict"><b>Sub-Registrar<span
							style="color: red">&#42;</span>:
					</b></label> <select class="form-control" id="subDistrict" name="subDistrict"
						required>
						<option class="form-control" value="Select">Select</option>
					</select>
				</div>
			</div>
			<div class="row">
				<div class="col-12 text-center">
					<input type="button" class="btn
				btn-primary"
						onclick="formSubmit();" value="Search">
				</div>
			</div>
			<p style="color: red; font-size: 15px;">
				<strong>*Note Point</strong>
			</p>
			<p style="color: blue; font-size: 13px;">
				File Ids Match with document no and volume no .if not match with
				file id <br> then data show in table
			</p>
		</form>
	</div>
</div>
<c:if test="${ not empty incorrectFileIdData}">
	<div class="row">
		<div class="col-sm-12">
			<form action="incorrectFileIdReport" id="incorrectFileIdReport"
				method="post" class="form-style-8">
				<table id="recordTable" class="table display"
					style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap; width: 1250px;">
					<thead>
						<tr style="color: white">
							<th><input type="checkbox" onclick="toggle1(this);"
								name="checkboxSelected" /></th>
							<th>File Id</th>
							<th>Volume No</th>
							<th>Document No</th>
						</tr>
					</thead>
					<tbody id="tbody" style="background: #e6f2ff;">

						<c:forEach items="${incorrectFileIdData}" var="record">
							<tr>
								<td style="background: cadetblue; color: white"><input
									type="checkbox" name="snos1" value="${record.fileId}"></td>
								<td style="background: cadetblue; color: white">${record.fileId}</td>
								<td style="background: cadetblue; color: white">${record.volumeNo}</td>
								<td style="background: cadetblue; color: white">${record.documentNo}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				<br> <input type="hidden" name="status" id="status" /> <input
					class="btn btn-primary" style="margin-left: 40%; margin-top: 1px;"
					type="button" onclick="report('','${report}','1','')"
					value="Generate Report">

				<c:if test="${uId eq 'root'}">
					<input class="btn btn-primary" style="width: 15% !important;"
						type="button"
						onclick="bulkCorrectionData('${report}','1','bulkCorrectionFileIds')"
						value="Bulk Correction">
				</c:if>

			</form>
		</div>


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
