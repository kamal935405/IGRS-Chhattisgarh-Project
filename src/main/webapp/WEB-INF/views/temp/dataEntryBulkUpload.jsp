<%-- 
    Document   : Data entry upload
--%>


<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/popper.js'/>"></script>

<script
	src="https://ajax.googleapis.com/ajax/libs/jquery/3.5.1/jquery.min.js"></script>
<script>
	$(document).ready(function() {
		$.noConflict();
		var table = $('#dataEntryTable').DataTable();
	});
</script>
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
	


	//for upload data
	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}
	function uploadData() {

	//	alert("inside upload Data");
		//var assignUser= document.getElementById('userName').value;
		
		var allPdf = document.getElementById('allPdf').files;
		
		/* if(assignUser=='select'|| assignUser=='')
			{
			   setContent("Please Select Assign User");
			} */
				
		var l = allPdf.length;
         if(l<2000){
			if (l > 0) {
				var district = document.getElementById('district').value;
				var subDistrict = document.getElementById('subDistrict').value;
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
		} else {
			setContent("Please select only 2000 pdf");
		}
	}

	function upload(index) {
		var allPdf = document.getElementById('allPdf').files;
		var currentPdf = allPdf[index];

		var district = document.getElementById('district').value;
		var subDistrict = document.getElementById('subDistrict').value;
		//var assignUser = document.getElementById('userName').value;

		//show request number
		document.getElementById('showNumber').innerHTML = currentPdf.name
				+ "  " + index + " / " + allPdf.length;
		
		//getting subDistrict special code form file id 
		var StartIndex = 0;
		var EndIndex = 0;
		var matchWOrd=null;
		
		var i = 0;
		var str = currentPdf.name;
		var file1=str.split(".")[0];
		var file=file1.split(" ")[0];
		let length = file.length;
		
		for (var j=0;j<length;j++) {
			
			let temp=file.charCodeAt(j)
			
			if ((temp <= 90 & temp >= 65))
				if (StartIndex == 0) {
					StartIndex = i;
				} else {
					EndIndex = i;
				}
			++i;
		}
		var subDis = document.getElementById('subDistrict').value.toUpperCase().split("(")[0];
		var dis = document.getElementById('district').value.toUpperCase();
		var code=file.substring(StartIndex, EndIndex + 1);
		if(code.length > 2)
		{
			code.split("(?<=\\G.{2})")[0];	
			matchWOrd=code;
		}
		else {
			 matchWOrd = code;
		}
		
        
        //special condition for Koriya(Bharatpur)
        if(dis=="KORIYA" && subDis=="BHARATPUR") {
            let result=matchWOrd.substring(0,3);
            if(matchWOrd.substring(0,3)=="BHT"){
                matchWOrd="BHT";
            }
        }
        
        if(dis=="SARGUJA" && subDis=="BALRAMPUR") {
            let result=matchWOrd.substring(0,3);
            if(matchWOrd.substring(0,3)=="BAL"){
                matchWOrd="BAL";
            }
        }
        
        
        
		var Districtcode=districtData.chhattisgarh['districtData'][dis][subDis];
			
		if(Districtcode.trim()==matchWOrd)
		{
		var data = new FormData();
		data.append('totalRequest', allPdf.length);
		data.append('currentRequest', index);
		data.append('fileName', currentPdf.name);
		data.append('currentPdf', currentPdf);
		data.append('district', district);
		data.append('subDistrict', subDistrict);
		/* For Upload Data Form Module - 22-11-2021 */
		//data.append('assignUser', assignUser);
		//alert('ok');
		$
				.ajax({
					type : "POST",
					enctype : 'multipart/form-data',
					url : "dataEntryCSV",
					data : data,
					processData : false,
					contentType : false,
					cache : false,
					success : function(data) {
						
						document.getElementById('uploadButton').disabled = false;
						document.getElementById('uploadButton').style.display = 'block';
						if (data == "success") {
							document.getElementById('loaderG').style.display = 'none';
							document.getElementById('statusLink').style.display = 'block';
							setContent("Done! Please download status files.");
						} else if (data == "limitExtend") {
							document.getElementById('loaderG').style.display = 'none';
							document.getElementById('statusLink').style.display = 'block';
							setContent("Your limit is '150'  complete");
						} else {
							upload(data);
						}

					},
					error : function(e) {
						console.log("Pdf not uploaded:" + currentPdf.name);
						upload((parseInt(index)) + 1);
					}
				});
		}
		else
		    {
			document.getElementById('loaderG').style.display = 'none';
			document.getElementById('uploadButton').style.display = 'block';
			document.getElementById('uploadButton').disabled = false;
			setContent("Incorrect Sub-District Code In File ID! "+ currentPdf.name);
			}
	}
</script>
<jsp:include page="../tiles/userUploadSubMenu.jsp" />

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
		style="font-family: cambria; text-align: center; color: #387403;">Upload PDF For Data Entry<a class="h3 text-danger"
			href="${pageContext.request.contextPath}/unAssignPdf"
			style="cursor: pointer;float:right"> Un-Assign PDF = ${unAssignDataForTable} Files</a>
							</p>
		
	<p class="text-danger h6 mt-4 mb-4">All uploaded record automatically delete or
		remove after 7 days for per assign user*<br><h5 class="text-danger h6 mt-4 mb-4"><b>Note:- Limit 2000 Files.</b></h5></p>
	<center>
		<div id="loaderG" style="display: none;">
			<img
				src="${pageContext.request.contextPath}/staticResources/images/ajax-loader (1).gif" />
			<p id="showNumber" class="h3"></p>
		</div>
	</center>
	<form enctype="multipart/form-data" method="POST">

		<label>Select Folder:<br></label> <input type="file"
			name="allPdf" id="allPdf" multiple required accept=".pdf" /> <label
			for="districts"><b>District:</b></label> <select
			style="height: 36px;" id="district" name="district"
			onchange="selectSubDistrictDropdown();" required>
			<option class="form-control" value="Select">Select</option>
			<c:forEach items="${allDistricts}" var="district">
				<option class="form-control" value="${district}">${district}</option>
			</c:forEach>
		</select> <label for="subDistrict"><b>Sub-Registrar:</b></label> <select
			style="height: 36px;" id="subDistrict" name="subDistrict"  required>
			<option class="form-control" value="Select">Select</option>

		</select>
		<!-- For Upload Data Form Module - 22-11-2021 -->
		<!--  <label
			for="assignUser"><b>Assign User:</b></label> <select
			style="height: 36px;" id="userName" name="assignUser"
			 required>
		
							<option class="form-control" value="Select">Select</option>
					</select> -->
			<br>
			<div>
		<button type="button" onclick="uploadData()" class="btn btn-success"
			id="uploadButton" style="margin-left: 20px; cursor: pointer;" >Upload</button>
			</div>
			
	</form>

	<div id="statusLink" class="text-center mt-3" style="display: none;">
		<a class="h3 text-danger"
			href="${pageContext.request.contextPath}/downloadDataEntryErrFile"
			style="cursor: pointer;"> Download Upload Status </a>
	</div>
		<div id="remainingLink" class="mt-3">
		
	</div>
</div>
<div>

</div>
<div class="form-style-8">
	<table id="dataEntryTable" class="display" style="width: 100%">
		<thead
			style="font-size: 15px; background-color: #2874A6; white-space: nowrap;">

			<tr style="color: white">
				<th>Districts</th>
				<th>Sub-District</th>
				<th>User Id</th>
				<th>AssignUser</th>
				<th>Pending</th>
				<th>Action</th>
			</tr>
		</thead>
		<tbody>

			<c:forEach items="${dataEntryDataForTable}" var="data">
				<tr>
					<td>${data.district }</td>
					<td>${data.subDistrict }</td>
					<td>${data.userId }</td>
					<td>${data.assignUser }</td>
					<td>${data.pending }</td>
					<td><a class="h6 text-success"
			href="${pageContext.request.contextPath}/dataEntryDataTrack?district=${data.district}&subDistrict=${data.subDistrict}&assignUser=${data.assignUser}"
			style="cursor: pointer;">Action</a></td>
				</tr>

			</c:forEach>
		</tbody>
	</table>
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
