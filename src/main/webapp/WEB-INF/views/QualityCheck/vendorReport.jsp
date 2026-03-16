<%-- 
    Document   : Verify vendor User Dashboard
    Author     : Preeti
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>
<script type="text/javascript">
	$(document).ready(function() {
		$('#userTableVerify').DataTable({
			"pagingType" : "full_numbers"
		});
	});
	var district ;
	function selectSubDistrictDropdown(search) {
		district= document.getElementById('district');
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
	function selectUserDropdown() {
		var subDistrict = document.getElementById('subDistrict');
		
		subDistrict=	subDistrict.value;
		var url = "vendorHelp?subDistrict="+subDistrict+"&district="+district.value;
		
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		try {
			request.onreadystatechange = setUser;
			request.open("GET", url, false);
			request.send();
		} catch (e) {
			alert(e);
		}
	}
	function setUser() {
		var userMenu = document.getElementById("userName");
		var options;
		if (request.readyState == 4) {
			console.log(request.responseText.split('<@>'));
			var val = request.responseText.split('<@>');
			console.log(val);
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			userMenu.innerHTML = options;
		}
	}

	function submitForm() {
		var district = document.getElementById('district').value;
		var subDistrict = document.getElementById('subDistrict').value;
		var userName = document.getElementById("userName").value;
		if (district == "" || district == 'Select' || subDistrict == ""
				|| subDistrict == 'Select' || userName == ""
				|| userName == 'Select') {
			setContent("Please select district, subdistrict and User !");
			return;
		}
		document.getElementById("vendorReportForm").submit();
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

<jsp:include page="../tiles/userVerifySubMenu.jsp" />


<div class="form-style-8">
	<p class="h2" style="text-align: center; color: #567080;">Vendor
		Report</p>
	<BR>

	<form action="vendorReportForTable" method="POST" id="vendorReportForm">
		<!------------------------------------------------------------------------------------
    	 ------------------------------------For User-Id Search ------------------------------
    	-------------------------------------------------------------------------------------->
		<table class="table" id="userTable">
			<tr>
				<td><label for="districts"><b>District:</b></label> 
				<select	class="form-control" style="height: 36px; width: 210px;"
					id="district" name="district"
					onchange="selectSubDistrictDropdown(0);" required>
						<option class="form-control" value="Select">Select</option>
						<c:forEach items="${allDistricts}" var="district">
							<option class="form-control" value="${district}">${district}</option>
						</c:forEach>
				</select></td>
				<td><label for="subDistrict"><b>Sub-Registrar:</b></label> <select
					class="form-control" style="height: 36px; width: 210px;"
					id="subDistrict" name="subDistrict"
					onmousedown="selectUserDropdown();"
					onchange="selectUserDropdown(0);" required>
						<option class="form-control" value="Select">Select</option>
				</select></td>
				<td><label for="fileNo"><b>Select Vendor-Id:</b></label> <select
					class="form-control" id="userName" name="vendorId"
					style="width: 210px;" required>
						<option class="form-control" value="Select">Select</option>
				</select></td>
				<td><label for="datefrom"><b>Date From</b></label>
  <input type="month" class="form-control" id="month" name="month">
				</td>
			</tr>
			<tr>
				<td style="text-align: center; position: relative; left: 300px;"><input
					class="btn btn-primary" type="button" value="Search"
					onclick="submitForm()"></td>
			</tr>

			<tr>
			</tr>
		</table>
	</form>
</div>

<div class="form-style-8">
	<table id="userTableVerify" class="display" style="width: 100%">
		<thead
			style="font-size: 15px; background-color: #2874A6; white-space: nowrap;">
			<tr style="color: white">
				<th>Vendor-Id</th>
				<th>Date</th>
				<th>Approve Files</th>
				<th>Reject Files</th>
				<th>Total Files</th>
			</tr>
		</thead>
		<tbody id="tbody" style="background: #e6f2ff;">
		<c:if test="${ not empty vendorLogs}">
		<c:forEach items="${vendorLogs}" var="vendorlog">
		<tr>
		 <td>${vendorlog.userId}</td>
		 <td>${vendorlog.userDate}</td>
		 <td>${vendorlog.userApproved}</td>
		 <td>${vendorlog.userReject}</td>
		 <td>${vendorlog.userTotal}</td>
		</tr>
		</c:forEach>		
		</c:if>		
		
		</tbody>
	</table>
	<a class="btn btn-danger" href="/exportVendorsReport">Export</a>
</div>
