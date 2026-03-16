<%-- 
    Document   : Files Info
    Created on : 25 10, 2021, 01:00:32 PM
    Author     : Preeti Rani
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
<link
	href="https://code.jquery.com/ui/1.10.4/themes/ui-lightness/jquery-ui.css"
	rel="stylesheet">
<!-- <script src = "https://code.jquery.com/jquery-1.10.2.js"></script> -->
<script src="https://code.jquery.com/ui/1.10.4/jquery-ui.js"></script>

<script type="text/javascript">
	var request, fileId, urlParms = "";
	$(document).ready(function() {
		$('#recordTable').DataTable({
			"pagingType" : "full_numbers"
		});
		$('#recordTable2').DataTable({
			"pagingType" : "full_numbers"
		});
	});

	$("#col3_filter").datepicker({
		onSelect : function(dateText, inst) {
			var dateSelect = $('#col3_filter').val();
			var arr = dateSelect.split('/');
			var newDate = arr[1] + '-' + arr[0] + '-' + arr[2];
			$('#recordTable1').DataTable().column(3).search(newDate).draw();
		}
	});

	$(document).ready(function() {
		$('#recordTable').DataTable({
			"pagingType" : "full_numbers"
		});
	});

	function formateDOR(id) {
		//handle backspace event 
		if (event.keyCode == 8)
			return;
		var date = $("#" + id).val();
		date = date.trim();

		if (date.length == 2) {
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
		$("#" + id).val(date);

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
		var options = "<option value=''>Select</option>";
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			subDistrictMenu.innerHTML = options;
		}
	}

	function selectUserDropdown() {
		var subDistrict = document.getElementById('subDistrict');

		var url = "getHelp?help=getUser&key=user&value=";
		for (var i = 0; i < subDistrict.length; i++) {
			if (subDistrict.options[i].selected) {
				url = url + subDistrict.options[i].value + ",";
			}
		}
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		try {
			request.onreadystatechange = setUser;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
			alert(e);
		}
	}
	function setUser() {
		var userMenu = document.getElementById("userName");
		var type = document.getElementById("type").innerHTML;
		var options = "<option value=''>Select</option>";
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++) {
				var value = val[i];
				if (type == "IGRS") {
					if (value.includes("UploadUser") == false
							&& value.includes("Neel") == false
							&& value.includes("VerifyUser") == false
							&& value.includes("CHIPS") == false
							&& value.includes("IGRS") == false) {
						options = options + '<option value="'+val[i]+'">'
								+ val[i] + "</option>";
						userMenu.innerHTML = options;
					}
				} else {
					if (value.includes("Neel") == true
							|| value.includes("VerifyUser") == true) {
						options = options + '<option value="'+val[i]+'">'
								+ val[i] + "</option>";
						userMenu.innerHTML = options;
					}
				}
			}
		}
	}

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
	
	/* author:kamal
	Api note: this mathod used for showing loader while data search  */
	function submitFrom() {
		var district = $('#district').val();
		if (district == 'Select') {
			setContent("District are mandatory !");
		} else {
			//update by ankush on 26-05-2022
			var msg = "Search data only with District:" + district;
			urlParms = "district=" + district;
			district;
			var subDistrict = $('#subDistrict').val();
			if (subDistrict != 'Select' && subDistrict != '') {
				msg = msg + " and Sub-District:" + subDistrict;
				urlParms = urlParms + "&subDistrict=" + subDistrict;
			}
			var userName = $('#userName').val();
			if (userName != 'Select' && userName != '' && userName != undefined) {
				msg = msg + " and User:" + userName + " (Last 5 day's)";
				urlParms = "&userName=" + userName;
			}
			setContent(msg);

			// alert("I am an alert box!");
			document.getElementById("loaderFileInformation").style.display = 'block';
			localStorage.setItem("urlParms", urlParms);
			document.getElementById("filesInfoForm").submit();
		}
	}

	function setContent(msg) {
		document.getElementById("authModal").style.display = 'block';
		document.getElementById("authContentPara").innerHTML = msg;
	}
	function generatePandingReport() {
		alert("Inside generate panding report form");
		document.getElementById('reportForm').submit();
	}
	function exportFileInfoAll() {

		var status = $('#status').val();
		var urlParms;
		if (!localStorage.getItem("urlParms")) {
			urlParms = ""
		} else
			urlParms = localStorage.getItem("urlParms");
		window.location = "exportFileInfoAll?" + urlParms + "&status=" + status;
	}
</script>
<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 220px; top: 15px; margin-left: 435px;">
		<div class="modal-header" style="background-color: #387403;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none'"
				style="color: #FFFFFF; margin-left: 385px; cursor: pointer;">&times;</span>
		</div>
		<p style="text-align: center; color: #ffffff;" class="h3 mt-3"
			id="authContentPara"></p>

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
<div id="txt">
<jsp:include page="../tiles/dashboardSubMenu.jsp" />
</div>
  <!--   edit by:-kamal
	Api Note:- show loader while search [change in line no:149 to 154] -->
	<form action="filesInfo" id="filesInfoForm" method="POST"
		class="form-style-8">
	<p class="h1"
			style="font-family: cambria; text-align: center; color: black;">${districtShow}
			Status Information</p>
		<div class="card-group" style="height: 104%;">
			<div class="card" style="border-radius: 1%">
				<h4 class="card-title text-center"></h4>
				<div class="card-body">
					<div class="card-group">
						<div class="card bg-info text-center m-1">
							<h4 class="card-title">Total Approved Files By
								${districtShow}</h4>
							<div class="card-body text-center">
								<span><i class="fa fa-check" aria-hidden="true"
									style="font-size: 70px;"></i></span>
								<p class="card-text" style="text-decoration: none !important;">${allApprovedIGRSData}</p>
							</div>
						</div>
						<div class="card bg-info text-center m-1">
							<h4 class="card-title">Total ${statusTitle } Files By
								${districtShow}</h4>
							<div class="card-body text-center">
								<span><i class="fa fa-clock-o" aria-hidden="true"
									style="font-size: 70px;"></i></span>
								<p class="card-text" style="text-decoration: none !important;">${allPendingIGRSData}</p>
							</div>
						</div>
					</div>
				</div>
			</div>
		</div>
	<div class="row">
		<div class="col-12 text-center">
		<h6>
			Select district drop to check status
			<p id="type">${type}</p>
		</h6>
		</div>
	</div>
	<div class="row">
		<div class="col-lg-3 col-md-4 col-6">
			<label for="districts"><b>District:</b></label> <select
				class="form-control" id="district" name="district"
				onchange="selectSubDistrictDropdown();"
				onmousedown="selectSubDistrictDropdown();" required>
				<option class="form-control" value="Select">Select</option>
				<c:forEach items="${allDistricts}" var="district">
					<option class="form-control" value="${district}">${district}</option>
				</c:forEach>
			</select>


		</div>
		<div class="col-lg-3 col-md-4 col-6">
			<label for="subDistrict"><b>Sub-Registrar:</b></label> <select
				class="form-control" id="subDistrict" name="subDistrict"
				onmousedown="selectUserDropdown();"
				onchange="selectUserDropdown(0);" required>
				<option class="form-control" value="Select">Select</option>
			</select>

		</div>

		<c:if test="${uId ne 'IGRS' && uId ne 'CHIPS'}">
			<div class="col-lg-3 col-md-4 col-6">
				<label for="fileNo"><b>Select User-Id:</b></label> <select
					class="form-control" id="userName" name="userName" required>
					<option class="form-control" value="Select">Select</option>
				</select>
			</div>
		</c:if>
		<div class="col-lg-3 col-md-4 col-6">
			<label><b>Date from</b> </label> <br> <input type="text"
				name="fromDate" id="fromDate" onchange="setDateLimit()"
				onkeyup="formateDOR('fromDate')" maxlength="10"
				placeholder="dd-mm-yyyy" class="form-control" />

		</div>
		<div class="col-lg-3 col-md-4 col-6">
			<label for="subDistrict"><b>To Date</b></label><br> <input
				type="text" name="toDate" onkeyup="formateDOR('toDate')"
				placeholder="dd-mm-yyyy" id="toDate" class="form-control" />
		</div>
	</div>
	<div class="row mt-2">
		<div class="col-12 text-center">
			<!-- hidden data -->
			<input type="hidden" name="uId" value="${uId}"> <input
				type="hidden" name="status" value="${status}" id="status">
			<!-- 	button -->
			<input type="button" class="btn btn-primary w-25"
				onclick="submitFrom()" value="Search">
		</div>
	</div>

	<div id="loaderFileInformation"
		style="display: none; text-align: center;">
		<img width="100" height="100"
			src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
	</div>
</form>

<c:if test="${not empty allPendingDistricts}">
	<div class="col-sm-12" id="filesDetails">
		<!-- 	====================== Start Table =============================== -->
		<div class="container" style="width: 100%">
			<div class="row">
				<div class="col-sm-12">
					<form action="generateReportFilesInfo" id="reportForm"
						method="post" class="form-style-8">
						<div>
							<center>
								<h4>
									<b>Pending Data</b> ==${allPendingDistricts}
								</h4>
							</center>
							<div style="float: left; color: darkred;">



								<!-- 	Search Start -->



								<!-- 	Search End -->


							</div>
						</div>
						<table id="recordTable1" class="table display"
							style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">

							<thead>
								<tr style="color: white">
									<th>Status</th>
									<th>District</th>
									<th>Sub-District</th>
									<th>Uploaded Date</th>
									<th>Uploaded By - UserId</th>
									<th>Pending Total PDFs</th>
									<!-- <th>Details</th> -->
								</tr>
								
							</thead>
							<tbody id="tbody" style="background: #e6f2ff;">
						
								<c:forEach items="${allPendingDistricts}" var="allDistricts">
										<tr>
										 <td style="background: #ffb3b3; color: darkred;">Pending</td>
											 <td>${allDistricts.approvedDistrictName}</td>
											 <td>${allDistricts.pendingSubDistrictName}</td>
									 		<td>${allDistricts.pendingUploadData}</td>
										    <td>${allDistricts.pendingUploadedBy}</td>  
											<td>${allDistricts.pandingFiles}</td> 
											<!-- <td><button class="btn btn-default">Check...</button></td>  -->
										</tr>
								</c:forEach>
							</tbody>
						</table>
						<div class="row">
							<div class="col-12">
								<a href="${pageContext.request.contextPath}/exportFileInfoAll"
									class="btn btn-success m-3">All Export</a> <a
									href="${pageContext.request.contextPath}/exportFileInfo"
									class="btn btn-success">Export</a>

							</div>
						</div>
					</form>
				</div>
			</div>
		</div>
		<br>

		<!-- 	====================== End Table =============================== -->



	</div>
</c:if>
<c:if test="${not empty allApprovedDistricts}">
	<div class="col-sm-12">
		<!-- 	====================== Start Table =============================== -->
		<div class="container form-style-8">

			<div class="row">
				<div class="col-sm-12">
					<form action="pendingFiles" id="approvedFilesSearch" method="post"
						class="">
						<div class="text-center">
							<h4>
								<b>Data</b>
							</h4>

							<div style="float: left; color: darkred;">


								<!-- 	Search Start -->



								<!-- 	Search End -->

							</div>
						</div>

						<table id="recordTable2" class="table table-responsive display"
							style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">
							<thead>
								<tr style="color: white">
									<th>District</th>
									<c:if
										test="${allApprovedDistricts[0].approvedSubDistrictName ne '-'}">
										<th>Sub-District</th>
									</c:if>
									<c:if test="${allApprovedDistricts[0].approvedData ne '-'}">
										<th>Date</th>
									</c:if>
									<c:if test="${allApprovedDistricts[0].approvedBy ne '-'}">
										<th>UserId</th>
									</c:if>
									<th>Approved Total PDFs</th>
									<c:if test="${allApprovedDistricts[0].pendingFiles ne '-'}">
										<th>Pending Total PDFs</th>
									</c:if>
									<!-- <th>Details</th> -->
								</tr>
							</thead>
							<tbody id="tbody" style="background: #e6f2ff;">
								<c:forEach items="${allApprovedDistricts}" var="allDistricts">
									<tr>
										<td>${allDistricts.approvedDistrictName}</td>
										<c:if
											test="${allApprovedDistricts[0].approvedSubDistrictName ne '-'}">
											<td>${allDistricts.approvedSubDistrictName}</td>
										</c:if>
										<c:if test="${allApprovedDistricts[0].approvedData ne '-'}">
											<td>${allDistricts.approvedData}</td>
										</c:if>
										<c:if test="${allApprovedDistricts[0].approvedBy ne '-'}">
											<td>${allDistricts.approvedBy}</td>
										</c:if>
										<td>${allDistricts.approvedFiles}</td>
										<c:if test="${allApprovedDistricts[0].pendingFiles ne '-'}">
											<td>${allDistricts.pendingFiles}</td>
										</c:if>
										<!-- <td><button class="btn btn-default">Check...</button></td>  -->
									</tr>
								</c:forEach>
								
								
								
							</tbody>
							
						</table>

						<div class="row">
							<div class="col-12">
								<%-- <c:if test="${status ne 'P' }">
									<a href='#' class="btn btn-success m-3"
										onclick="exportFileInfoAll()">All Export</a>
								</c:if> --%>
								<a href="${pageContext.request.contextPath}/exportFileInfo"
									class="btn btn-success">Export</a>

							</div>
						</div>
					</form>
				</div>
				</div>
				</div>
		<br>
		
			<!-- 	====================== End Table =============================== -->		
					
					
				
			</div>
		</c:if>
		
	<c:if test="${not empty allRejectedDistricts}">
			<div class="col-sm-12">
				<!-- 	====================== Start Table =============================== -->
							<div class="container" style="width: 100%">
			<div class="row">
				<div class="col-sm-12">
					<form action="pendingFiles" id="rejectFilesSearch" method="post"
						class="form-style-8">
						<div>
						<center>
										<h4>
											<b>Rejected Data</b>
										</h4>
										</center>
									<div style="float: left; color: darkred;">
										
										
												<!-- 	Search Start -->
		
		<table  border="0" style="width: 100%; margin: 0 auto 2em auto;">
        <thead>
            <tr>
                <th></th>
                <th></th>
            </tr>
        </thead>
        <tbody>
      
        </tbody>
    </table>
   
			
		<!-- 	Search End -->
									</div>
								</div>
						<table id="recordTable3" class="table display"
							style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap;">
							<thead>
								<tr style="color: white">
									<th>Status</th>
									<th>District</th>
									<c:if
										test="${ allRejectedDistricts[0].rejectedSubDistrictName ne '-'}">
										<th>Sub-District</th>
									</c:if>
									<th>Rejected Date</th>
									<!-- <th>Rejected By - UserId</th> -->
									<th>Rejected Total PDFs</th>
									<!-- <th>Details</th> -->
								</tr>
							</thead>
							<tbody id="tbody" style="background: #e6f2ff;">
								<c:forEach items="${allRejectedDistricts}" var="allDistricts">
									<tr>
										<td style="background: #ffb3b3; color: darkred;">Rejected</td>
										<td>${allDistricts.rejectedDistrictName}</td>
										<c:if
											test="${ allRejectedDistricts[0].rejectedSubDistrictName ne '-'}">

											<td>${allDistricts.rejectedSubDistrictName}</td>
										</c:if>
										<td>${allDistricts.rejectedData}</td>
										<%-- <td>${allDistricts.rejectedBy}</td> --%>
										<td>${allDistricts.rejectedFiles}</td>
										<!-- <td><button class="btn btn-default">Check...</button></td>  -->
									</tr>
								</c:forEach>
							</tbody>
						</table>
						<div class="row">
							<div class="col-12">
								<%-- <a href="${pageContext.request.contextPath}/exportFileInfoAll"
									class="btn btn-success m-3">All Export</a> --%>
								<a
									href="${pageContext.request.contextPath}/exportFileInfoReject"
									class="btn btn-success">Export</a>

							</div>
						</div>
					</form>
				</div>
			</div>
		</div>

		<!-- 	====================== End Table =============================== -->
	</div>
</c:if>


