
<%-- 
    Document   : Search File
    Created on : 22 June, 2020, 01:00:32 PM
    Author     : Preeti Rani
    mobile view >> done
--%>

<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="RegisterForm"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/searchFile.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>
<script type="text/javascript">
	var request, fileId;
	$.fn.dataTable.ext.errMode = 'none';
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
function formateDOR(id) {
	    
		var date = $("#"+id).val();
		date= date.trim(); 
		
		
		if (date.length == 2 ) {
			if (date > "31") {
				date = date.slice(0, -1);
			} else
				date = date + "-"
		}
		if (date.length == 5) {
			var month = date.split("-")[1];
			if (month > "12") {
				date = date.slice(0, -1);
			} else
				date = date + "-"
		}
		$("#"+id).val(date);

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
		var district = document.getElementById('district').value;
		

		if(flage=='delete')
			document.getElementById('status').value='delete';
		if (district == 'Select' || district == 'select') {
			setContent("Please Select district!");
		} else {
			document.getElementById('searchReportForm').submit();
		}
	}


function deleteRegisterRecord(sno, right,status) {

	
		var table = document.getElementById('recordTable');
		var allCheckBox = document.getElementsByName('snos1');
		var rowCount = table.rows.length;
		
		if (rowCount > 1) {
			if (status == 'delete') {
				
				var isChecked = $("input[type=checkbox]").is(":checked");
				
					if (isChecked == true ) {
						
						document.getElementById('status').value="delete";
						
						document.getElementById('searchReportForm').submit();

						document.getElementById('status').value="";

						//remove selected 
						for (var i = 0; i < allCheckBox.length; i++) {
							isCheckBoxChecked = allCheckBox[i].checked;
							if (isCheckBoxChecked) {
								document.getElementById('recordTable').deleteRow(i + 1);
								i = i - 1;;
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
	
	function validationReport(sno, right, flage) {
		window.location = "generateReports?status=" + statusBut
				+ "&subDistrict=" + subDistrict;
	}

	function setContent(msg) {
		document.getElementById("authModal").style.display = 'block';
		document.getElementById("authContentPara").innerHTML = msg;
	}

	//update form sumbit
	function formSubmit() {
		var subDistrict = document.getElementById("subDistrict").value;
		var volumeNumber = document.getElementById("volumeNumber").value;
		var noOfDocuments = document.getElementById("noOfDocuments").value;
		var documentNumber = document.getElementById("documentNumber").value;
		var totalPages = document.getElementById("totalPages").value;

		if (subDistrict == "") {
			setContent("Please Select District")
			return false
		} else if (volumeNumber == '' || volumeNumber == "-") {
			setContent("Please Enter  Volume Number ");
			return false
		} else if (isNaN(noOfDocuments)) {
			setContent("Please Enter Numbers Only In Number Of Document  ");
			return false
		} else if (isNaN(totalPages)) {
			setContent("Please Enter Numbers Only In Total Pages ");
			document.getElementById('totalPages').focus();
			return false
		} else {
			return true;
		}
	}

	function valueChanged() {
		if ($('#hideMinorSearchCheckbox').is(":checked"))
			$("#hideMinorSearch").show();
		else
			$("#hideMinorSearch").hide();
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

<div id="authModal" class="modal text-center mt-3">
	<div class="w-50 bg-success" style="margin-left: 27%;">
		<div class="modal-content bg-success">
			<div class="modal-header">
				<span class="close text-white" style="cursor: pointer;"
					onclick="document.getElementById('authModal').style.display='none'">&times;</span>
			</div>
			<div class="modal-body pt-3">
				<p class="h3 text-center text-white" id="authContentPara"></p>
			</div>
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
					style="margin-left: 45%; background-color: green; color: #ffffff;">
					<p class="h6" style="text-align: center;"
						onclick="document.getElementById('myModal').style.display='none'">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>
<div id="txt" class="desktopDisplay" style="display: none;">
	<jsp:include page="../tiles/dashboardSubMenu.jsp" />
</div>


<div class="container form-style-8 mb-3">
	<div class="row">
		<div class="col-12">
			<p class="h1 text-center text-success">Search File</p>
		</div>
	</div>
	<div class="row">
		<div class="col-12">
			<h4 class="h4">File Information:</h4>
		</div>
	</div>

	<RegisterForm:form action="registerFilesUpdate" id="RegisterForm"
		method="POST" modelAttribute="RegisterForm"
		onsubmit="return formSubmit()">

		<RegisterForm:input path="sno" id="sno" name="sno" type="hidden" />
		<div class="row">
			<div class="col-lg-4 col-md-6 col-sm-12">
				<label class="font-weight-bold" for="districts">District:</label>
				<RegisterForm:select class="form-control" path="district"
					id="district" name="district"
					onchange="selectSubDistrictDropdown();" required="true">
					<option class="form-control" value="Select">Select</option>
					<c:forEach items="${allDistricts}" var="district">
						<option class="form-control" value="${district}">${district}</option>
					</c:forEach>
				</RegisterForm:select>
			</div>

			<div class="col-lg-4 col-md-6 col-sm-12">
				<label for="subDistrict" class="font-weight-bold">Sub-Registrar:</label>
				<RegisterForm:select class="form-control" id="subDistrict"
					path="subDistrict" name="subDistrict" required="true">
					<option class="form-control" value="Select">Select</option>
				</RegisterForm:select>
			</div>
			<div class="col-lg-4 col-md-6 col-sm-12">
				<label for="Court Name"> Volume Number: </label>
				<RegisterForm:input class="form-control" path="volumeNumber"
					id="volumeNumber" list="volumeNumber" />
				<datalist id="volumeNumber"></datalist>
				<RegisterForm:input path="volumeNumber" type="hidden" />
			</div>
		</div>
		<div class="row mt-3">
			<div class="col-12">
				<p style="color: red">Details Search :-</p>
				<input type="checkbox" id="hideMinorSearchCheckbox" value="0"
					onchange="valueChanged()">
			</div>
		</div>

		<div id="hideMinorSearch" style="display: none;">
			<div class="row mt-3">
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="PetitionNo"> No Of Documents: </label>
					<RegisterForm:input class="form-control" id="noOfDocuments"
						path="noOfDocuments" list="noOfDocuments" />
					<datalist id="noOfDocuments"></datalist>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="documentNumber"> Document Number: </label>
					<RegisterForm:input class="form-control" id="documentNumber"
						path="documentNumber" list="documentNumber" />
					<datalist id="documentNumber"></datalist>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="totalPages"> Total Pages: </label>
					<RegisterForm:input class="form-control" path="totalPages"
						id="totalPages" list="totalPages" />
					<datalist id="totalPages"></datalist>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="pageSize"> Page Size: </label><br>
					<RegisterForm:input class="form-control" path="pageSize"
						id="pageSize" list="pageSize" />
					<datalist id="pageSize"></datalist>
				</div>
			</div>

			<div class="row mt-3">
				<div class="col-12">
					<h4 class="h4">File Collection Information:</h4>
				</div>
			</div>
			<div class="row">
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="collectedFrom"> Collected From: </label>
					<RegisterForm:input class="form-control" id="collectedFrom"
						path="collectedFrom" list="collectedFrom" />
					<datalist id="collectedFrom"></datalist>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="officialsNameCollector"> Officials Name of
						Collector: </label>
					<RegisterForm:input class="form-control"
						id="officialsNameCollector" path="officialsNameCollector"
						list="officialsNameCollector" />
					<datalist id="officialsNameCollector"></datalist>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="designationCollector"> Designation of
						Collector: </label>
					<RegisterForm:input class="form-control" id="designationCollector"
						path="designationCollector" list="designationCollector" />
					<datalist id="designationCollector"></datalist>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="collectionDate"> Collection Date: </label>
					<RegisterForm:input type="text" class="form-control"
						path="collectionDate" id="collectionDate" list="collectionDate"
						onkeyup="formateDOR('collectionDate')" placeholder="dd-mm-yyyy"
						maxlength="10" />
					<datalist id="collectionDate"></datalist>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6"></div>

			</div>
			<div class="row mt-3">
				<div class="col-12">
					<h4 class="h4">Return File Information:</h4>
				</div>
			</div>

			<div class="row">
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="returnedTo"> Returned To: </label>
					<RegisterForm:input class="form-control" id="returnedTo"
						path="returnedTo" list="returnedTo" />
					<datalist id="returnedTo"></datalist>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="officialsNameReturner"> Officials Name of
						Returner: </label>
					<RegisterForm:input class="form-control" id="officialsNameReturner"
						path="officialsNameReturner" list="officialsNameReturner" />
					<datalist id="officialsNameReturner"></datalist>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="designationReturner"> Designation of Returner:
					</label>
					<RegisterForm:input class="form-control" id="designationReturner"
						path="designationReturner" list="designationReturner" />
					<datalist id="designationReturner"></datalist>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="returnDate"> Return Date: </label>
					<RegisterForm:input class="form-control" type="text"
						id="returnDate" path="returnDate" list="returnDate"
						onkeyup="formateDOR('returnDate');" maxlength="10"
						placeholder="dd-mm-yyyy" />
					<datalist id="returnDate"></datalist>
				</div>
			</div>

			<div class="row mt-3">
				<div class="col-12">
					<h4 class="h4">Vendor Information:</h4>
				</div>
			</div>
			<div class="row">
				<div class="col-lg-4 col-md-6 col-sm-6">
					<label for="vendorName"> Vendor Name: </label>
					<RegisterForm:input class="form-control" path="vendorName"
						id="vendorName" list="vendorName" />
					<datalist id="vendorName"></datalist>
				</div>
				<div class="col-lg-4 col-md-6 col-sm-6">
					<label for="vendorDesignation"> Designation of Vendor: </label>
					<RegisterForm:input class="form-control" id="vendorDesignation"
						path="vendorDesignation" />
				</div>
				<div class="col-lg-4 col-md-6 col-sm-6">
					<label for="comments"> Comments: </label>
					<RegisterForm:input class="form-control" path="comments"
						id="comments" list="comments" />
					<datalist id="comments"></datalist>
				</div>
			</div>
		</div>
		<div class="row mt-3">
			<div class="col-12 text-center">
				<input id="searchButton" class="btn btn-primary" type="button"
					value="Search Information" onclick="searchFiles();"
					style="display: block;"> <input id="updateButton"
					class="btn btn-primary" type="submit" value="Update Information"
					style="display: none;" />
			</div>
		</div>

		<div class="row mt-3 text-center">
			<div id="loaderG" style="display: none; text-align: center;">
				<img width="100px" height="100px" class="text-center"
					src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
			</div>
		</div>
	</RegisterForm:form>
</div>

<div class="container">
	<div class="row">
		<form action="generateSearchReport" id="searchReportForm"
			method="post" class="form-style-8">
			<input type="hidden" name="register" value="register">
			<table id="recordTable" class="table display table-responsive"
				style="font-size: 12px; background-color: #2874A6; overflow: scroll; display: inline-block; white-space: nowrap;">
				<thead>
					<tr style="color: white">
						<th><input type="checkbox" onclick="toggle1(this);"
							name="checkboxSelected" /></th>
						<th>Volume No.</th>
						<th>No. of document</th>
						<th>Documents No.</th>
						<th>Total Pages</th>
						<th>Page Size</th>
						<th>Collected From</th>
						<th>Officials Name Collector</th>
						<th>Designation Collector</th>
						<th>Collection Date</th>
						<th>Returned To</th>
						<th>Officials Name Returner</th>
						<th>Designation Returner</th>
						<th>Vendor Name</th>
						<th>Vendor Designation</th>
						<th>Return Date</th>
						<th>Comments</th>
					</tr>
				</thead>
				<tbody id="tbody" style="background: #e6f2ff;">

					</tbody>
				</table>
				<input type="hidden" 
								name="status"  id="status"/>
				<input class="btn btn-primary"
					style="margin-left: 40%; margin-top: 1px;" type="button"
					onclick="report('','${report}','1','')" value="All Generate Report">
					
					<c:if test="${uId eq 'root'}">
		<input class="btn btn-primary" style="width: 15% !important;"
		type="button"
		onclick="deleteRegisterRecord('${report}','1','delete')"
		value="Bulk Delete">
	</c:if>

		</form>
	</div>
</div>
<style>
hr {
	margin-top: -10px;
	margin-bottom: 10px;
}

tr {
	border-spacing: 5px;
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