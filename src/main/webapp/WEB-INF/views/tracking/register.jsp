<%-- 
    Document   : Register Files
    Created on : 22 June, 2021, 01:00:32 PM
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
function selectSubDistrictDropdown(){
	  var district=document.getElementById('district');
		
		var url="getHelp?help=getSubDistrict&key=subDistrict&value=";
		for(var i=0;i<district.length;i++)
		{
			if(district.options[i].selected){
				url=url+district.options[i].value+",";
			}
		}
		if(window.XMLHttpRequest)  
			request=new XMLHttpRequest();  
		else if(window.ActiveXObject)  
			request=new ActiveXObject("Microsoft.XMLHTTP");
		try
		{
			request.onreadystatechange=setSubDistrict;
			request.open("GET",url,true);  
			request.send();
		}
		catch(e)
		{
			alert(e);
		}
}
function setSubDistrict()
	{
		var subDistrictMenu=document.getElementById("subDistrict");
		var options;
		if(request.readyState==4)
		{
			var val=request.responseText.split('<@>');
			for(var i=0;i<val.length;i++)
				options=options+'<option value="'+val[i]+'">'+val[i]+"</option>";
				subDistrictMenu.innerHTML=options;
			if(document.getElementById("officeLevel").value=='Headquarters / Head Office' && document.getElementById('userType').value!='Select')
			{
				for(var i=0;i<subDistrictMenu.options.length;i++)
					subDistrictMenu.options[i].selected=true;
			}
			if(document.getElementById("officeLevel").value=='District Registrar Office' && document.getElementById('userType').value!='Select')
			{
				for(var i=0;i<subDistrictMenu.options.length;i++)
					subDistrictMenu.options[i].selected=true;
			}
			if(document.getElementById("officeLevel").value=='Deputy Registrar Office' && document.getElementById('userType').value!='Select')
			{
				for(var i=0;i<subDistrictMenu.options.length;i++)
					subDistrictMenu.options[i];
			}
			
		}
	}
	
function uploadFileRegistration()
{
	var file = document.getElementById('file').value;
	if (file == '')
		setContent('All fields are mandatory!');
	else {
		
	document.getElementById('fileRegisterForm').submit();
				
	}
}

function csvTemplate()
{
		window.location="csvTemplate?subDistrict=RegisterFile&district=RegisterFile";
		
}

/* author kamal */
/* api note:- code Address method set max date in data picker so that it can't pick future date */
window.onload = codeAddress;
function codeAddress() {
	var today = new Date();
	var dd = today.getDate();
	var mm = today.getMonth() + 1; //January is 0!
	var yyyy = today.getFullYear();
	
	if (dd < 10) {                 //number less then 10 is 1,2,3
		dd = '0' + dd;             // so to convert 01,02,03(dd-format)
	}

	if (mm < 10) {                 
		mm = '0' + mm;
	}
	today = yyyy + '-' + mm + '-' + dd;
	document.getElementById("collectionDate").setAttribute("max", today);
}

/* author:-kamal */
/* api note:- formSubmit function validate Register form */
function formSubmit()
{
	var subDistrict=document.getElementById("subDistrict").value;
	var volumeNumber=document.getElementById("volumeNumber").value;
	var noOfDocuments=document.getElementById("noOfDocuments").value;
	var documentNumber=document.getElementById("documentNumber").value;
	var totalPages=document.getElementById("totalPages").value;

	if(subDistrict=="")
		{
		  setContent("Please Select District")
		  return false
		}
	else if(volumeNumber =='' || volumeNumber=="-")
		{ 
		  setContent("Please Enter  Volume Number ");
		  return false
		}
	else if(isNaN(noOfDocuments))
		{
		setContent("Please Enter Numbers Only In Number Of Document  ");
		  return false
		}
	else if(isNaN(totalPages))
		{
		setContent("Please Enter Numbers Only In Total Pages ");
		document.getElementById('totalPages').focus();
	    return false
		}
	else{
		 return true;
	    }
}


/*author:-kamal
api note:- setContent method used for setting content on pop-up */
function setContent(content) {
	document.getElementById('jsMsg').innerHTML = content;
	document.getElementById('jsModal').style.display = 'block';
}




</script>




 


<div id="jsModal" class="base-modal" style="display: none;">
	<div class="base-modal-content" style="width: 40%;">
		<div class="base-container">
			<br>
			<p class="h4" style="text-align: center; font-family: cambria math;"
				id="jsMsg"></p>
			<button class="confBtn"
				style="margin-left: 45%; background-color: green; color: white;"
				onclick="document.getElementById('jsModal').style.display='none'">
				<p class="h6" style="text-align: center;">OK</p>
			</button>
		</div>
	</div>
</div>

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
	<div id="modal" class="modal w-50"
		style="display: block; margin-left: 27%">
		<div class="modal-content">
			<div class="modal-header bg-success">
				<span class="close text-white"
					onclick="document.getElementById('modal').style.display='none'">&times;</span>

			</div>
			<div class="modal-body bg-success pt-2">
				<p class="h3 text-white text-center" id="contentPara">${msg}</p>
			</div>
		</div>
	</div>
</c:if>

<div id="txt" class="desktopDisplay" style="display: none;">
	<jsp:include page="../tiles/dashboardSubMenu.jsp" />
</div>



<div class="container form-style-8">
	<div class="row">
		<div class="col-sm-12">
			<h3 class="text-center h3 text-success">Register Files By Form</h3>
		</div>
	</div>
	<div class="row">
		<div class="col-sm-12">
			<h5>File Information:</h5>
		</div>
	</div>

	<RegisterForm:form action="registerFiles" id="RegisterForm"
		method="POST" modelAttribute="RegisterForm"
		onsubmit="return formSubmit()" class="form-group">

		<div class="row">
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="Court Name">Volume Number<span
					style="color: red">&#42;</span>:
				</label>
				<RegisterForm:input path="volumeNumber" id="volumeNumber"
					list="volumeNumber"
					class="form-control" />
				<datalist id="volumeNumber"></datalist>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="PetitionNo"> No Of Documents<span
					style="color: red">&#42;</span>:
				</label>
				<RegisterForm:input id="noOfDocuments" path="noOfDocuments"
					list="noOfDocuments"
					class="form-control" />
				<datalist id="noOfDocuments"></datalist>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="documentNumber"> Document Number: </label>
				<RegisterForm:input id="documentNumber" path="documentNumber"
					list="documentNumber"
					class="form-control" />
				<datalist id="documentNumber"></datalist>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="totalPages"> Total Pages<span style="color: red">&#42;</span>:
				</label>
				<RegisterForm:input path="totalPages" id="totalPages"
					list="totalPages" 
					class="form-control" />
				<datalist id="totalPages"></datalist>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="pageSize"> Page Size: </label>
				<RegisterForm:input path="pageSize" id="pageSize" list="pageSize"
					 class="form-control" />
				<datalist id="pageSize"></datalist>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="district"> District<span style="color: red">&#42;</span>:
				</label>
				<RegisterForm:select class="form-control" path="district"
					onchange="selectSubDistrictDropdown();"
					onmousedown="selectSubDistrictDropdown();" id="district">
					<RegisterForm:options items="${allDistricts}" />
				</RegisterForm:select>
				<datalist id="district"></datalist>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="subDistrict"> SubDistrict<span
					style="color: red">&#42;</span>:
				</label>
				<RegisterForm:select class="form-control" path="subDistrict"
					id="subDistrict">
				</RegisterForm:select>
				<datalist id="subDistrict"></datalist>
			</div>
		</div>
		<div class="row mt-5">

			<div class="col-12">
				<h5>File Collection Information:</h5>
			</div>
		</div>
		<div class="row">
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="collectedFrom"> Collected From<span
					style="color: red">&#42;</span>:
				</label>
				<RegisterForm:input id="collectedFrom" path="collectedFrom"
					list="collectedFrom" 
					class="form-control" />
				<datalist id="collectedFrom"></datalist>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="officialsNameCollector"> Officials Name of
					Collector<span style="color: red">&#42;</span>:
				</label>
				<RegisterForm:input id="officialsNameCollector"
					path="officialsNameCollector" list="officialsNameCollector"
					 class="form-control" />
				<datalist id="officialsNameCollector"></datalist>

			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="designationCollector"> Designation of Collector:
				</label>
				<RegisterForm:input id="designationCollector"
					path="designationCollector" list="designationCollector"
					 class="form-control" />
				<datalist id="designationCollector"></datalist>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="collectionDate"> Collection Date: </label>
				<RegisterForm:input type="date" path="collectionDate"
					id="collectionDate" list="collectionDate"
					 class="form-control" />
				<datalist id="collectionDate"></datalist>
			</div>
		</div>
		<div class="row mt-4">

			<div class="col-12">
				<h5>Vendor Information:</h5>
			</div>
		</div>

		<div class="row">
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="vendorName"> Vendor Name<span style="color: red">&#42;</span>:
				</label>
				<RegisterForm:input path="vendorName" id="vendorName"
					list="vendorName" 
					class="form-control" />
				<datalist id="vendorName"></datalist>
			</div>

			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="vendorDesignation"> Designation of Vendor: </label>
				<RegisterForm:input id="vendorDesignation" path="vendorDesignation"
					class="form-control" />
			</div>

			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="comments"> Comments: </label>
				<RegisterForm:input path="comments" id="comments" list="comments"
					 class="form-control" />
				<datalist id="comments"></datalist>
			</div>
		</div>

		<div class="row mt-4">

			<div class="col-12">
				<h5>Return Information:</h5>
			</div>
		</div>

		<div class="row">
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="returnedTo"> Returned To<span style="color: red">&#42;</span>:
				</label>
				<RegisterForm:input path="returnedTo" id="returnedTo"
					list="returnedTo"
					class="form-control" />
				<datalist id="returnedTo"></datalist>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="officialsNameReturner"> Officials Name Returner<span
					style="color: red">&#42;</span>:
				</label>
				<RegisterForm:input id="officialsNameReturner"
					path="officialsNameReturner" class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="designationReturner"> Designation Returner </label>
				<RegisterForm:input id="designationReturner"
					path="designationReturner" list="designationReturner"
					 class="form-control" />
				<datalist id="designationReturner"></datalist>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="returnDate"> Return Date<span style="color: red">&#42;</span>:
				</label>
				<RegisterForm:input type="date" path="returnDate" id="returnDate"
					list="returnDate" 
					class="form-control" />
				<datalist id="returnDate"></datalist>
				<RegisterForm:input type="hidden" path="sno" id="sno" list="sno"
					/>
			</div>
		</div>
		<div class="row">
			<div class="col-12 text-center mt-3">
				<input class="btn btn-primary" type="submit" value="Add Information">
			</div>
		</div>
	</RegisterForm:form>
</div>
<!-- container end -->
<div class="container form-style-8">
	<div class="row">
		<div class="col-12 text-center text-success">
			<h2 class="h2">Register Files By Excel</h2>
		</div>
	</div>

	<form action="${pageContext.request.contextPath}/registerFilesByFile"
		id="fileRegisterForm" enctype="multipart/form-data" method="post">
		<div class="row">
			<div class="col-lg-4 col-md-12 float-left">
				<a class="btn-sm btn-danger" href="#" onclick="csvTemplate();">Download
					Csv Template</a>
			</div>
			<div class="col-lg-8 col-md-12 mt-1">
				<p class="font-weight-bold">
					Csv File:<input class="form-control w-50" type="file" id="file"
						name="csv" accept=".csv" required>
				</p>
			</div>
		</div>
		<div class="row">
			<div class="col-12 text-center mt-4">
				<input type="hidden" value="${uId}" id="userId" name="userId">
				<input type="button" class="btn btn-info" value="UPLOAD INFORMATION"
					onclick="uploadFileRegistration();">

			</div>
		</div>
	</form>
	<c:if test="${not empty err}">
		<div id="span" align="center">
			<p class="text-center text-danger h3">${msg}</p>
		</div>
		<div align="center" id="span">
			<a href="${pageContext.request.contextPath}/errFile"
				class="h4 text-danger">Click here to see Detail...</a>
		</div>
	</c:if>
	<div class="row">
		<div class="col-12 ">
			<p style='color:red'>Note:- For book No 3 and 4, You have to add '-B3' and '-B4' with Volume No. 
			<br>For Example - Volume No 1369 => 1369-B3 (only in register)</p>
		</div>
	</div>
</div>
<!-- container end -->

<style>
hr{
margin-top: -10px;
    margin-bottom: 10px;
}
tr{
border-spacing:5px;
}
</style>