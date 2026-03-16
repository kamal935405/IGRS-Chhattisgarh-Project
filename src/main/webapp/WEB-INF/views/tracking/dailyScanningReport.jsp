<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page contentType="text/html; charset=UTF-8"%>

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/activitiesHistory.js'/>"></script>

<script type="text/javascript">
	$(document).ready(function() {
		$('#scanningTable').DataTable({
			"pagingType" : "full_numbers",
			'order' : []
		});
	});

	$(document).ready(function() {
		$('#monthlyScanningTable').DataTable({
			"pagingType" : "full_numbers",
			'order' : []
		});
	});

	$(document).ready(function() {
		$('#clientWiseTable').DataTable({
			"pagingType" : "full_numbers",
			'order' : []
		});
	});

	$(document).ready(function() {
		$('#clientWiseWorkReport').DataTable({
			"pagingType" : "full_numbers",
			'order' : []
		});
	});

	function Scrolldown() {
		window.scroll(0, 1500);
	}

	window.onload = Scrolldown;

	function submitForm() {
		var csvFile = document.getElementById('csvFile').value;

		if (csvFile === '') {
			setContent("Please Select CSV File");
			return false;
		}

		if (!csvFile.toLowerCase().endsWith('csv')) {
			setContent("Please Select Valid CSV File");
			return false;
		}
		return true;
	}
	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}
	
	
	
</script>

<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 150px; top: 15px;">
		<div class="modal-header"
			style="background-color: #387403; height: 88px; display: contents;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none';"
				style="color: #FFFFFF; cursor: pointer;">&times;</span>
			<p
				style="text-align: center; color: #ffffff; text-decoration: none !important;"
				class="h3" id="authContentPara"></p>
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
					style="margin-left: 45%; background-color: #009ee5; color: #ffffff;"
					onclick="document.getElementById('myModal').style.display='none'">
					<p class="h6" style="text-align: center;">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>

<div id="txt" class="desktopDisplay" style="display: none;">
	<jsp:include page="../tiles/dashboardSubMenu.jsp" />
</div>

<div class="container form-style-8">
	<div class="row">
		<div class="col-12 text-center">
			<p class="font-weight-bold h3">
				Monthly Progress 
			</p>
		</div>
	</div>

	<div class="row">
		<div class="col-12 text-center">
			<p class="font-weight-bold h3"></p>
			
				<a href="${pageContext.request.contextPath}/currentMonthStatus"><button
						class="btn btn-success"
						style="float: right; margin-right: 10px; cursor: pointer;">Check
						Current Month</button></a>
			 
		</div>
	</div>

	<div class="row">
		<div class="col-12 ">
			<p style="color: red; font-size: 13px;">
				<strong>*Note Point</strong><br>For More Information Click On
				Month Name
			</p>
		</div>
	</div>

	<%-- <c:if test="${uId eq 'root' }">
		<div class="row m-3">
			<div class="col-12">
				<a
					href="${pageContext.request.contextPath}/downloadScanningReportHeader"
					class="btn-sm btn-danger">Template</a>
			</div>
		</div>
		<form action="${pageContext.request.contextPath}/dailyScanningUpload"
			method="post" onsubmit="return submitForm();" class="form-group mt-3"
			enctype="multipart/form-data">
			<div class="row">
				<div class="col-lg-1 col-md-12"></div>


				<div class="col-lg-3 col-md-6 col-12">
					<label for="subDistrict"><b>Select CSV <span
							style="color: red">&#42;</span>:
					</b></label> <input type="file" class="form-control" id="csvFile"
						name="csvFile" accept=".csv" required="required">
				</div>

				<div class="col-lg-3 col-md-6 col-12 mt-4 text-center">
					<input type="submit" value="Upload">
				</div>
			</div>
		</form>
	</c:if> --%>
	<div class="row mt-2">
		<div class="col-12 ">
			<table class="table table-responsive" id="scanningTable">
				<thead class="bgTd text-white">
					<tr>
						<th>Month Name</th>
						<th>Total Uploaded Files</th>
						<th>Total Approved Files By IGRS</th>
						<!-- <th>Approved Percentage</th> -->
						<th>Total Rejected Files By IGRS</th>
						<!-- <th>Reject Percentage</th> -->

					</tr>
				</thead>
				<tbody>
					<c:forEach items="${monthlyData}" var="data" varStatus="loop">
						<tr>
							<%-- 							<td><c:out value="${loop.index+1}" /></td>
 --%>
							<td class="underline" style="font-weight: bold;"><a
								href="${pageContext.request.contextPath}/getDetailMonthWise?firstDate=${data.firstDate}&secondDate=${data.secondDate}&monthName=${data.monthName}"><c:out
										value="${data.monthName}" /></a></td>
							<td><c:out value="${data.totalUpload}" /></td>
							<td><c:out value="${data.totalApproveIGRS}" /></td>
							<%-- <td><c:out value="${data.totalApprovePercentage}" /></td> --%>
							<td><c:out value="${data.totalRejectIGRS}" /></td>
							<%-- <td><c:out value="${data.totalRejectPercentage}" /></td> --%>

						</tr>
					</c:forEach>

				</tbody>
			</table>
		</div>
	</div>
	<div class="row mt-3">
		<div class="col-12">
			<a
				href="${pageContext.request.contextPath}/downloadMonthlyProgressReport"
				class="btn btn-primary">Generate Report</a>
		</div>
	</div>
</div>
<c:if test="${ not empty monthlyWiseData}">
	<div class="container form-style-8">
		<div class="row">
			<div class="col-12 text-center">
				<p class="font-weight-bold h3">${monthName}-District Data</p>
			</div>
		</div>
		<div class="row">
			<div class="col-12 ">
				<p style="color: red; font-size: 13px;">
					<strong>*Note Point</strong><br>For More Information Click On
					Sub-District
				</p>
			</div>
		</div>
		<div class="row mt-2">
			<div class="col-12 ">
				<table class="table table-responsive" id="monthlyScanningTable">
					<thead class="bgTd text-white">
						<tr>
							<th>District</th>
							<th>Sub-District</th>
							<th>Total Uploaded Files In ${monthName}</th>
							<th>Total Approved Files By IGRS In ${monthName}</th>
							<!-- <th>Total Approve By IGRS Percentage</th> -->
							<th>Total Rejected Files By IGRS In ${monthName}</th>
							<!-- <th>Total Reject By IGRS Percentage</th> -->
						</tr>
					</thead>
					<tbody>

						<c:forEach items="${monthlyWiseData}" var="record">
							<tr>
								<td>${record.district}</td>
								<td class="underline" style="font-weight: bold;"><a
									href="${pageContext.request.contextPath}/getDetailSubDistrictWise?firstDate=${record.firstDate}&secondDate=${record.secondDate}&subDistrict=${record.subDistrict}&district=${record.district}&totalApproveIGRS=${record.totalApproveIGRS}">
										${record.subDistrict}</a></td>
								<td>${record.totalUpload}</td>
								<td>${record.totalApproveIGRS}</td>
								<%-- <td>${record.totalApprovePercentage}</td> --%>
								<td>${record.totalRejectIGRS}</td>
								<%-- <td>${record.totalRejectPercentage}</td> --%>
							</tr>
						</c:forEach>
					</tbody>
				</table>
			</div>

		</div>
		<div class="row mt-3">
			<div class="col-12">
				<a
					href="${pageContext.request.contextPath}/monthlyWiseAllDistrictReport"
					class="btn btn-primary">Generate Report</a>
			</div>
		</div>
	</div>

</c:if>

<c:if test="${ not empty clientWiseData}">
	<div class="container form-style-8">
		<div class="row">
			<div class="col-12 text-center">
				<p class="font-weight-bold h3">IGRS Data</p>
			</div>
		</div>
		
		<div class="row">
			<div class="col-12 ">
				<p style="color: red; font-size: 13px;">
					<strong>*Note Point</strong><br>For More Information Click On
					User-Id
				</p>
			</div>
		</div>
		<div class="row mt-2">
			<div class="col-12 ">
				<table class="table table-responsive" id="clientWiseTable">
					<thead class="bgTd text-white">
						<tr>
							<th>User Id</th>
							<th>Total Approved Files By IGRS</th>
							<th>Total Rejected Files By IGRS</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach items="${clientWiseData}" var="record">
							<tr>
							 <c:choose>
									<c:when
										test="${record.UserId == 'Manually Approve By Client'}">
										<td class="underline" style="font-weight: bold;">${record.UserId}</td>
										<td>${record.ApproveCount}</td>
										<td>${record.RejectCount}</td>
									</c:when>
									<c:otherwise>
										<td class="underline" style="font-weight: bold;"><a
											href="${pageContext.request.contextPath}/getDetailUserIdWise?firstDate=${record.firstDate}&secondDate=${record.secondDate}&subDistrict=${record.subDistrict}&district=${record.district}&userid=${record.UserId}">
												${record.UserId}</a></td>
										<td>${record.ApproveCount}</td>
										<td>${record.RejectCount}</td>
									</c:otherwise>
							</c:choose>
				
							</tr>
						</c:forEach>
					</tbody>
				</table>

			</div>
		</div>
		<div class="row mt-3">
			<div class="col-12">
				<a
					href="${pageContext.request.contextPath}/clientWiseTableDataReport"
					class="btn btn-primary">Generate Report</a>
			</div>
		</div>


	</div>
</c:if>

<c:if test="${ not empty useridWiseData}">
	<div class="container form-style-8">
		<div class="row">
			<div class="col-12 text-center">
				<p class="font-weight-bold h3">${clinetName}-Work Report</p>
			</div>
		</div>

		<div class="row mt-2">
			<div class="col-12 ">
				<table class="table table-responsive" id="clientWiseWorkReport">
					<thead class="bgTd text-white">
						<tr>
							<th>User Id</th>
							<th>Dates</th>
							<th>Total Approved Files By IGRS</th>
							<th>Total Rejected Files By IGRS</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach items="${useridWiseData}" var="record">
							<tr>
								<td>${record.userid}</td>
								<td>${record.date}</td>
								<td>${record.approveCount}</td>
								<td>${record.rejectCount}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>

			</div>
		</div>
		<div class="row mt-3">
			<div class="col-12">
				<a
					href="${pageContext.request.contextPath}/clientWiseTotalWorkReport"
					class="btn btn-primary">Generate Report</a>
			</div>
		</div>

	</div>
	<br>
</c:if>

<style>
.modal-content {
	width: 35%;
	height: 150px;
	top: -100px !important;
	margin: 10% 32%;
}

.modal-header {
	background-color: #387403;
	height: inherit;
}

.bgTd {
	background-color: #54a5eb;
}

.btn-success {
	background-color: #54a5eb !important;
}

.underline {
    color:black;
    text-decoration: underline;
   
}

a:hover {
    color: #212529;
    text-decoration: underline;
}


</style>
