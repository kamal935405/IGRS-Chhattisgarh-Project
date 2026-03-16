<%-- 
    Document   : Search Missing volume
    Created on : 13 Sept, 2021, 5:00:32 PM
    Author     : Preeti Rani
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

	$(document).ready(function() {
		$('#recordTable').DataTable({
			"pagingType" : "full_numbers"
		});
		
		var start = 1900;
		 var end = new Date().getFullYear();
		 var options='<option value="Select">Select</option>';
		 
		 var year=document.getElementById("year");
		 for(var y = end; y>=start; y--){
			 options=options+'<option value="'+y+'">'+ y +"</option>";
		 }
		 year.innerHTML=options;
		
	});
	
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
					style="font-family: cambria; text-align: center; color: #387403;">MISMATCH NO OF DOCUMENTS
					
					
					<c:if test="${uId eq 'root'}">
						<a href="${pageContext.request.contextPath}/MismatchEntry"><button
								class="btn btn-success"
								style="float: right; margin-right: 10px; cursor: pointer;">VOLUME NO MISMATCH
								</button></a>
					</c:if>
					
					
					<c:if test="${uId eq 'root'}">
						<a href="${pageContext.request.contextPath}/MismatchDocumentEntry"><button
								class="btn btn-success"
								style="float: right; margin-right: 10px; cursor: pointer;">DOCUMENT
								NO MISMATCH</button></a>
					</c:if>
					
					</p>
				<div>
					<form action="MismatchNoofDocumentsEntry" id="RegisterForm" method="POST">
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
								
								<td><label for="subDistrict"><b>Sub-District<span
											style="color: red">&#42;</span>:
									</b></label> <select class="form-control"
									style="height: 36px; width: 210px;" id="subDistrict"
									name="subDistrict" required>
										<option class="form-control" value="Select">Select</option>

								</select></td>

								<td><label for="year"><b>Year<span
											style="color: red">&#42;</span>:
									</b></label><br> <select class="form-control"
									style="height: 36px; width: 210px;" id="year" name="year">
										<option class="form-control" value="Select">Select</option>
								</select></td>


								<td><input type="button" id="mismatchEntry"
									class="btn btn-primary" onclick="formSubmit();"
									value="Search Mismatch Entry"></td>
							</tr>
						</table>
					</form>
				</div>
			</div>
		</div>
	</div>
	<p style="color:red;font-size:15px;">
    <strong>*Note Point</strong> 
    </p>
    <p style="color:blue;font-size:13px;">
    Mismatch Number of  Document check your Number of Uploaded Documents  with Register Number of documents in Register Logs<br>
    For More Information Contact As
    </p>
	
</div>
<!-- end generate report -->
<c:if test="${ not empty mismatchNoOfDocument}">
<div class="row">
	<div class="col-sm-12">
		<form action="generateMismatchNoOfDocument" id="reportForm"
			method="post" class="form-style-8">
			<table id="recordTable" class="table display"
				style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap; width: 1250px;">
				<thead>
					<tr style="color: white">
						<th>District</th>
						<th>Sub-District</th>
						<th>Volume NO</th>
						<th>Document No in Main</th>
						<th>Document No Register</th>
					</tr>
				</thead>
				<tbody id="tbody" style="background: #e6f2ff;">

					<c:forEach items="${mismatchNoOfDocument}" var="record">
						<tr>
							<td style="background: cadetblue; color: white">${record.district}</td>
							<td style="background: cadetblue; color: white">${record.subDistrict}</td>
							<td style="background: cadetblue; color: white">${record.VolumeNo}</td>
							<td style="background: cadetblue; color: white">${record.documentMain}</td>
							<td style="background: cadetblue; color: white">${record.documentRegister}</td>
						</tr>
					</c:forEach>
				</tbody>
			</table>
				<a class="nav-link" href="${pageContext.request.contextPath}/mismatchNoOfDocumentReport">
						<input class="btn btn-success" type="button" 
							value="Generate Mismatch Report"></a>
			
			
		</form>	
	</div>
	<br>

</div>
</c:if>
