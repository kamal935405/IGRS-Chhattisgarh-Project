<%-- 
    Document   : details of volume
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
					"iDisplayLength": 5,
					"ordering" :false
				});
			});
	

	
 $("div.holder").jPages({
	   containerID : "pagination"
	 });

	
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
						style="font-size: 12px; background-color: #2874A6;   overflow: scroll; display: inline-block; white-space: nowrap; width: 1250px;">
						<thead>
							<tr style="color: white">
						<th></th>
							<th>District</th>
						   <th>SubDistrict</th>
							<th>VolumeNo.</th>
							<th>Pdf Received</th>
							<th>Data Entry</th>
							<th>Pdf Scanned</th>
							<th>Quality Check</th>
							<th>Blind Data Entry</th>
							<th>Pdf Upload</th>
							<th>Verify By Vendors</th>
							<th>Verify By IGRS</th>
							<th>QC Percentage</th>
							
							
							
							
							
						</tr>
					</thead>
					<c:if test="${ not empty data}">
					<tbody id="tbody" style="background: #e6f2ff;">
					
						<c:forEach items="${data}" var="record">
							<tr>
							<td >${record.sNo}</td>
							<td>${record.district}</td>
							<td>${record.subDistrictName}</td>
								<td >${record.volumeNo} </td>
								
								<td>${record.pdfReceivedVolumewise}</td>
								<td>${record.dataEntry}</td>
								<td>${record.pdfScanVolumewise}</td>
								<td>${record.qcCheck}</td>
								<td>${record.bDataEntry}</td>
								<td>${record.pdfUploadVolumewise}</td>
								<td>${record.QcNeelVolumewise}</td>
								<td>${record.QcIgrsVolumewise}</td>
								<td>${record.percVolumewise}</td>
																
								
								
							</tr>
						</c:forEach>
					</tbody>
					</c:if>
				</table>
				
				<input type="hidden" name="reportStatus" value="volumeWise"/>
			 	
			 <div class="holder"></div>
				<nav aria-label="Page navigation example">
<ul   class="pagination" >


<c:if test="${currentPage != 1}">
<li class="page-item" ><a class="page-link"
href="volumeStatusInfo?subDistrict=${subDistrict}&PageNo=${currentPage-1}">Previous</a></li>
</c:if>
<c:forEach begin="1"  end="${totalPage}" var="i">

<c:if test="${currentPage==i }">
<li class="page-item" ><a class="btn btn-primary"
href="volumeStatusInfo?subDistrict=${subDistrict}&PageNo=${i}">${i }</a></li>
</c:if>
<c:if test="${currentPage!=i }">
<li class="page-item" ><a class="page-link" href="volumeStatusInfo?subDistrict=${subDistrict}&PageNo=${i}">${i }</a></li>
</c:if>
</c:forEach>


<c:if test="${currentPage != totalPage }">
<li class="page-item"  ><a class="page-link"
href="volumeStatusInfo?subDistrict=${subDistrict}&PageNo=${currentPage+1}">Next</a></li>
</c:if>
</ul>
</nav> 

			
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

.btn:hover{
color:green !important;
font-size:16px;
}
</style>




