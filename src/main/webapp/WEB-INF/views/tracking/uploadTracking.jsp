<%-- 
    Document   : Upload Track
    Created on : 10 09, 2021, 01:00:32 PM
    Author     : Preeti Rani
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

function uploadedReport(sno,right,flage)
{
		document.getElementById('reportForm').submit();
}
function submit(sno,right,flage)
{
		document.getElementById('uploadTrackingForm').submit();
}
	function selectSubDistrictDropdown(){ 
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
		style="width: 35%; background-color: #387403; height: 150px; top: 15px; left: 30%;">
		<div class="modal-header" style="background-color: #387403;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none'"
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
				<br><p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="confBtn" style="margin-left: 45%; background-color: green; color: #ffffff;"><p class="h6" style="text-align: center;" onclick="document.getElementById('myModal').style.display='none'">OK</p></button>
      		</div>
		</div>
	</div>
</c:if>
<div id="txt">
	<jsp:include page="../tiles/dashboardSubMenu.jsp" />
</div>
<div class="container" style="width: 100%">
	<div class="row">
		<div class="col-sm-12">
			<form action="uploadTracking" id="uploadTrackingForm" method="POST"
				class="form-style-8">
				<p class="h2" style="font-family: cambria; text-align: center; color: #387403;">Upload Track</p>
				<table id="" class="table display"
					style="font-size: 12px; display: inline-block; white-space: nowrap;">
						<tr>
						   <td style="width: 25%;">
						      <label for="districts"><b>District:</b></label> 
							      <select class="form-control" style="height: 36px;" id="district" name="district" onchange="selectSubDistrictDropdown();" onmousedown="selectSubDistrictDropdown();" required>
							           <option class="form-control" value="Select">Select</option>
								         <c:forEach items="${allDistricts}" var="district">
								            <option class="form-control" value="${district}">${district}</option>
								         </c:forEach>
							      </select>
						      </td>
							   <td style="width: 25%;">
							      <label for="subDistrict"><b>Sub-Registrar:</b></label> 
								      <select class="form-control" style="height: 36px;" id="subDistrict" name="subDistrict" onmousedown="selectUserDropdown();" onchange="selectUserDropdown(0);" required>
								         <option class="form-control" value="Select">Select</option>
								      </select>
							   </td>
							   <td style="width: 25%;">
							      <label for="fileNo"><b>Select From Date:</b></label> <br>
								      <input type="date" name="fromDate" id="fromDate" style="height: 36px;width: 100%;">
							   </td>
							    <td style="width: 25%;">
							      <label for="fileNo"><b>Select To Date:</b></label> <br>
								     <input type="date" name="toDate" id="toDate" style="height: 36px;width: 100%;">
							   </td>
							   <td align="center">
							  		 <input class="btn btn-primary" type="button"  style="margin-top:25px;width:100px" onclick="submit()"  value="Search">
							    </td>
						</tr>
				</table>
			</form>
		</div>
		<br>
	
	</div>
</div>


<c:if test="${not empty uploadedData}">
			<div class="col-sm-12">
				<!-- 	====================== Start Table =============================== -->
							<div class="container" style="width: 100%">
			<div class="row">
				<div class="col-sm-12">
					<form action="uploadedReport" id="reportForm" method="get"
						class="form-style-8">
						<div>
						<center>
										<h4>
											<b>Uploaded Data</b>
										</h4>
										</center>
								</div>
						<table id="recordTable" class="table display"
					style="font-size: 12px; background-color: #2874A6;  white-space: nowrap; width: 100%;">
				
							<thead>
								<tr style="color: white">
								    <th>S.No.</th>
									<th>District</th>
									<th>Sub-District</th>
									<th>User-Id</th>
									<th>No. Of Files</th>
									<th>Uploaded Date</th>
									<th>Uploaded Time</th>
									<!-- <th>Details</th> -->
								</tr>
							</thead>
							<tbody id="tbody" style="background: #e6f2ff;">
								<c:forEach items="${uploadedData}" var="uploadedData">
										<tr>
										 <td style="background: #ffb3b3; color: darkred;"><input type="checkbox" id="snos" name="snos" value="${uploadedData.sno}"></td>
											 <td>${uploadedData.district}</td>
											 <td>${uploadedData.subDistrict}</td>
											<td>${uploadedData.userId}</td>
											<td>${uploadedData.noOfFiles}</td> 
											<td>${uploadedData.uploadedDate}</td> 
											<td>${uploadedData.uploadedTime}</td> 
											<!-- <td><button class="btn btn-default">Check...</button></td>  -->
										</tr>
								</c:forEach>
							</tbody>
						</table>
						<center><input class="btn btn-success" type="button" 
							onclick="uploadedReport('${report}','1','')"
							value="Uploaded Report"></center>

					</form>
				</div>
				</div>
				</div>
		<br>
		
			<!-- 	====================== End Table =============================== -->		
					
					
				
			</div>
		</c:if>
		
<style>
hr {
	margin-top: -10px;
	margin-bottom: 10px;
}

tr {
	border-spacing: 5px;
}

#tbody i {
	color: seagreen;
}
</style>