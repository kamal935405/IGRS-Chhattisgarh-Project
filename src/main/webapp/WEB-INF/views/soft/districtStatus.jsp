<%-- 
    Document   : details of all district
--%>


<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>

<script type="text/javascript">
	var request, fileId;
	$(document).ready(function() 
			{
				$('#recordTable').DataTable({
					"pagingType":"full_numbers",
					"ordering" :false
				});
			});
	
function getsubDistrictInfo(district){
	
		window.location = 'subDistrictStatusInfo?District='+district;
		
	}
	
</script>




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
<div id="txt">
	<jsp:include page="../tiles/dashboardSubMenu.jsp" />
</div>




	

	
	
		<div class="row">
			<div class="col-sm-12">
				<form action="generateReportDistrictWise" id="reportForm" method="get"
					class="form-style-8">
					
					<table id="recordTable" class="table display"
						style="font-size: 13px; background-color: #2874A6;  overflow: scroll; display: inline-block; white-space: nowrap; width: 100%;">
						<thead>
							<tr style="color: white">
						<th></th>
							
							<th>District</th>
							<th>Pdf Received</th>
							<th>Data Entry</th>
							<th>Pdf Scanned</th>
							<th>Quality Check</th>
							<th>Blind Data Entry</th>
							<th>Pdf Upload</th>
							<th>Verify By Vendors</th>
							<th>Verify By IGRS</th>
							<th>QC Percentage</th>
							<th>IGRS Percentage</th>
							
							
							
							
							
						</tr>
					</thead>
					<c:if test="${ not empty data}">
					<tbody id="tbody" style="background: #e6f2ff; ">
					
						<c:forEach items="${data}" var="record">
							<tr>
							<td>${record.sNo}</td>
								<td> <a href="#" class="btn"  onclick="getsubDistrictInfo('${record.districtName}')" >${record.districtName}</a> </td>
								
								<td>${record.pdfReceivedDistrictwise}</td>
								<td>${record.dataEntry}</td>
								<td>${record.pdfScanDistrictwise}</td>
								<td>${record.qcCheck}</td>
								<td>${record.bDataEntry}</td>
								<td>${record.pdfUploadDistrictwise}</td>
								<td>${record.QcNeelDistrictwise}</td>
								<td>${record.QcIgrsDistrictwise}</td>
								<td>${record.percDistrictwise}</td>
								<td>${record.percDistrictwiseIGRS}</td>
								
								
								
							</tr>
						</c:forEach>
					</tbody>
					</c:if>
				</table>
				
				<input type="hidden" name="reportStatus" value="districtWise"/>
			
					<input class="btn btn-success"
						style="margin-left: 45%; margin-top: 5px; background-color: green; color: #ffffff;"
						type="submit" value="Generate Report">
					
					
				</form>

</div></div>
			
			
			
			<br>
			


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

/* .btn:hover{
color:red !important;
font-size:16px;
} */
</style>




