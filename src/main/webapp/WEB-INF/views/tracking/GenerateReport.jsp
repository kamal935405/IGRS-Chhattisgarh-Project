<%-- 
    Document   : Search Missing volume
    Created on : 13 Sept, 2021, 5:00:32 PM
    Author     : Preeti Rani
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
	

	//getting json file on page load
	var url = "staticResources/json/chhattisgarhDistrictData.json";
	var districtData = null;
	var xmlhttp = new XMLHttpRequest();
	xmlhttp.onreadystatechange = function() {
		if (xmlhttp.readyState == 4 && xmlhttp.status == 200) {

			districtData = JSON.parse(xmlhttp.responseText);
		}
	};
	//request.onreadystatechange = myFunction;
	xmlhttp.open("GET", url, true);
	xmlhttp.send();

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
	function selectSubDistrictDropdown(input) {
		selectBoxno = input;
		var district;
		if (input == '1')
			district = document.getElementById('district');
		else
			district = document.getElementById('district2');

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
		var subDistrictMenu;
		if (selectBoxno == '1')
			subDistrictMenu = document.getElementById("subDistrict");
		else
			subDistrictMenu = document.getElementById("subDistrict2");

		var options;
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			subDistrictMenu.innerHTML = options;
			request = null;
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

	function uploadData() {
		var allPdf = document.getElementById('allPdf').files;
		var l = allPdf.length;

		//alert(district + " : " + subDistrict);
		//return;
		if (l > 0) {
			var district = document.getElementById('district2').value;
			var subDistrict = document.getElementById('subDistrict2').value;
			if (district == "Select" && subDistrict == "Select") {
				setContent('Please select district & subDistrict');
				return;
			}

			document.getElementById('loaderG').style.display = 'block';
			document.getElementById('uploadButton').style.display = 'none';
			upload(0);
		} else {
			setContent("Please select pdf");
		}

	}
	function upload(index) {
		var allPdf = document.getElementById('allPdf').files;
		var currentPdf = allPdf[index];

		var district = document.getElementById('district2').value;
		var subDistrict = document.getElementById('subDistrict2').value;

		//show request number
		document.getElementById('showNumber').innerHTML = currentPdf.name
				+ "  " + index + " / " + allPdf.length;
		//create form for multipart request
		var data = new FormData();
		data.append('totalRequest', allPdf.length);
		data.append('currentRequest', index);
		data.append('fileName', currentPdf.name);
		data.append('currentPdf', currentPdf);
		data.append('district', district);
		data.append('subDistrict', subDistrict);
		//alert('ok');
		$
				.ajax({
					type : "POST",
					enctype : 'multipart/form-data',
					url : "uploadDeletePdf",
					data : data,
					processData : false,
					contentType : false,
					cache : false,
					//async : false,
					success : function(data) {
						if (data == "success") {
							document.getElementById('loaderG').style.display = 'none';
							document.getElementById('statusLink').style.display = 'block';
							//setContent("Upload Success! Please Download Status");

							setContent("Upload Success !");
						} else
							upload(data);

					},
					error : function(e) {
						document.getElementById('loaderG').style.display = 'none';
						console.log("Pdf not uploaded:" + currentPdf.name);
						upload((parseInt(index)) + 1);
						/* document.getElementById('loaderG').style.display = 'none';
						document.getElementById('statusLink').style.display = 'block'; */
					}
				});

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
					style="font-family: cambria; text-align: center; color: #387403;">GENERATE
					REPORT</p>
				<div>

					<a href="${pageContext.request.contextPath}/mergeDeletedFiles"><button
							class="btn btn-success"
							style="float: right; margin-right: 10px; cursor: pointer;">Merge
							Deleted Files</button></a> <a
						href="${pageContext.request.contextPath}/tempDeletedFiles"><button
							class="btn btn-success"
							style="float: right; margin-right: 10px; cursor: pointer;">Temp
							Deleted Files</button></a>
					<form action="deleteFileReport" id="RegisterForm" method="POST">
						<table style="">
							<tr>
								<td><label for="districts"><b>District<span
											style="color: red">&#42;</span>:
									</b></label> <select class="form-control"
									style="height: 36px; width: 210px;" id="district"
									name="district" onchange="selectSubDistrictDropdown('1');"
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
									name="subDistrict" required>
										<option class="form-control" value="Select">Select</option>

								</select></td>
								<td><input type="button" id="generateReportButton"
									class="btn btn-primary" onclick="formSubmit();"
									value="Generate Report"></td>
							</tr>
						</table>
					</form>
				</div>
			</div>
		</div>
	</div>
</div>
<!-- end generate report -->

<div class="form-style-8" style="padding-top: 15px !important;">
	<div class="container" style="width: 100%">
		<div class="row">
			<div class="col-sm-12">
				<p class="h1"
					style="font-family: cambria; text-align: center; color: #387403;">DELETE
					UPLOAD</p>
				<center>
					<div id="loaderG" style="display: none;">
						<img
							src="${pageContext.request.contextPath}/staticResources/images/ajax-loader (1).gif" />
						<p id="showNumber" class="h3"></p>
					</div>
				</center>
				<form action="deleteFileReport" id="RegisterForm" method="POST">
					<table style="">
						<tr>
							<td><label>Select Folder:<br></label> <input
								type="file" name="allPdf" id="allPdf" multiple required /></td>
							<td><label for="districts"><b>District<span
										style="color: red">&#42;</span>:
								</b></label> <select class="form-control"
								style="height: 36px; width: 210px;" id="district2"
								name="district" onchange="selectSubDistrictDropdown('2');"
								required>
									<option class="form-control" value="Select">Select</option>
									<c:forEach items="${allDistricts}" var="district">
										<option class="form-control" value="${district}">${district}</option>
									</c:forEach>
							</select></td>
							<td><label for="subDistrict"><b>Sub-Registrar<span
										style="color: red">&#42;</span>:
								</b></label> <select class="form-control"
								style="height: 36px; width: 210px;" id="subDistrict2"
								name="subDistrict" required>
									<option class="form-control" value="Select">Select</option>

							</select></td>

							<td><input type="button" id="uploadButton"
								class="btn btn-primary" onclick="uploadData();" value="Upload"></td>
						</tr>
					</table>
				</form>
				<div id="statusLink" class="text-center mt-3" style="display: none;">
					<a class="h3 text-danger"
						href="${pageContext.request.contextPath}/downloadExcelFileStatus"
						style="cursor: pointer;"> Download Upload Status </a>
				</div>
			</div>
		</div>
	</div>
</div>
