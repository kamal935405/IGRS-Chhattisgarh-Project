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
		
	    var url = "getVerifyUsers";
	    if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		try {
			request.onreadystatechange = setVerifyUsers;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
			alert(e);
		}		

	});		
	
	
	function setVerifyUsers() {
		var yearMenu = document.getElementById("verifyUserIds");
		var options;
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			yearMenu.innerHTML = options;
		}
	}

	function submitForm() {
		
		/* var userName = document.getElementById("verifyUserIds").value;
		if ( userName == ""|| userName == 'Select') {
			setContent("Please select district, subdistrict and User !");
			return;
		} */
		document.getElementById("verifyUserReport").submit();
	}

	function setContent(msg) {
		document.getElementById("authModal").style.display = 'block';
		document.getElementById("authContentPara").innerHTML = msg;
	}
	
	
	function csvTemplate() {
			window.location = "csvTemplateForVerifyUsers";
	}
	
	
	function setCsvForStatus(input) {
		var file = input.files;
		document.getElementById("statusCsv").files = file;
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
	<p class="h2" style="text-align: center; color: #567080;">Verify
		Users Report</p>
	<BR>

	<form action="verifyUserReport" id="verifyUserReport" enctype="multipart/form-data" method="post" >
		<table class="table" id="userTable">
			<tr>
				<td colspan="4"><a href="#" onclick="csvTemplate();"
					style="text-decoration: none;">Download Csv Template</a></td>
			</tr>
			<tr>
				<td><label for="Csv File"><b>Csv File:</b></label><br> <input
					style="width: 250px; height: 35px; margin-top: 7px;" type="file"
					id="file" name="csv" accept=".csv" required
					></td>

				<td><label for="fileNo"><b>Select Verify User-Ids:</b></label>
					<select class="form-control" style="height: 10%;"
					id="verifyUserIds" name="verifyUserIds" required="true"
					multiple="true">
						<option class="form-control" value="Select">Select</option>
				</select></td>

				<td><label for="datefrom"><b>Select Month</b></label> <input
					type="month" class="form-control" id="month" name="month">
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
			
			    <th>Month</th>
				<th>Approve Files</th>
				<th>Reject Files</th>
				<th>Total Files</th>
			</tr>
		</thead>
		<tbody id="tbody" style="background: #e6f2ff;">
		<c:if test="${ not empty verifyUserWorkReport}">
		<c:forEach items="${verifyUserWorkReport}" var="verifyWorkReport">
		<tr>
		 <td>${verifyWorkReport.Month}</td>
		 <td>${verifyWorkReport.Approved}</td>
		 <td>${verifyWorkReport.Reject}</td>
		 <td>${verifyWorkReport.Total}</td>
		</tr>
		</c:forEach>		
		</c:if>		
		
		</tbody>
	</table>
	<a class="btn btn-danger" href="/exportVendorsReport">Export</a>
</div>
