<%-- 
    Document   : Create Records, return form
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
	$(document).ready(function() {
		$('#recordTable').DataTable({
			"pagingType" : "full_numbers"
		});
	});

	function toggle1(source) {
		var checkboxes = document.querySelectorAll('input[type="checkbox"]');
		for (var i = 0; i < checkboxes.length; i++) {
			if (checkboxes[i] != source)
				checkboxes[i].checked = source.checked;
		}
	}
	function returnFileData(volumeNumber) {
		//alert("=="+volumeNumber);	
		$.ajax({
			type : 'POST',
			url : 'returnFileData',
			processData : false,
			'contentType' : 'application/json',
			data : volumeNumber,
			success : function(data) {
				document.getElementById("returnForm1").style.display = 'block';
				document.getElementById("volumeNumber").setAttribute('value',
						data[0].volumeNumber);
				document.getElementById("sno").setAttribute('value',
						data[0].sno);
			},
			error : function(error) {
				alert("error" + error);
			}
		});
	}

	/* edit by ankush */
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

	/* author:-kamal
	Api Note:- this method for showing reloader while search  */
	function loader() {
		document.getElementById("loaderReturn").style.display = 'block';
		document.getElementById("returnForm").submit();
	}

	/* author:-kamal
	Api Note:- this method for showing reloader while bulk upload files  */
	function loaderBulk() {

		document.getElementById("district1").value = document
				.getElementById('district').value;
		document.getElementById("subDistrict1").value = document
				.getElementById('subDistrict').value;
		document.getElementById("loaderBulk").style.display = 'block';
		document.getElementById("bulkReturnFiles").submit();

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
	<jsp:include page="../tiles/dashboardSubMenu.jsp" />
</div>


<div class="container form-style-8">
	<div class="row">
		<div class="col-12">
			<p class="h1 text-center text-success">Return Form</p>
		</div>
	</div>
	<form action="${pageContext.request.contextPath}/returnFiles"
		method="POST" class="form-group" id="returnForm">

		<div class="row">
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="districts" class="font-weight-bold">District:</label> <select
					class="form-control" id="district" name="district"
					onchange="selectSubDistrictDropdown(0);" required>
					<option class="form-control" value="Select">Select</option>
					<c:forEach items="${allDistricts}" var="district">
						<option class="form-control" value="${district}">${district}</option>
					</c:forEach>
				</select>
			</div>

			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="subDistrict" class="font-weight-bold">Sub-Registrar:</label>
				<select class="form-control" id="subDistrict" name="subDistrict"
					required>
					<option class="form-control" value="Select">Select</option>

				</select>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6 text-center">
				<input type="button" class="btn btn-info mt-4" value="Search"
					onclick="loader()">
			</div>
		</div>
		<!-- Edit by:-kamal
Api note:-addition of loader in retrun form -->

		<div id="loaderReturn" style="display: none; text-align: center;">
			<img width="100" height="100"
				src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
		</div>
	</form>

	<!-- edit by ankush -->
	<c:if test="${ not empty records}">
		<div class="row">
			<div class="col-sm-12">
				<form action="generateReturnReport" id="reportForm" method="post"
					class="">

					<input type="hidden" name="subDistrict"
						value="${records[1].subDistrict}"> <input type="hidden"
						name="district" value="${records[1].district}"> <input
						type="hidden" name="department" value="register">


					<table id="recordTable" class="table table-responsive"
						style="font-size: 12px; background-color: #2874A6; overflow: scroll; display: inline-block; white-space: nowrap;">
						<thead>
							<tr style="color: white">
								<th></th>
								<th></th>
								<th>District</th>
								<th>Sub-District</th>
								<th>Volume No.</th>
								<th>No. of document</th>
								<th>Documents No.</th>
								<th>Total Pages</th>
								<th>Page Size</th>
								<th>Collected From</th>
								<th>Officials Name Collector</th>
								<th>Designation Collector</th>
								<th>Collection Date</th>
								<th>Vendor Name</th>
								<th>Vendor Designation</th>
								<th>comments</th>
							</tr>
						</thead>
						<tbody id="tbody" style="background: #e6f2ff;">

							<c:forEach items="${records}" var="record">
								<tr>
									<td><input type="checkbox" name="snos"
										value="${record.sno}"></td>
									<td><i onclick="returnFileData('${record.volumeNumber}')"
										class="fa fa-pencil" aria-hidden="true"></i></td>
									<td style="background: cadetblue; color: white">${record.district}</td>
									<td style="background: cadetblue; color: white">${record.subDistrict}</td>
									<td>${record.volumeNumber}</td>
									<td>${record.noOfDocuments}</td>
									<td>${record.documentNumber}</td>
									<td>${record.totalPages}</td>
									<td>${record.pageSize}</td>
									<td>${record.collectedFrom}</td>
									<td>${record.officialsNameCollector}</td>
									<td>${record.designationCollector}</td>
									<td>${record.collectionDate}</td>
									<td>${record.vendorName}</td>
									<td>${record.vendorDesignation}</td>
									<td>${record.comments}</td>
								</tr>
							</c:forEach>
						</tbody>
					</table>
					<div class="row">
						<div class="col-12 text-center">
							<input class="btn btn-success" type="submit"
								value="Generate Report">
						</div>
					</div>
					<div class="row">
						<div class="col-12">
							<p style="color: red;">*Note:- Click on Pencil Icon For
								Return Form</p>
							<p style="color: red;">*Important:- For Bulk Return, Generate
								the report and Enter all important information. Note:- Excel
								convert into CSV</p>
						</div>
					</div>
				</form>
			</div>
		</div>

		<div class="container" style="display: none" id="returnForm1">
			<div class="row">
				<div class="col-sm-12 text-center">
					<p class="h2"
						style="font-family: cambria; text-align: center; color: #387403;">Return
						Form</p>
				</div>
			</div>

			<RegisterForm:form action="registerFiles" id="RegisterForm"
				method="POST" modelAttribute="RegisterForm" class="form-group">
				<div class="row mb-3">
					<div class="col-12">
						<h5>Return Information:</h5>
					</div>
				</div>
				<div class="row">
					<div class="col-lg-3 col-md-4 col-sm-6">
						<label style="font-family: cambria;" for="Court Name">
							Volume Number<span style="color: red">&#42;</span>:
						</label>
						<RegisterForm:input path="volumeNumber" id="volumeNumber"
							readonly="true" list="volumeNumber"
							onkeyup="getHelp('volumeNumber');" class="form-control" />
						<datalist id="volumeNumber"></datalist>
					</div>
					<div class="col-lg-3 col-md-4 col-sm-6">
						<label style="font-family: cambria;" for="returnedTo">
							Returned To<span style="color: red">&#42;</span>:
						</label>
						<RegisterForm:input path="returnedTo" id="returnedTo"
							list="returnedTo" onkeyup="getHelp('returnedTo');"
							class="form-control" />
						<datalist id="returnedTo"></datalist>

					</div>
					<div class="col-lg-3 col-md-4 col-sm-6">
						<label style="font-family: cambria;" for="officialsNameReturner">
							Officials Name Returner<span style="color: red">&#42;</span>:
						</label>
						<RegisterForm:input class="form-control"
							id="officialsNameReturner" path="officialsNameReturner" />

					</div>
					<div class="col-lg-3 col-md-4 col-sm-6">
						<label style="font-family: cambria;" for="designationReturner">
							Designation Returner </label>
						<RegisterForm:input class="form-control" id="designationReturner"
							path="designationReturner" list="designationReturner"
							onkeyup="getHelp('designationReturner');" />
						<datalist id="designationReturner"></datalist>

					</div>
					<div class="col-lg-3 col-md-4 col-sm-6">
						<label style="font-family: cambria;" for="returnDate">
							Return Date<span style="color: red">&#42;</span>:
						</label>
						<RegisterForm:input type="date" path="returnDate" id="returnDate"
							list="returnDate" onkeyup="getHelp('returnDate');"
							class="form-control" />
						<datalist id="returnDate"></datalist>
						<RegisterForm:input type="hidden" path="sno" id="sno" list="sno"
							onkeyup="getHelp('sno');" />
					</div>

				</div>

				<div class="row">
					<div class="col-12 text-center">
						<input class="btn btn-primary" type="submit"
							value="Update Information">
					</div>
				</div>
			</RegisterForm:form>
		</div>
	</c:if>
</div>
<!-- container end -->

<div class="container form-style-8" id="returnBulkForm">
	<div class="row">
		<div class="col-12">
			<p class="h2"
				style="font-family: cambria; text-align: center; color: #387403;">Bulk
				Return File By Excel</p>
			<form action="${pageContext.request.contextPath}/bulkReturnFiles"
				id="bulkReturnFiles" enctype="multipart/form-data" method="post">

				<div class="row">
					<div class="col-lg-8 col-md-12 mt-1 offset-lg-4">
						<p class="font-weight-bold">
							Csv File:<input class="form-control w-50" type="file" id="file"
								name="csv" accept=".csv" required> <input type="hidden"
								name="district1" id="district1" value="dis"> <input
								type="hidden" name="subDistrict1" id="subDistrict1" value="sub">
						</p>

					</div>
				</div>

				<div class="row">
					<div class="col-12 text-center">
						<input type="hidden" value="${uId}" id="userId" name="userId">
						<input type="button" class="btn btn-primary"
							value="UPLOAD INFORMATION" onclick="loaderBulk()">
					</div>
				</div>

				<div class="row">
					<div class="col-12 text-center">
						<div id="loaderBulk" style="display: none; text-align: center;">
							<img width="100" height="100"
								src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
						</div>
					</div>
				</div>
			</form>
			<c:if test="${not empty err}">
				<div id="span" align="center">
					<p style="text-align: center; color: red;" class="h5">${msg}</p>
				</div>
				<div align="center" id="span">
					<a style="color: red;"
						href="${pageContext.request.contextPath}/errFile" class="h6">Click
						here to see Detail...</a>
				</div>
			</c:if>
		</div>
	</div>
</div>

<style>
#tbody i {
	color: seagreen;
}
</style>