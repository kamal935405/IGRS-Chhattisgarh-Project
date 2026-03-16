<%-- 
    Document   : Logs
    Author     : Preeti
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri = "http://java.sun.com/jsp/jstl/functions" prefix = "fn" %>
<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>
<script type="text/javascript">
	var searchD, searchSubD;
	function checkRadio(radioType) {
		if (radioType == 'user') {
			document.getElementById('fileNoRadio').checked = false;
			document.getElementById('userTable').style.display = 'block';
			document.getElementById('fileNoTable').style.display = 'none';
			document.getElementById('logType').value = 'user';
		} else {
			document.getElementById('userRadio').checked = false;
			document.getElementById('fileNoTable').style.display = 'block';
			document.getElementById('userTable').style.display = 'none';
			document.getElementById('logType').value = 'voucher';
		}
		document.getElementById('logType').value = radioType;
	}
	$(document).ready(function() {
		$('#logTable').DataTable({
			"pagingType" : "full_numbers"
		});
	});

	function selectSubDistrictDropdown(search) {
		searchD = search;

		if (search == 0) {
			var district = document.getElementById('district');
		} else {
			var district = document.getElementById('district1');
		}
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
		//handle backspace event
		if (event.keyCode == 8)
		return;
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
		if (searchD == 0) {
			var subDistrictMenu = document.getElementById("subDistrict");
		} else {
			var subDistrictMenu = document.getElementById("subDistrict1");
		}
		var options;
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
		var options;
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			userMenu.innerHTML = options;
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

	function submitForm() {
		if ((fromDate.value != "" && toDate.value === "") || (toDate.value != "" && fromDate.value === "")) {
		setContent("Please select both date !");
		return;
		}
		document.getElementById("logForm").submit();
	}

	function setContent(msg) {
		document.getElementById("authModal").style.display = 'block';
		document.getElementById("authContentPara").innerHTML = msg;
	}
</script>

<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content" style="width: 40%;">
			<div class="base-container">
				<br>
				<p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="btn btn-success"
					style="margin-left: 45%; margin-bottom: 5%; cursor: pointer;"
					onclick="document.getElementById('myModal').style.display='none'">
					<p class="h5" style="font-family: cambria; text-align: center;">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>

<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 150px; top: 15px; margin-left: 435px;">
		<div class="modal-header" style="background-color: #387403;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none'"
				style="color: #FFFFFF; margin-left: 385px; cursor: pointer;">&times;</span>
		</div>
		<p style="text-align: center; color: #ffffff;" class="h3 mt-3"
			id="authContentPara"></p>

	</div>
</div>





<p class="h2" style="text-align: center; color: #567080;">Logs</p>
<div class="form-style-8 container">
	<table class="table">
		<tbody>
			<tr class="row">
				<td class="col-sm-6" align="right"><input
					type="radio" name="userRadio" id="userRadio" value="User"
					onclick="checkRadio('user');">
					<h5 style="color: #567080;">
						<label style="">UserId</label>
					</h5></td>
				<td class="col-sm-6"><input type="radio"  name="fileNoRadio"
					id="fileNoRadio" onclick="checkRadio('fileNo')">
					<h5 style="color: #567080;">
						<label style="">Document No.</label>
					</h5></td>
			</tr>
		</tbody>
	</table>
	<div class="container">
		<form class="form-group" action="logs" method="post" id="logForm">
			<input class="form-control" type="hidden" value="" id="logType" name="logType">
			<!------------------------------------------------------------------------------------
    	 ------------------------------------For User-Id Search ------------------------------
    	-------------------------------------------------------------------------------------->
			<table class="table" id="userTable" style="display: none;">
				<tr class="row">
					<td class="col"><label for="districts"><b>District:</b></label> <select
						class="form-control" style="height: 36px; width: 210px;"
						id="district" name="district"
						onchange="selectSubDistrictDropdown(0);" required>
							<option class="form-control" value="Select">Select</option>
							<c:forEach items="${allDistricts}" var="district">
								<option class="form-control" value="${district}">${district}</option>
							</c:forEach>
					</select></td>
					<td class="col"><label for="subDistrict"><b>Sub-Registrar:</b></label> <select
						class="form-control" style="height: 36px; width: 210px;"
						id="subDistrict" name="subDistrict"
						onmousedown="selectUserDropdown();"
						onchange="selectUserDropdown(0);" required>
							<option class="form-control" value="Select">Select</option>

					</select></td>
					<td class="col"><label for="fileNo"><b>Select User-Id:</b></label> <select
						class="form-control" id="userName" name="userId"
						style="width: 210px;" required>
							<option class="form-control" value="Select">Select</option>
					</select></td>

					<td class="col"><label for="subDistrict"><b>Date from</b> </label> <br><input
						onkeyup="formateDOR('fromDate')" placeholder="dd-mm-yyyy"  maxlength="10" type="text" name="fromDate" id="fromDate" style="width: 210px;height:35px"
						 /></td>

					<td ><label for="subDistrict"><b>To Date</b></label><br> 
					<input style="width: 210px;height:35px;" type="text" name="toDate" id="toDate" placeholder="dd-mm-yyyy"
					onkeyup="formateDOR('toDate')" maxlength="10"
					 /></td>

				</tr>

				<tr class="row">
					<td class="col text-center"><input
						class="btn btn-primary" type="button" value="Search"
						onclick="submitForm()"></td>

				</tr>

				<tr class="row">
					<td class="col"><small class="text-danger">Date select between 10
							day's only*</small></td>
				</tr>
			</table>
		</form>
		<!------------------------------------------------------------------------------------
    	 ------------------------------------For File Search ------------------------------
    	-------------------------------------------------------------------------------------->
		<form action="logswithdoc" method="post" id="logForm">
			<table class="table" id="fileNoTable" style="display: none;">
				<tr class="row">

					<td class="col"><label for="districts"><b>District:</b></label> <select
						class="form-control" style="height: 36px; width: 210px;"
						id="district1" name="district"
						onchange="selectSubDistrictDropdown(1);" required>
							<option class="form-control" value="Select">Select</option>
							<c:forEach items="${allDistricts}" var="district">
								<option class="form-control" value="${district}">${district}</option>
							</c:forEach>
					</select></td>
					<td class="col"><label for="subDistrict"><b>Sub-Registrar:</b></label> <select
						class="form-control" style="height: 36px; width: 210px;"
						id="subDistrict1" name="subDistrict" required>
							<option class="form-control" value="Select">Select</option>

					</select></td>
					<td class="col"><label  for="fileNo"><b>Enter
								Document No:</b></label><br> <input type="text" id="fileNo"
						name="fileNo" style="height: 36px; width: 210px;"></td>
					<td class="col"><input class="btn btn-primary" style="margin-top: 26px"
						type="submit" value="Search"></td>
				</tr>

			</table>
		</form>
	</div>
</div>

<div class="form-style-8 w-100"  >
<c:if test="${not empty logs}">
	<form action="generateLogReport" action="get">
	  <div class="position-absolute" style="overflow:auto;">
		<table style="" id="logTable">
		  
			<thead style="background-color: #2874A6; color: white;">
				<tr>
					<th  >User Id</th>
					<th >Activity</th>
					<th  >Date</th>
					<th >Time</th>
					<th  >MAC Address</th>
					<th >Device Name</th>
				</tr>
			</thead>
			<tbody>
				<c:forEach items="${logs}" var="log">	
						
				  <tr >
					  
						<td ><c:out value="${log.userId}" /></td>
						<td >
					
    								  
						 <c:choose>
							<%-- <c:when test="${fn:startsWith(log.activity,'1') }">	
							    <c:set var = "activity" value = "${fn:replace(log.activity, '1', 'Logged In')}" /> 
								<c:out value="${activity}" /> 
							 </c:when>
							 <c:when test="${fn:startsWith(log.activity,'2')}">	
								 <c:set var = "activity" value = "${fn:replace(log.activity, '2', 'Logged Out')}" /> 
								 <c:out value="${activity}" /> 
							 </c:when> --%>
							 <c:when test="${fn:startsWith(log.activity,'3') }">	
							    <c:set var = "activity" value = "${fn:substring(log.activity, 1, fn:length(log.activity))}" /> 
								Updated User with id with user + <c:out value="${activity}" /> 
							 </c:when>
							 <c:when test="${fn:startsWith(log.activity,'4') }">	
								  <c:set var = "activity" value = "${fn:substring(log.activity, 1, fn:length(log.activity))}" /> 
								 Uploaded Record of	District: <c:out value="${activity}" /> 
							 </c:when>
							  <c:when test="${fn:startsWith(log.activity,'5') }">	
								  <c:set var = "activity" value = "${fn:substring(log.activity, 1, fn:length(log.activity))}" /> 
								 Retrieve File of  <c:out value="${activity}" /> 
							 </c:when>
							  <c:when test="${fn:startsWith(log.activity,'6') }">	
								  <c:set var = "activity" value = "${fn:substring(log.activity, 1, fn:length(log.activity))}" /> 
								 Viewed File of <c:out value="${activity}" /> 
							 </c:when>
							  <c:when test="${fn:startsWith(log.activity,'7') }">	
								  <c:set var = "activity" value = "${fn:substring(log.activity, 1, fn:length(log.activity))}" /> 
								 Upload Entry of with Id: <c:out value="${activity}" /> 
							 </c:when>
							  <c:when test="${fn:startsWith(log.activity,'8') }">	
							   <c:set var = "activity" value = "${fn:substring(log.activity, 1, fn:length(log.activity))}" /> 
								  Generated Report of District Status <c:out value="${activity}" /> 
							 </c:when>
							  <c:when test="${fn:startsWith(log.activity,'9') }">	
								  <c:set var = "activity" value = "${fn:substring(log.activity, 1, fn:length(log.activity))}" /> 
								 Generated Report of district: <c:out value="${activity}" /> 
							 </c:when>
							  <c:when test="${fn:startsWith(log.activity,'10') }">	
								  <c:set var = "activity" value = "${fn:substring(log.activity, 2, fn:length(log.activity))}" /> 
								 Generate Report with Id: <c:out value="${activity}" /> 
							 </c:when>
						
							 <c:when test="${fn:startsWith(log.activity,'11') }">	
								  <c:set var = "activity" value = "${fn:substring(log.activity, 2, fn:length(log.activity))}" /> 
								  	<!--  For 11 or 12 -->
								 Update file with file id :  <c:out value="${activity}" /> By Cliking on fileId
							 </c:when>
							  <c:when test="${fn:startsWith(log.activity,'13') }">	
								  <c:set var = "activity" value = "${fn:substring(log.activity, 2, fn:length(log.activity))}" /> 
								 Generated Report for assignUser <c:out value="${activity}" /> 
							 </c:when>
							 <c:when test="${fn:startsWith(log.activity,'14') }">	
								   <c:set var = "activity" value = "${fn:substring(log.activity, 2, fn:length(log.activity))}" /> 
								  Uploaded Record with DataEntry of District: <c:out value="${activity}" /> 
							 </c:when>
							 <c:when test="${fn:startsWith(log.activity,'15') }">	
								   <c:set var = "activity" value = "${fn:substring(log.activity, 2, fn:length(log.activity))}" /> 
								  Rejected File of District: <c:out value="${activity}" /> 
							 </c:when>
							  <c:when test="${fn:startsWith(log.activity,'16') }">	
								   <c:set var = "activity" value = "${fn:substring(log.activity, 2, fn:length(log.activity))}" /> 
								  Approved File of District: <c:out value="${activity}" /> 
							 </c:when>
							  <c:when test="${fn:startsWith(log.activity,'17') }">	
								   <c:set var = "activity" value = "${fn:substring(log.activity, 2, fn:length(log.activity))}" /> 
								  Bulk approved By User-Id: <c:out value="${activity}" /> 
							 </c:when>
							  <c:when test="${fn:startsWith(log.activity,'18') }">	
								   <c:set var = "activity" value = "${fn:substring(log.activity, 2, fn:length(log.activity))}" /> 
								  Total Bulk File Approve By UserId:-  <c:out value="${activity}" /> 
							 </c:when>
							 
							 <c:when test="${fn:startsWith(log.activity,'19') }">	
								   <c:set var = "activity" value = "${fn:substring(log.activity, 2, fn:length(log.activity))}" /> 
								   Bulk Approve Volume :-  <c:out value="${activity}" /> 
							 </c:when>
							  <c:otherwise>
					            No comment sir... <c:out value="${log.activity}" /> 
					         </c:otherwise>
					         </c:choose>
						</td>
						<td ><c:out value="${log.date}" /></td>
						<td ><c:out value="${log.time}" /></td>
						<td ><c:out value="${log.macId}" /></td>
						<td><c:out value="${log.deviceName}" /></td>
					</tr>
				
				</c:forEach>
			
			
			
			<!-- Updated by:-  kamal
						       Api note :- addition of all export button on panding file search  -->
					
					
					
						
			</tbody>
					
		</table>
		</div>
<a class="nav-link" href="${pageContext.request.contextPath}/generateLogsReport?userId=${logs[0].userId}&docno=${fileNo} ">
						<input class="btn btn-success" type="button" 
							value="Generate Logs file Report" ></a>


          <!--  &docno=${fileNo} -->
			<%-- ${pageContext.request.contextPath}/generatePandingReport?district=${allDistricts[0].pendingDistrictName}&subDistrict=${allDistricts[0].pendingSubDistrictName} --%>
		</form>

</c:if>

</div>
