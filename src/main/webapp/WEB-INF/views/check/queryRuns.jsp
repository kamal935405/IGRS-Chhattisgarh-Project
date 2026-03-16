<%-- 
    Document   : Windows For Query Run
    Created on : 26 Sept, 2022, 12:50 AM
   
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
	var request, fileId;
	$(document).ready(function() {
		$('#recordTable1').DataTable({
			"pagingType" : "full_numbers",
			stateSave : true,
			"bDestroy" : true
		});

	});

	function report(sno, right, flage) {
		document.getElementById('searchReportForm').submit();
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

	function formSubmit1() {
		var tableName = document.getElementById("tableName").value;
		if (tableName == "" || tableName == "Select") {
			setContent("Please Select Table Name")
			return false
		}

		else {
			document.getElementById("getSqlRunForm").submit();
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
<div class="container form-style-8">
	<div class="row">
		<div class="col-lg-12 col-12 text-center">
			<p class="h1 text-center"
				style="font-family: cambria; color: #387403;">Run Query</p>
			<div
				style="font-family: cambria; background: black; color: white; padding: 10px 2%;">
				<form action="getSqlRunForm" method="POST" id="getSqlRunForm">
					<div class="row">
						<div class="col-lg-6 col-md-6 col-12">

							<label for="tableName"><b>Table Name<span
									style="color: red">&#42;</span>:
							</b></label> <select class="form-control" id="tableName" name="tableName"
								required>
								<option class="form-control" value="Select">Select</option>
								<c:forEach items="${tablesName}" var="tName">
									<option class="form-control" value="${tName}">${tName}</option>
								</c:forEach>
							</select>
						</div>
					</div>
					<div class="row">
						<div class="col-lg-4 col-md-6 col-12">
							<textarea name="query" rows="20" id="query" cols="100"
								style="color: white; font-size: large; resize: vertical !important; border: 1px solid white;">
			    </textarea>
							<br>
						</div>
					</div>

					<input type="button" onclick="formSubmit1();" value="Run">
				</form>
			</div>
		</div>
	</div>
	<h6 style="color: red;">Waring: Don't Run 'Select' with '*'</h6>
	<c:if test="${not empty num }">
		<h5>Message : ${num} row(s) returned</h5>
	</c:if>
	<c:if test="${ not empty dataList}">
		<h5>Message : ${fn:length(dataList)} row(s) returned</h5>
		<h6>Warning : Don't select</h6>
		<div class="row">
			<div class="col-sm-12">
				<form action="mismatchDocumentReport" id="reportForm" method="post"
					class="form-style-8">
					<table id="recordTable1" class="table display"
						style="font-size: 12px; background-color: #2874A6; display: inline-block; overflow: scroll; white-space: nowrap; width: 1250px;">
						<thead>
							<tr style="color: white">
								<c:forEach var="counter" begin="1"
									end="${fn:length(dataList[0])}">
									<th>${counter}</th>
								</c:forEach>
							</tr>
						</thead>
						<tbody id="tbody" style="background: #e6f2ff;">

							<c:forEach items="${dataList}" var="record">
								<tr>
									<c:forEach items="${record}" var="r">
										<td style="background: cadetblue; color: white">${r}</td>
									</c:forEach>

								</tr>


							</c:forEach>
					</table>


					<%-- <input type="hidden" name="status" id="status" /> <input
					class="btn btn-primary" style="margin-left: 35%; margin-top: 1px;"
					type="button" onclick="report('','${report}','1','')"
					value="Generate Delete Document Report"> --%>
				</form>


			</div>


			<br>

		</div>
	</c:if>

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