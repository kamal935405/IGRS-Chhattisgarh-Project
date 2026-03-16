<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page contentType="text/html; charset=UTF-8"%>

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/activitiesHistory.js'/>"></script>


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
			<h3 class="font-weight-bold">Track IGRS</h3>
		</div>
	</div>
	<div class="row">

		<c:if test="${uId eq 'root' }">
			<div class="col-12">
				<form class="m-3 "
					action="${pageContext.request.contextPath}/refreshPercentage">
					<input type="checkbox" value="YES" name="emptyTable"> <label
						class="h6">Delete All Data First Then Refresh</label> <br>
					<button class="btn btn-primary" type="submit">Refresh
						Percentaage</button>
				</form>
			</div>
		</c:if>
	</div>
	<!-- <pre class="text-danger h5">Note:- For deep information click on table row</pre> -->
	<div class="row">
		<div class="col-12">
			<table class="table table-responsive table-scroll table-striped"
				id="igrsTrackTable">
				<thead class="bgHeader text-white">
					<tr>
						<th>Registration District</th>
						<th>Revenue District</th>
						<th>Sub-District</th>
						<th>Total Volumes for Digitization</th>
						<th>Completed Volumes</th>
						<th>Total Documents for Digitization</th>
						<th>Scanned Documents</th>
						<th>DataEntry Completed Documents</th>
						<th>No. of Documents Uploaded</th>
						<th>Percentage of Uploaded Documents</th>
						<th>Verification (QC) Done by Department</th>
						<th>Verification (QC) Percentage</th>

						<c:if test="${uId eq 'root' }">
							<th>NEEL QC</th>
						</c:if>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${trackData}" var="districtData">

						<c:forEach items="${ districtData.subDistrictData}" var="data"
							varStatus="loop">
							<tr class="freeze"
								data-href="${pageContext.request.contextPath}/trackDistrict?district=${districtData.districtName}">


								<c:if test="${loop.index==0 }">
									<td rowspan="${ districtData.subDistrictData.size()}"
										class="text-center pt-5">${districtData.districtName}</td>
								</c:if>

								<td
									style="background-color: #00BFFF; left: 0; position: sticky;">${districtData.districtName}</td>
								<td
									style="background-color: #00BFFF; left: 140px; position: sticky;">${data.subDistrictName }</td>
								<td>${data.totalVolumes }</td>
								<td>${data.totalUploadedVolumes }</td>
								<td>${data.totalDocument}</td>
								<%-- <td>${data.totalScannedDocument }</td> --%>
								<td>-</td>
								<td>${data.totalDataEntry }</td>
								<td>${data.totalUploadedDocument }</td>
								<td>${data.percentageOfUploadedDocument }</td>
								<td>${data.qcIGRS }</td>
								<td>${ data.qcIGRSPercentage}</td>
								<c:if test="${uId eq 'root' }">
									<td>${data.qcNeelPercentage}</td>
								</c:if>
							</tr>

						</c:forEach>
						<tr class="table-dark font-weight-bold">
							<td colspan="3" style="left: 0; position: sticky;">Total</td>
							<td>${districtData.sumOfTotalVolume }</td>
							<td>${districtData.sumOfTotalUploadedVolumes }</td>
							<td>${districtData.sumOfTotalDocument }</td>
							<%-- <td>${districtData.sumOfTotalScannedDocument }</td> --%>
							<td>-</td>
							<td>${districtData.sumOfTotalDataEntry}</td>
							<td>${districtData.sumOfTotalUploadedDocument}</td>
							<td>${districtData.sumOfPercentageOfUploadedDocument}</td>
							<td>${districtData.sumOfTotalIGRSApprove}</td>
							<td>${districtData.sumOfQcIGRSPercentage}</td>

							<c:if test="${uId eq 'root' }">
								<td>${districtData.sumQcNeelPercentage}</td>
							</c:if>
						</tr>
					</c:forEach>
				</tbody>
			</table>
		</div>
	</div>
	<div class="row m-2">
		<div class="col-12">
			<a
				href="${pageContext.request.contextPath}/exportTrackIgrsReport?key=IGRS"
				class="btn btn-primary">Export into Excel</a>
		</div>
	</div>
</div>

<script type="text/javascript">
	$(".clickable-row").click(function() {
		//window.location = $(this).data("href");
	});
</script>

<style>
.clickable-row:hover {
	cursor: pointer;
}

#igrsTrackTable {
	overflow: scroll;
	display: inline-block;
	white-space: nowrap;
	width: 100%;
	max-height: 500px;
	border-collapse: collapse;
}

/* #igrsTrackTable tr>:first-child {
	text-decoration: underline;
} */
.bgHeader {
	background-color: #54a5eb;
}

/* #igrsTrackTable tbody tr >:nth-child(2) {
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
}
 */
#igrsTrackTable thead {
	position: sticky;
	top: 0;
	z-index: 1;
}
</style>
