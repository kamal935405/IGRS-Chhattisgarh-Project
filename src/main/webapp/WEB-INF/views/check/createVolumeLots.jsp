<%-- 
    Document   : Create Volume Lots
    Author     : kamal 
--%>

<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="RegisterForm"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script type="text/javascript"
	src="<c:url value='staticResources/scripts/searchFile.js'/>"></script>
<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />

<script type="text/javascript"
	src="<c:url value='staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='staticResources/scripts/table.min.js'/>"></script>

<script type="text/javascript">
	var request, selectBoxno;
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
			document.getElementById("RegisterForm").submit();
		}
	}
	var request, fileId;
	$(document).ready(function() {
		$('#recordTable').DataTable({
			"pagingType" : "full_numbers"
		});
	});
	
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
		var options = "<option value=''>Select</option>";
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			subDistrictMenu.innerHTML = options;
		}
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

	

	
	function selectYearDropdown() {
		var subDistrict = document.getElementById('subDistrict').value;
		var district = document.getElementById('district').value;

	
		var url = "getLotsYearHelp?help=getLotsYear&key=" + district
				+ "&value=" + subDistrict;
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		try {
			request.onreadystatechange = setYear;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
			alert(e);
		}
	}

	function setYear() {
		var yearMenu = document.getElementById("year");
		var options;
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			yearMenu.innerHTML = options;
		}
	}
	
	
	function toggle1(source) {
		var checkboxes = document.querySelectorAll('input[type="checkbox"]');
		for (var i = 0; i < checkboxes.length; i++) {
			if (checkboxes[i] != source)
				checkboxes[i].checked = source.checked;
		}
	}		
	
function createMissingLots(sno, right,status) {
		var table = document.getElementById('recordTable');
		var allCheckBox = document.getElementsByName('snos1');
		var rowCount = table.rows.length;
		
		if (rowCount > 1) {
			if (status == 'createLots') {
				
				var isChecked = $("input[type=checkbox]").is(":checked");
				
					if (isChecked == true ) {
						
						document.getElementById('status').value="createLots";
						
						document.getElementById('missingLotsForm').submit();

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
					document.getElementById('missingLotsForm').submit();
					//remove selected 
					for (var i = 0; i < allCheckBox.length; i++) {
							document.getElementById('recordTable').deleteRow(i + 1);
							i = i - 1;
				}
			} 
		} 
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
		style="display: block; width: 35%; height: 200px; top: 15px; left: 30%;">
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
				<p class="h1"
                    style="font-family: cambria; text-align: center; color: #387403;">Create
                    Volume Lots
                    
                    <c:if test="${uId eq 'root'}">
                        <a href="${pageContext.request.contextPath}/lotsFileIds"><button
                                class="btn btn-success"
                                style="float: right; margin-right: 10px; cursor: pointer;">Lots File Ids</button></a>
                    </c:if>

                    <c:if test="${uId eq 'root'}">
                        <a href="${pageContext.request.contextPath}/lotsFilesStatus"><button
                                class="btn btn-success"
                                style="float: right; margin-right: 10px; cursor: pointer;">Lots Files Status
                                </button></a>
                    </c:if>
                </p>
				<div>
					<form action="createVolumeLotsRequest" id="RegisterForm"
						method="POST">
						<table style="">
							<tr>
								<td><label for="districts"><b>District<span
											style="color: red">&#42;</span>:
									</b></label> <select class="form-control"
									style="height: 36px; width: 210px;" id="district"
									name="district" onchange="selectSubDistrictDropdown();"
									required>
										<option class="form-control" value="Select">Select</option>
										<c:forEach items="${allDistricts}" var="district">
											<option class="form-control" value="${district}">${district}</option>
										</c:forEach>
								</select></td>
								
								<td><label for="subDistrict"><b>Sub-Registrar<span
											style="color: red">&#42;</span>:
									</b></label> <select class="form-control"
									style="height: 36px; width: 210px;" id="subDistrict"
									name="subDistrict" onchange="selectYearDropdown();" required>
										<option class="form-control" value="Select">Select</option>

								</select></td>
                                
								<td><label for="year"><b>Year<span
											style="color: red">&#42;</span>:
									</b></label><br> <select class="form-control"
									style="height: 36px; width: 210px;" id="year" name="year">
										<option class="form-control" value="Select">Select</option>
								</select></td>
                               
								<td><input type="button" id="mismatchEntry"
									class="btn btn-primary" style="height: 36px; width: 210px;" onclick="formSubmit();"
									value="Search Volumes"></td>
							</tr>
						</table>
					</form>
				</div>
			</div>
		</div>
	</div>
	
	<p style="color: red; font-size: 15px;">
		<strong>*Note Point</strong>
	</p>
	<p style="color: blue; font-size: 13px;">
	     Create Volume Lots generate a list of missing lots file Id and  then <br> we can also create this missing lots File Id in lots main table 
	</p>

	
</div>
<!-- end generate report -->
<c:if test="${ not empty compareFileIds}">
	<div class="row">
		<div class="col-sm-12">
			<form action="generateMissingLots" id="missingLotsForm"
				method="post" class="form-style-8">
				<table id="recordTable" class="table table-responsive display"
					style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">
					<thead>
						<tr>
						<th><input type="checkbox" onclick="toggle1(this);"
											name="checkboxSelected" /></th>
							<th>District</th>
							<th>Sub-District</th>
							<th>FileIds.</th>
						</tr>
					</thead>
					<tbody id="tbody">

						<c:forEach items="${compareFileIds}" var="record">
							<tr>
							    <td style="background: cadetblue; color: white">
							    <input type="checkbox" name="snos1" value="${record}">
							       <input type="hidden" name="year" id="year" value="${year}">
							    </td>
							    <td style="background: cadetblue; color: white" id="district">${district}</td>
								<td style="background: cadetblue; color: white" id="subDistrict">${subDistrict}</td>
								<td style="background: cadetblue; color: white"> <input type="hidden" name="fileId" id="fileId" value="${record}">${record}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				<input type="hidden" name="status" id="status" />
				<input class="btn btn-primary" style="width: 15% !important;"
									type="button"
									onclick="createMissingLots('${report}','1','createLots')"
									value="Create  Lots">
									
				<%-- <input class="btn btn-primary" style="width: 15% !important;"
									type="button"
									onclick="createAllMissingLots('${report}','1','createLots')"
									value="Create All Lots">
				 --%>
			</form>
		</div>
		<br>
	</div>
</c:if>
