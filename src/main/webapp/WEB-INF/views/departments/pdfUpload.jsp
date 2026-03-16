<%-- 
    Document       : Bulk pdf Upload
    Author         : @Ankush
    Date           : 11-11-2021
    
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<script type="text/javascript"
	src="<c:url value='staticResources/scripts/popper.js'/>"></script>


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

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}

	function uploadData() {
		document.getElementById('uploadButton').disabled = true;
		var allPdf = document.getElementById('allPdf').files;
		var l = allPdf.length;

		//alert(district + " : " + subDistrict);
		//return;
		if (l > 0) {
			var district = document.getElementById('district').value;
			var subDistrict = document.getElementById('subDistrict').value;
			if (district == "Select" && subDistrict == "Select") {
				document.getElementById('uploadButton').disabled = false;
				setContent('Please select district & subDistrict');
				return;
			}
			upload(0);
			document.getElementById('loaderG').style.display = 'block';
			document.getElementById('uploadButton').style.display = 'none';
			//check pdf district code

		} else {
			document.getElementById('uploadButton').disabled = false;
			setContent("Please select pdf");
		}

	}

	function upload(index) {
		var allPdf = document.getElementById('allPdf').files;
		var currentPdf = allPdf[index];

		var district = document.getElementById('district').value;
		var subDistrict = document.getElementById('subDistrict').value;

		//show request number
		document.getElementById('showNumber').innerHTML = currentPdf.name
				+ "  " + index + " / " + allPdf.length;

		//check subDistrict code
		if (!checkDistrictCode(currentPdf)) {
			setContent("Sub-District code invalid for file name = "
					+ currentPdf.name);
			return;
		}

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
					url : "uploadBulk3",
					data : data,
					processData : false,
					contentType : false,
					cache : false,
					//async : false,
					success : function(data) {
						if (data == "success") {
							document.getElementById('loaderG').style.display = 'none';
							document.getElementById('statusLink').style.display = 'block';
							document.getElementById('uploadButton').style.display = 'block';
							document.getElementById('uploadButton').disabled = false;
							//setContent("Upload Success! Please Download Status");

							setContent("Upload Success !");
						} else
							upload(data);

					},
					error : function(e) {
						console.log("Pdf not uploaded:" + currentPdf.name);
						upload((parseInt(index)) + 1);
						/* document.getElementById('loaderG').style.display = 'none';
						document.getElementById('statusLink').style.display = 'block'; */
					}
				});

	}

	//for subdistrict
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
				options = options + '<option value="' + val[i] + '">' + val[i]
						+ "</option>";
			subDistrictMenu.innerHTML = options;
		}
	}

	function checkDistrictCode(currentPdf) {
		//getting subDistrict special code form file id 
		var dis = document.getElementById('district').value.toUpperCase();
		var subDis = document.getElementById('subDistrict').value.toUpperCase()
				.split("(")[0];

		var StartIndex = 0;
		var EndIndex = 0;
		var matchWOrd = null;

		var str = currentPdf.name;
		var file = str.split(".")[0];
		var length = file.length;

		for (var j = 0; j < length; j++) {

			let temp = file.charAt(j)

			if (temp >= 'A' && temp <= 'Z')
				if (StartIndex == 0) {
					StartIndex = j;
				} else {
					EndIndex = j;
				}

		}

		//in file id sub district code
		var code = file.substring(StartIndex, EndIndex + 1);
		if (code.length > 2) {
			//special condition for Koriya(Bharatpur)
			if (dis == "KORIYA" && subDis == "BHARATPUR") {
				if (code.substring(0, 3) == "BHT")
					return true;
				else
					return false
			}
			//VolumeSequenceServiceImpl.java
			//special condition for SARGUJA(BALRAMPUR)
			if (dis == "SARGUJA" && subDis == "BALRAMPUR") {
				if (code.substring(0, 3) == "BAL")
					return true;
				else
					return false;
			}

			//first 2 char only
			matchWOrd=code.substring(0,2);
		}

		else {
			matchWOrd = code;
		}

		var Districtcode = districtData.chhattisgarh['districtData'][dis][subDis];

		if (Districtcode == matchWOrd)
			return true;
		return false;
	}
</script>
<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content" style="width: 40%;">
			<div class="base-container">
				<br>
				<p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="confBtn"
					style="margin-left: 45%; background-color: green; color: #ffffff;">
					<p class="h6" style="text-align: center;"
						onclick="document.getElementById('myModal').style.display='none'">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>

<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 150px; top: 15px;">
		<div class="modal-header"
			style="background-color: #387403; height: 88px; display: contents;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none';document.getElementById('loaderG').style.display='none';"
				style="color: #FFFFFF;">&times;</span>
			<p style="text-align: center; color: #ffffff;" class="h3"
				id="authContentPara"></p>
		</div>
	</div>
</div>


<div class="form-style-8">
	<p class="h2"
		style="font-family: cambria; text-align: center; color: #387403;">Bulk
		Upload</p>


	<c:if test="${uId eq 'root'}">
		<p class="h3"
			style="font-family: cambria; text-align: right; color: #red;">
			<a href="${pageContext.request.contextPath}/bulkPdfReplace">BULK
				PDF REPLACE</a>
		</p>
	</c:if>

	<center>
		<div id="loaderG" style="display: none;">
			<img
				src="${pageContext.request.contextPath}/staticResources/images/ajax-loader (1).gif" />
			<p id="showNumber" class="h3"></p>
		</div>
	</center>
	<form enctype="multipart/form-data" method="post">

		<label>Select Folder:<br></label> <input type="file"
			name="allPdf" id="allPdf" multiple required /><label for="districts"><b>District:</b></label>
		<select style="height: 36px;" id="district" name="district"
			onchange="selectSubDistrictDropdown();" required>
			<option class="form-control" value="Select">Select</option>
			<c:forEach items="${allDistricts}" var="district">
				<option class="form-control" value="${district}">${district}</option>
			</c:forEach>
		</select> <label for="subDistrict"><b>Sub-Registrar:</b></label> <select
			style="height: 36px;" id="subDistrict" name="subDistrict" required>
			<option class="form-control" value="Select">Select</option>

		</select>
		<button type="button" class="btn btn-success" id="uploadButton"
			onclick="uploadData()" style="margin-left: 20px; cursor: pointer;">Upload</button>
	</form>

	<div id="statusLink" class="text-center mt-3" style="display: none;">
		<a class="h3 text-danger"
			href="${pageContext.request.contextPath}/downloadExcelFileStatus"
			style="cursor: pointer;"> Download Upload Status </a>
	</div>
</div>
<style>
.modal-content {
	width: 35%;
	height: 150px;
	top: 45px;
	margin: 2% 32%;
}

.modal-header {
	background-color: #387403;
	height: inherit;
}
</style>
