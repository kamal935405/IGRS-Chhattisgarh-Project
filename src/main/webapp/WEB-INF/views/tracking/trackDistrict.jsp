<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page contentType="text/html; charset=UTF-8"%>

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/activitiesHistory.js'/>"></script>


<script type="text/javascript">
	$(document).ready(function() {
		$('#igrsTrackTable').DataTable({
			"pagingType" : "full_numbers"
		});
	});
</script>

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
			<h3 class="font-weight-bold">Track District ${ district }</h3>
		</div>
	</div>

	<pre class="text-danger h5">Note:- For deep information click on table row</pre>
	<div class="row">
		<div class="col-12">
			<table class="table table-responsive table-hover" id="igrsTrackTable">
				<thead>
					<tr>
						<!-- 						<th>District</th>
 -->
						<th>Sub-District</th>
						<c:if test="${uId eq 'root' }">
							<th>NEEL QC</th>
						</c:if>
						<th>IGRS QC</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${trackDistrictData}" var="data">
						<tr
							class="${ data.isLotsExtis==false?'default-clickable-row':'clickable-row' }"
							data-href="${pageContext.request.contextPath}/trackSubDistrict?district=${data.districtName}&subDistrict=${data.subDistrictName}">
							<%-- 							<td>${data.districtName}</td>
 --%>
							<td>${data.subDistrictName}<c:if
									test="${data.isLotsExtis eq 'false' }">
									<b class="text-danger">*</b>
								</c:if>
							</td>
							<c:if test="${uId eq 'root' }">
								<td>${data.qcNeel}%</td>
							</c:if>
							<td>${data.qcIGRS}%</td>
						</tr>
					</c:forEach>
				</tbody>
			</table>
		</div>
	</div>
	<div class="row m-2">
		<div class="col-12">
			<a
				href="${pageContext.request.contextPath}/exportTrackIgrsReport?key=District"
				class="btn btn-primary">Export into Excel</a>
		</div>
	</div>
</div>

<script>
	$(".clickable-row").click(function() {
		window.location = $(this).data("href");
	});

	$(".default-clickable-row").click(function() {
		setContent('Lots data Not found');
	});
	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}
</script>
<style>
.clickable-row:hover {
	cursor: pointer;
}

#igrsTrackTable tr>:first-child {
	text-decoration: underline;
}
</style>