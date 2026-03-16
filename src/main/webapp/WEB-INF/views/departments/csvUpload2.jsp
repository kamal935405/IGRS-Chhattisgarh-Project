<%-- 
    Document       : CSV Upload
    Author         : Preeti Rani 
    
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<script type="text/javascript"
src="<c:url value='staticResources/scripts/popper.js'/>"></script>

<script type="text/javascript">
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
			alert('Select valid district or subDistrict!');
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

	/* author:kamal
	Api note: this mathod used for showing loader while data of csv is uploading*/

	function csvUpload() {
		document.getElementById('buttonUpload').disabled = true;
		var district = document.getElementById('district').value;
		var subDistrict = document.getElementById('subDistrict').value;
		if (district == "Select" && subDistrict == "Select") {
			document.getElementById('buttonUpload').disabled = false;
			setContent('Please select district & subDistrict');
			return;
		}

		document.getElementById("myModal1").style.display = 'block';
		document.getElementById("loaderCsv").style.display = 'block';
		document.getElementById("uploadForm").submit();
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

<div id="myModal1" class="base-modal" style="display: none;">
	<div class="base-modal-content" style="width: 40%;">
		<div class="base-container">
			<br>
			<p class="h4" style="text-align: center; font-family: cambria math;">
				Warning! For Easy Uploads with no errors, Please remember 5 Easy
				points 1. The data should not contain a comma (,), Replace the comma
				with a semi-colon (;). 2. Date Formate - dd-mm-yyyy or dd/mm/yyyy
				(not d/m/yy) 3. Before upload check 50 column metadata(A to AX) 4.
				When the last column is empty, then replace the empty column with
				"NA". 5. Hindi Metadata should not contain English data. चेतावनी:
				बिना किसी त्रुटि के आसान अपलोड के लिए, कृपया 5 आसान बिंदु याद रखें:
				- 1. डेटा में कॉमा (,) नहीं होना चाहिए, कॉमा को सेमी-कोलन (;) से
				बदलें। 2. दिनांक प्रारूप - dd-mm-yyyy या dd/mm/yyyy (d/m/yyy नहीं)
				3. अपलोड करने से पहले 50 कॉलम मेटाडेटा (A से AX) की जांच करें 4. जब
				अंतिम कॉलम खाली हो, तो खाली कॉलम को "NA" से बदल दें। 5. हिंदी
				मेटाडेटा में अंग्रेजी डेटा नहीं होना चाहिए।</p>
			<button class="confBtn"
				style="margin-left: 45%; background-color: green; color: #ffffff;">
				<p class="h6" style="text-align: center;"
					onclick="document.getElementById('myModal1').style.display='none'">OK</p>
			</button>
		</div>
	</div>
</div>

<div class="form-style-8" id="formDisable">
	<p class="h2"
		style="font-family: cambria; text-align: center; color: #387403;">CSV
		Upload</p>
	<p class="h3"
		style="font-family: cambria; text-align: right; color: #red;">
		<a href="${pageContext.request.contextPath}/uploadBulk">Bulk
			Upload</a> <a href="${pageContext.request.contextPath}/pdfUpload">PDF
			Upload</a>
	</p>
	<c:if test="${uId eq 'root'}">
	<p class="h3"
		style="font-family: cambria; text-align: right; color: #red;">
		<a href="${pageContext.request.contextPath}/volumeCSVUpload">Volume CSV
			Upload</a> 
	</p>
	</c:if>
	
	<br>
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

	<pre>
<b style="color: red">Warning</b>!  For Easy Uploads with no errors, Please remember 5 Easy points
1. The data should not contain a comma (,), Replace the comma with a semi-colon (;).
2. Date Formate - dd-mm-yyyy or dd/mm/yyyy (not d/m/yy)
3. Before upload check 50 column metadata(A to AX)
4. When the last column is empty, then replace the empty column with "NA".
5. Hindi Metadata should not contain English data.
				 			
<b style="color: red">चेतावनी:</b> बिना किसी त्रुटि के आसान अपलोड के लिए, कृपया 5 आसान बिंदु याद रखें: -
1. डेटा में कॉमा (,) नहीं होना चाहिए, कॉमा को सेमी-कोलन (;) से बदलें।
2. दिनांक प्रारूप - dd-mm-yyyy या dd/mm/yyyy (d/m/yyy नहीं)
3. अपलोड करने से पहले 50 कॉलम मेटाडेटा (A से AX) की जांच करें
4. जब अंतिम कॉलम खाली हो, तो खाली कॉलम को "ना" से बदल दें।
5. हिंदी मेटाडेटा में अंग्रेजी डेटा नहीं होना चाहिए।
	</pre>
	<!-- 	edit by:-kamal
	Api Note:- show loader while Uploading csv [change in line no:174 to 180] -->
	<form action="${pageContext.request.contextPath}/csvUpload2"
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
					style="background-color: #387403; color: #ffffff;" value="Upload"
					onclick="csvUpload()"></td>
			</tr>
		</table>
		<div id="loaderCsv" style="display: none; text-align: center;">
				<img width="100" height="100"
					src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
			</div>
			<br>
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
	<c:if test="${not empty err}">
		<div id="span" align="center">
			<p style="text-align: center; color: red;" class="h3">${msg}</p>
		</div>
		<div align="center" id="span">
			<a style="color: red;"
				href="${pageContext.request.contextPath}/csvErrFile" class="h4">Click
				here to see Detail...</a>
		</div>
	</c:if>
</div>

<style>
.modal-content {
	width: 35%;
	height: 150px;
	top: 45px;
	margin: 10% 32%;
}

.modal-header {
	background-color: #387403;
	height: inherit;
}
</style>