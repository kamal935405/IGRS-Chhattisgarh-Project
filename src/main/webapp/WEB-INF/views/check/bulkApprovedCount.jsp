<%-- 
    Document   : Remaining files for approve/Daily Approved File BY Sr and Dr through logs
    Created on : 22 Sept, 2022, 10:50 AM
   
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
	$(document).ready(function() {
		$('#recordTable2').DataTable({
			"pagingType" : "full_numbers",
			 stateSave: true,
			 "bDestroy": true
		});

	});

	
	function report(sno, right, flage) {
		document.getElementById('searchReportForm').submit();
	}
	
	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}
	
	function GenerateClientWorkReport(){
		document.getElementById('reportForm1').submit();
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
		style="display: block; width: 35%; height: 200px; top: 15px; left: 29%;">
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
<a class="btn btn-warninng" href="${pageContext.request.contextPath}/bulkApprovedCount">Click Here</a>
<c:if test="${uId eq 'root'}">
	<a href="${pageContext.request.contextPath}/clientWorkReportByDate"><button
			class="btn btn-success"
			style="float: right; margin-right: 10px; cursor: pointer;">Client Work Report By Dates</button></a>
</c:if>
<div class="container form-style-8">
	<div class="row">
		<div class="col-lg-12 col-12 text-center">
			<p class="h1 text-center"
				style="font-family: cambria; color: #387403;">Files Status</p>

		</div>
	
	</div>

	<c:if test="${ not empty filesStatusDataReport}">
		<div class="row">
			<div class="col-sm-12">
				<form action="clientWorkReport" id="reportForm1" method="post"
					class="form-style-8">
					<table id="recordTable2" class="table display"
						style="font-size: 12px; background-color: #2874A6; overflow: scroll; white-space: nowrap; width: 1250px;">
						<thead>
							<tr style="color: white">
								<th>District</th>
								<th>Sub-District</th>
								<th>Today Remaining Files</th>
								<th>Yesterday Approved Files</th>
								<th>Yesterday Rejected Files</th>
							</tr>
						</thead>
						<tbody id="tbody" style="background: #e6f2ff;">

							<c:forEach items="${filesStatusDataReport}" var="record">
								<tr>
									<td style="background: cadetblue; color: white">${record.district}</td>
									<td style="background: cadetblue; color: white">${record.subDistrict}</td>
									<td style="background: cadetblue; color: white">${record.todayRemainingFiles}</td>
									<td style="background: cadetblue; color: white">${record.yesterdayApprovedFiles}</td>
									<td style="background: cadetblue; color: white">${record.yesterdayRejectedFiles}</td>
									
										</tr>
							</c:forEach>
						</tbody>
					</table>
					<input type="hidden" name="status" id="status" /> <input
						class="btn btn-primary" style="width: 15% !important;"
						type="button" onclick="GenerateClientWorkReport('${report}','1','volumeNo')"
						value="Generate Report">

				</form>
			</div>
			 

		</div>

	</c:if>



</div>
<style>
hr {
	margin-top: -10px;
	margin-bottom: 10px;
}

tr {
	border-spacing: 5px;
}
</style>
<script>
	function toggle1(source) {
		var checkboxes = document.querySelectorAll('input[type="checkbox"]');
		for (var i = 0; i < checkboxes.length; i++) {
			if (checkboxes[i] != source)
				checkboxes[i].checked = source.checked;
		}
	}
</script>