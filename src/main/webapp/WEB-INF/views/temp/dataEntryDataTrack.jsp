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


function toggle1(source) {
	var checkboxes = document.querySelectorAll('input[type="checkbox"]');
	for (var i = 0; i < checkboxes.length; i++) {
		if (checkboxes[i] != source)
			checkboxes[i].checked = source.checked;
	}
}

function dataEntryDataAssignUserReport(sno,right,flage)
{
		document.getElementById('AssignForm').submit();
}

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}

	function deleteFile() {
		var sno = document.getElementsByName('sno1');
		const snoId = [];
		for (var i = 0; i < sno.length; i++) {
			if (sno[i].checked) {
				snoId.push(sno[i].value);
			}
		}

		if (snoId.length == 0) {
			setContent('Please Select checkBox');
			return;
		}
		$.ajax({
			type : "GET",
			url : "unAssign?sno=" + snoId,
			success : function(response) {
				setContent('Success');
				window.location.reload();
				
			},
			error : function(error) {
				setContent('failed');
			}

		});
	}
</script>








<div id="txt">
	<jsp:include page="../tiles/userUploadSubMenu.jsp" />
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


			<div class="col-sm-12">
				<!-- 	====================== Start Table =============================== -->
							<div class="container" style="width: 100%">
			<div class="row">
				<div class="col-sm-12">
					<form action="assignUserReport" id="AssignForm" method="get"
						class="form-style-8">
						<input type="hidden" name="assignUser" value="${dataEntryDataAssignUser[0].assignUser}">
						<div>
						<center>
										<h4>
											<b>Assign User Data</b>
										</h4>
										</center>
								</div>
						<table id="recordTable" class="table display"
					style="font-size: 12px; background-color: #2874A6;  white-space: nowrap; width: 100%;">
				
							<thead>
								<tr style="color: white">
									<th>District</th>
									<th>Sub-District</th>
									<th>Assign User</th>
									<th>File Id</th>
									<th>Uploaded Date</th>
									<th>Delete Date</th>
								<c:if test="${not empty DeleteButton}">
									<th>Action <input type="checkbox"
										style="width: 15px !important;" onclick="toggle1(this);"
										name="checkboxSelected"></th>
								</c:if>
								</tr>
							</thead>
							<tbody id="tbody" style="background: #e6f2ff;">
								<c:forEach items="${dataEntryDataAssignUser}" var="dataEntryDataAssignUser">
										<tr>
											 <td>${dataEntryDataAssignUser.districts}</td>
											 <td>${dataEntryDataAssignUser.subDistrict}</td>
											<td>${dataEntryDataAssignUser.assignUser}</td>
											<td>${dataEntryDataAssignUser.fileId}</td> 
											<td>${dataEntryDataAssignUser.uploadDate}</td> 
											<td>${dataEntryDataAssignUser.deleteDate}</td> 
									<c:if test="${not empty DeleteButton}">
										<td><input type="checkbox"
											value="${dataEntryDataAssignUser.sno }" name="sno1">
											<!-- <a
											class="nav-link btn-sm btn-danger"
											style="cursor: pointer; text-decoration: none !important;"
											onclick="">Un-assign </a> --></td>
									</c:if>
										</tr>
								</c:forEach>
							</tbody>
						</table>
						<center><input class="btn btn-success" type="button" 
							onclick="dataEntryDataAssignUserReport('${report}','1','')"
							value="Assign Report">
						<c:if test="${not empty DeleteButton}">
							<a class="nav-link btn-sm btn-danger"
								style="cursor: pointer; text-decoration: none !important; width: 130px"
								onclick="deleteFile();">Un-assign All </a>
						</c:if>
					</center>
				</form>
			</div>
		</div>
	</div>
	<!-- 	====================== End Table =============================== -->
</div>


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