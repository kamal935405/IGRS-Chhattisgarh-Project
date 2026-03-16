<%-- 
    Document   : Logs for OC User
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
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

		var url = "getVerifyUserHelp?help=getUser&key=user&value=";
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
		document.getElementById("toDate").value = "dd-mm-yyyy";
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
		if ((fromDate.value != "" && toDate.value === "")
				|| (toDate.value != "" && fromDate.value === "")) {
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
<jsp:include page="../tiles/userVerifySubMenu.jsp" />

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



<div class="form-style-8">

	<p class="h2" style="text-align: center; color: #567080;">${logTitle }
		Logs</p>

	<table width="100%" class="table">
		<tr>
			<td align="center" style="border-top: none;"><input type="radio"
				name="userRadio" id="userRadio" value="User"
				onclick="checkRadio('user');"><label style=""><h5
						style="color: #567080;">&nbsp;&nbsp;UserId</h5></label>&nbsp;&nbsp;&nbsp;&nbsp;
				&nbsp;&nbsp;&nbsp;&nbsp;<input type="radio" name="fileNoRadio"
				id="fileNoRadio" onclick="checkRadio('fileNo')"><label
				style=""><h5 style="color: #567080;">&nbsp;&nbsp;Document
						No.</h5></label></td>
		</tr>
	</table>
	<div>
		<!-- <form action="logsVerifyUser" method="post" id="logForm"> -->
		<form action="${url1 }" method="post" id="logForm">
			<input type="hidden" value="" id="logType" name="logType">
			<!------------------------------------------------------------------------------------
    	 ------------------------------------For User-Id Search ------------------------------
    	-------------------------------------------------------------------------------------->
			<table class="table" id="userTable">
				<tr>
					<td><label for="districts"><b>District:</b></label> <select
						class="form-control" style="height: 36px; width: auto;"
						id="district" name="district"
						onchange="selectSubDistrictDropdown(0);" required>
							<option class="form-control" value="Select">Select</option>
							<c:forEach items="${allDistricts}" var="district">
								<option class="form-control" value="${district}">${district}</option>
							</c:forEach>
					</select></td>
					<td><label for="subDistrict"><b>Sub-Registrar:</b></label> <select
						class="form-control" style="height: 36px; width: auto;"
						id="subDistrict" name="subDistrict"
						onmousedown="selectUserDropdown();"
						onchange="selectUserDropdown(0);" required>
							<option class="form-control" value="Select">Select</option>

					</select></td>
					<td><label for="fileNo"><b>Select User-Id:</b></label> <select
						class="form-control" id="userName" name="userId"
						style="width: auto;" required>
							<option class="form-control" value="Select">Select</option>
					</select></td>

					<td><label for="subDistrict"><b>Date from</b> </label> <br>
						<input type="date" name="fromDate" id="fromDate"
						style="width: auto; height: 35px" onchange="setDateLimit()" /></td>

					<td><label for="subDistrict"><b>To Date</b></label><br> <input
						style="width: auto; height: 35px;" type="date" name="toDate"
						id="toDate" /></td>

				</tr>

				<tr>
					<td style="text-align: center; position: relative; left: 445px;"><input
						class="btn btn-primary" type="button" value="Search"
						onclick="submitForm()"></td>

				</tr>

				<tr>
					<td><small class="text-danger">Date select between 10
							day's only*</small></td>
				</tr>
			</table>
		</form>
		<!------------------------------------------------------------------------------------
    	 ------------------------------------For File Search ------------------------------
    	-------------------------------------------------------------------------------------->
		<!-- <form action="logsQCUserwithdoc" method="post" id="logForm"> -->
		<form action="${url2 }" method="post" id="logForm">
			<table class="table" id="fileNoTable" style="display: none;">
				<tr>

					<td><label for="districts"><b>District:</b></label> <select
						class="form-control" style="height: 36px; width: auto;"
						id="district1" name="district"
						onchange="selectSubDistrictDropdown(1);" required>
							<option class="form-control" value="Select">Select</option>
							<c:forEach items="${allDistricts}" var="district">
								<option class="form-control" value="${district}">${district}</option>
							</c:forEach>
					</select></td>
					<td><label for="subDistrict"><b>Sub-Registrar:</b></label> <select
						class="form-control" style="height: 36px; width: auto;"
						id="subDistrict1" name="subDistrict" required>
							<option class="form-control" value="Select">Select</option>

					</select></td>
					<td><label for="fileNo"><b>Enter Document No:</b></label><br>
						<input type="text" id="fileNo" name="fileNo"
						style="height: 36px; width: auto;"></td>
					<td><input class="btn btn-primary" style="margin-top: 26px"
						type="submit" value="Search"></td>
				</tr>

			</table>
		</form>
	</div>
</div>

<c:if test="${not empty logs}">
	<div class="form-style-8">

		<form action="generateLogReport" action="get">
			<table id="logTable" class="table display">
				<thead style="background-color: #2874A6; color: white;">
					<tr>
						<th style="width: 70px">User Id</th>
						<th>File Id</th>
						<th>Activity</th>
						<th style="width: 70px">Date</th>
						<th>Time</th>
						<th style="width: 120px">MAC Address</th>
						<th style="width: 140px">Device Name</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${logs}" var="log">
						<tr>
							<td><c:out value="${log.userId}" /></td>
							<td><c:out value="${log.fileId}" /></td>

							<td>
								<c:out value="${log.activity}" />
							</td>

							<%-- <td><c:out value="${log.activity}" /></td> --%>
							<td><c:out value="${log.date}" /></td>
							<td><c:out value="${log.time}" /></td>
							<td><c:out value="${log.macId}" /></td>
							<td><c:out value="${log.deviceName}" /></td>
						</tr>
					</c:forEach>
				</tbody>
			</table>
			<c:if test="${not empty logsMain}">	
			<a class="nav-link" href="${pageContext.request.contextPath}/generateLogsReportForQC?userId=${logs[0].userId} ">
						<input class="btn btn-success" type="button" 
							value="Generate Report For Testing" ></a>
			</c:if>	
			
		<c:if test="${not empty userIdlogs}">	
			<a class="nav-link" href="${pageContext.request.contextPath}/generateLogsReportForUpdate?userId=${logs[0].userId} ">
						<input class="btn btn-success" type="button" 
							value="Generate Report For Update " ></a>
		</c:if>	
		
		</form>
	</div>
</c:if>
