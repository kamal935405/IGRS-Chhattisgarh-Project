<%-- 
    Document   : Validation Report
    Created on : 2 July, 2021, 5:00:32 PM
    Author     : Preeti Rani
     mobile view >> done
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
	var request, fileId;
	$(document).ready(function() {
		$('#recordTable').DataTable({
			"pagingType" : "full_numbers"
		});
	});
	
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
			}
		}
	 
	  function report(sno,right,flage)
		{
				document.getElementById('searchReportForm').submit();
		}
	//update by ankush
	 function validationReport(sno,right,flage){
		 var isChecked = $("input[type=checkbox]").is(":checked");
		var allCheckBox = document.getElementsByName('snos');
		var isCheckBoxChecked = false;
		for (var i = 0; i < allCheckBox.length; i++) {
			isCheckBoxChecked = allCheckBox[i].checked;
			if (isCheckBoxChecked)
				break;
		}

		if (isChecked == true && isCheckBoxChecked)
			document.getElementById('searchReportForm').submit();
		else
			setContent('Please select Volumn No. by check checkbox');
	}
	
	
	
	function checkDistrictSubDistrict()
	{
		//alert("Inside district validation");
		 /* var district = document.getElementById("district"); */
		   var district = document.getElementById("district").value;
           var subDistrict = document.getElementById("subDistrict").value;
         if(district=="Select" && subDistrict=="Select")
        	 {
        	  setContent("District cannot be null");
        	 }
         else
        	 {
        	 document.getElementById('searchReportForm').submit();
        	 }
	}
	
	

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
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
	<div id="modal" class="modal" style="display: block;">
		<div class="modal-content w-50 bg-success"
			style="margin-left: 27%">
			<div class="modal-header">
				<span class="close text-white"
					onclick="document.getElementById('modal').style.display='none'">&times;</span>

			</div>
			<div class="modal-body">
				<p class="h3 text-center text-white" id="contentPara">${msg}</p>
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
			<p class="h1 text-center text-success">Validation Report</p>
		</div>
	</div>

	<RegisterForm:form action="retrieveFile" id="RegisterForm"
		method="POST" modelAttribute="RegisterForm" class="form-group">



		<div class="row">
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="districts" class="font-weight-bold">District<span
					style="color: red">&#42;</span>:
				</label> <select class="form-control" id="district" name="district"
					onchange="selectSubDistrictDropdown();" required>
					<option class="form-control" value="Select">Select</option>
					<c:forEach items="${allDistricts}" var="district">
						<option class="form-control" value="${district}">${district}</option>
					</c:forEach>
				</select>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label for="subDistrict" class="font-weight-bold">Sub-Registrar<span
					style="color: red">&#42;</span>:
				</label> <select class="form-control" id="subDistrict" name="subDistrict"
					 required>
					<option class="form-control" value="Select">Select</option>

				</select>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label style="font-family: cambria;" for="Court Name">
					Volume Number: </label>
				<RegisterForm:input path="volumeNumber" id="volumeNumber"
					list="volumeNumber" onkeyup="getHelp('volumeNumber');"
					class="form-control" />
				<datalist id="volumeNumber"></datalist>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label style="font-family: cambria;" for="collectionDate">
					Collection Date: </label>
				<RegisterForm:input type="date" path="collectionDate"
					id="collectionDate" list="collectionDate"
					onkeyup="getHelp('collectionDate');" class="form-control" />
				<datalist id="collectionDate"></datalist>

			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<label style="font-family: cambria;" for="returnDate">
					Return Date: </label>
				<RegisterForm:input type="date" id="returnDate" path="returnDate"
					list="returnDate" onkeyup="getHelp('returnDate');"
					class="form-control" />
				<datalist id="returnDate"></datalist>

			</div>
		</div>
		<div class="row">
			<div class="col-12 text-center">
				<input class="btn btn-primary" type="submit"
					value="Search Information">
			</div>
		</div>
	</RegisterForm:form>
</div>


<!--  
   edit by:-kamal
   date:-22-11-2021
   Api note:-putting another button to generate all reports
   change in line:- 324 to 331 -->


<div class="container form-style-8">

	<form action="validationReport" id="searchReportForm" method="post">
		<input type="hidden" name="validation" value="validation"> <input
			type="hidden" name="subDistrict" value="${subDistrict}"> <input
			type="hidden" name="district" value="${district}">
		<div class="row">
			<div class="col-12">
				<table id="recordTable" class="table table-responsive"
					style="background-color: #2874A6; overflow: scroll;">
					<thead>
						<tr style="color: white">
							<th><input type="checkbox" onclick="toggle1(this);"
								name="checkboxSelected"></th>
							<th>Date Of scan work complication</th>
							<th>District</th>
							<th>Registrar office</th>
							<th>Sub-Registrar office</th>
							<th>Volume no.</th>
							<th>No of document in volume</th>
							<th>Total no of pages scanned successfully</th>
						</tr>
					</thead>
					<tbody id="tbody" style="background: #e6f2ff;">
						<c:forEach var="records" items="${records}">
							<tr>
								<td><input type="checkbox" id="snos" name="snos"
									value="${records.sno}"></td>
								<td><%=(new java.util.Date()).toLocaleString()%></td>
								<td>${records.district}</td>
								<td>${records.subDistrict}</td>
								<td>${records.subDistrict}</td>
								<td>${records.volumeNumber}</td>
								<td>${records.noOfDocuments}</td>
								<td>${records.totalPages}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
			</div>
		</div>
		<div class="row">
			<div class="col-12">
				<input class="btn btn-success" type="button"
					onclick="validationReport('','${report}','1','')"
					value="Validation Report"> <input class="btn btn-success"
					type="button" onclick="checkDistrictSubDistrict()"
					value="All Validation Report">
			</div>
		</div>
	</form>
</div>


<style>
tr {
	border-spacing: 5px;
}
</style>
<script>
function toggle1(source){
var checkboxes = document.querySelectorAll('input[type="checkbox"]');
for (var i = 0; i < checkboxes.length; i++) {
    if (checkboxes[i] != source)
        checkboxes[i].checked = source.checked;
}
}
</script>