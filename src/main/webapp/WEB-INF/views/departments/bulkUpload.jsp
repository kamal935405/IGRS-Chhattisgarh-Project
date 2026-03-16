<%-- 
    Document       : Bulk Upload csv & pdf both
    Author         : Preeti Rani 
    
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<script type="text/javascript"
src="<c:url value='staticResources/scripts/popper.js'/>"></script>

<script type="text/javascript">
	function upload() {
		document.getElementById('buttonUpload').disabled = true;
		var flag = "true";
		var csvFile = document.getElementById('file').value;
		var district = document.getElementById('district').value;
		var subDistrict = document.getElementById('subDistrict').value;
		var userId = document.getElementById('userId').value;
		var file = document.getElementById('folder').files[0];

		if (csvFile == '' || district == 'Select' || subDistrict == 'Select'
				|| file.length == 0)
			{
			setContent('All fields are mandatory!');
			document.getElementById('buttonUpload').disabled = false;
			}
			
		else {
			setContent("This module blocked by administrator");
			//button disbale loaderG
			//document.getElementById("loaderG").style.display='block';

			/* 			
			 var fileExecuteCount = 0;

			var file = document.getElementById('folder').files;
			for (var i = 0; i < file.length; i++) {
				var form = $('#uploadForm')[0];

				var data = new FormData(form);
				data.append('folder',
						document.getElementById('folder').files[i]);
				data.append('pdfCount', file.length);
				data.append('num', i);

				var fileName = document.getElementById('folder').files[i].name;
				//checkMissingFiles[i]= fileName;
				data.append('fileName', fileName);

				if (fileExecuteCount == 0 || fileExecuteCount == i) {
					$
							.ajax({
								type : "POST",
								enctype : 'multipart/form-data',
								url : "uploadBulk",
								data : data,
								processData : false,
								contentType : false,
								cache : false,
								async : false,
								success : function(data) {

									console.log("SUCCESS : ", data);

									if (data.includes('<@>')) {
										var data1 = data.split('<@>');
										var status = data1[0];
										var errorFlag = data1[1];
										fileExecuteCount++;
										//Display Counting
										//document.getElementById('filesCountId').innerHTML = fileExecuteCount;
										if (status == "" || status == "Failed") {
											flag = "false"
										}

									}
									if (fileExecuteCount == file.length) {
										//document.getElementById("loaderG").style.display='none';
										if (flag == "true") {
											//Success
											setContent(' All files have been uploaded successfully.');
										} else {
											setContent(' All files can not be uploaded successfully');
											document
													.getElementById("errorLink").style.display = 'block';
										}
									}
								},
								error : function(e) {
									setContent('Something Wrong! Please reupload or contact with developer.');
									//document.getElementById("loaderG").style.display='none';
								}
							});

			 }
			 /* if (i == file.length - 1) {
			 window.location.href = "downloadExcel";
			 } 

			 }
			 document.getElementById("statusDiv").style.display = 'block';
			 */
		}

	}

	function convert() {
		document.getElementById('convertForm').submit();
	}

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}

	function setContent1(content) {
		document.getElementById('authContentPara1').innerHTML = content;
		document.getElementById('authModal1').style.display = 'block';
	}

	function csvTemplate() {
		var subDistrict = document.getElementById('subDistrict').value;
		var district = document.getElementById('district').value;
		if (subDistrict == 'Select' && district == 'Select')
			setContent('Select valid district or subDistrict!');
		else
			window.location = "csvTemplate?subDistrict=" + subDistrict
					+ "&district=" + district;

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

	function setCsvForStatus(input) {
		var file = input.files;
		document.getElementById("statusCsv").files = file;
	}
</script>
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


<div class="form-style-8" id="formDisable">
	<p class="h2"
		style="font-family: cambria; text-align: center; color: #387403;">Bulk
		Upload</p>
	<p class="h3"
		style="font-family: cambria; text-align: right; color: #red;">
		<a href="${pageContext.request.contextPath}/csvUpload">CSV Upload</a>
		<a href="${pageContext.request.contextPath}/pdfUpload">PDF Upload</a>
		<c:if test="${uId eq 'root'}">
			<a href="${pageContext.request.contextPath}/BulkUpdate">BulkUpdate</a>
		</c:if>
	</p>
	<br>
	<pre>
<b style="color:red">Warning</b>!  For Easy Uploads with no errors, Please remember 5 Easy points
1. The data should not contain a comma (,), Replace the comma with a semi-colon (;).
2. Date Formate - dd-mm-yyyy or dd/mm/yyyy (not d/m/yy)
3. Before upload check 50 column metadata(A to AX)
4. When the last column is empty, then replace the empty column with "NA".
5. Hindi Metadata should not contain English data.
				 			
<b style="color:red">चेतावनी:</b> बिना किसी त्रुटि के आसान अपलोड के लिए, कृपया 5 आसान बिंदु याद रखें: -
1. डेटा में कॉमा (,) नहीं होना चाहिए, कॉमा को सेमी-कोलन (;) से बदलें।
2. दिनांक प्रारूप - dd-mm-yyyy या dd/mm/yyyy (d/m/yyy नहीं)
3. अपलोड करने से पहले 50 कॉलम मेटाडेटा (A से AX) की जांच करें
4. जब अंतिम कॉलम खाली हो, तो खाली कॉलम को "NA" से बदल दें।
5. हिंदी मेटाडेटा में अंग्रेजी डेटा नहीं होना चाहिए।
	</pre>
	<center>
		<div id="loaderG" style="display: none">
			<img
				src="${pageContext.request.contextPath}/staticResources/images/ajax-loader (1).gif">
			<div>
				<h4 style="color: red">
					Files Uploaded
					<div id="filesCountId"></div>
				</h4>
			</div>
		</div>
		<br>
	</center>
	Select Folder:<br>
	<br> <input type="file" id="folder" name="folder" multiple
		required>
	<form action="${pageContext.request.contextPath}/uploadBulk"
		id="uploadForm" enctype="multipart/form-data" method="post">
		<table class="table">
			<tr>
				<td colspan="4"><a href="#" onclick="csvTemplate();"
					style="text-decoration: none;">Download Csv Template</a></td>
			</tr>
			<tr>

				<td><label for="Csv File"><b>Csv File:</b></label><br> <input
					style="width: 250px; height: 35px; margin-top: 7px;" type="file"
					id="file" name="csv" accept=".csv" required
					onchange="setCsvForStatus(this)"></td>
				<td><label for="districts"><b>District:</b></label> <select
					class="form-control" style="height: 36px;" id="district"
					name="district" onchange="selectSubDistrictDropdown();" required>
						<option class="form-control" value="Select">Select</option>
						<c:forEach items="${allDistricts}" var="district">
							<option class="form-control" value="${district}">${district}</option>
						</c:forEach>
				</select></td>
				<td><label for="subDistrict"><b>Sub-Registrar:</b></label> <select
					class="form-control" style="height: 36px;" id="subDistrict"
					name="subDistrict" required>
						<option class="form-control" value="Select">Select</option>

				</select></td>
			</tr>

			<tr>
				<td colspan="4" align="center"><input type="hidden"
					value="${user}" id="userId" name="userId"> <input
					type="button" id="buttonUpload" class="btn btn-primary"
					style="background-color: #387403; color: #ffffff;"
					onclick="upload();" value="Upload"></td>
			</tr>
		</table>
	</form>
	<div id="statusDiv" style="display: none;">
		<form action="${pageContext.request.contextPath}/downloadExcel"
			method="POST" enctype="multipart/form-data" id="statusForm">

			<input type="file" name="csvFile" id="statusCsv" hidden="true">


			<a class="h3"
				style="color: red; cursor: pointer; position: relative; left: 390px"
				onclick="document.getElementById('statusForm').submit();">download
				'upload status' file</a>
		</form>
	</div>
	<div id="errorLink" style="display: none">
		<div id="span" align="center">
			<p style="text-align: center; color: red;" class="h3">${msg}</p>
		</div>
		<div align="center" id="span">
			<a style="color: red;"
				href="${pageContext.request.contextPath}/errFile" class="h4">Click
				here to see Detail...</a>
		</div>
	</div>
</div>

<div class="form-style-8" style="display: none">
	<p class="h2"
		style="font-family: cambria; text-align: center; color: #387403;">Convert
		Meta-Data English to Hindi</p>
	<br>
	<br>
	<form action="${pageContext.request.contextPath}/convertBulk"
		id="convertForm" enctype="multipart/form-data" method="post"
		style="width: 50%; margin-left: 25%;">
		<table class="table">
			<tr>
				<td><label for="Csv File"><b>Csv File:</b></label><input
					style="height: 35px; margin-top: 7px;" type="file" id="file1"
					name="csv1" accept=".csv" required></td>
				<td><input type="button" class="btn btn-primary"
					style="background-color: #387403; color: #ffffff;" value="Convert"
					onclick="convert();"></td>
			</tr>
		</table>
	</form>
	<c:if test="${not empty err}">
		<div id="span" align="center">
			<p style="text-align: center; color: red;" class="h3">${msg}</p>
		</div>
		<div align="center" id="span">
			<a style="color: red;"
				href="${pageContext.request.contextPath}/errFile" class="h4">Click
				here to see Detail...</a>
		</div>
	</c:if>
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