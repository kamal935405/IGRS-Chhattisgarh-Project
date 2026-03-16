<%-- 
    Document   : Verify Main Form
    Author     : Preeti Rani
--%>
<%@page pageEncoding="UTF-8"%>
<%@ taglib uri = "http://java.sun.com/jsp/jstl/functions" prefix = "fn" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<script type="text/javascript">
	$(document).ready(function() {
		var table = $('#volumeTables').DataTable();
	});
</script>

<form action="generateReports" id="reportForm" method="post"
	class="mt-4">
	<input type="hidden" name="subDistrict" value="${subDistrict}">
	<input type="hidden" name="district" value="${district}"><input
		type="hidden" name="deleteButton" id="DeleteButton"
		value=${DeleteButton }>
	<table id="volumeTables" class="table display"
		style="font-size: 12px; background-color: #2874A6;">
		<thead style="color: white;">
			<tr>
				<th>#</th>
				<th>Volume No.</th>
				<th>Total</th>
				<c:if test="${page=='Verify'  &&  not empty verify }">
					<th>Approved</th>
					<th>Pending</th>
					<th>Volume Approve</th>
				</c:if>
				<th>Export</th>
				<th>Down</th>
			</tr>
		</thead>
		<tbody id="volumetbody" style="background: #e6f2ff;">
		</tbody>
	</table>


	<div class="row mt-4">
		<div class="col-12 text-center">
			<div id="loaderVolumeTable" style="display: none">
				<img width="100px" height="100px"
					src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
			</div>
		</div>
	</div>

	<br>
	<div class="row">
		<div class="col-lg-2 col-md-2 col-6">
			<%-- <input class="btn btn-success form-group" type="button"
				onclick="volumeTableDataExport('volumesExport','${subDistrict}','${district}')"
				value="Volumes ">  --%>
			<a class="btn btn-sm btn-success form-group"
				style='cursor: pointer; color: white !important'
				onclick="volumeTableDataExport('volumesExport','${subDistrict}','${district}','${page}')">VOLUMES
				<i class="fa fa-arrow-down"> </i>
			</a>

		</div>
		<div class="col-lg-2 col-md-2 col-6">
			<%-- <input class="btn btn-primary form-group" type="button"
				onclick="volumeTableDataExport('allDeedExport','${subDistrict}','${district}')"
				value="Deed Export"> --%>
			<a class="btn btn-sm btn-success form-group"
				style='cursor: pointer; color: white !important'
				onclick="volumeTableDataExport('allDeedExport','${subDistrict}','${district}','${page}')">DEED
				<i class="fa fa-arrow-down"> </i>
			</a>
		</div>
		<div class="col-lg-2 col-md-2 col-6">
			<%-- <input class="btn btn-primary form-group" type="button"
				onclick="volumeTableDataExport('totalDataExport','${subDistrict}','${district}')"
				value="All Deed Export">
				 --%>
			<a class="btn btn-sm btn-success form-group"
				style='cursor: pointer; color: white !important'
				onclick="volumeTableDataExport('totalDataExport','${subDistrict}','${district}')">ALL
				DEED <i class="fa fa-arrow-down"> </i>
			</a>
		</div>

	</div>


</form>

<div id="mainInnerTableDivVerify" style="display: none">
	<table id="mainInnerTableVerify" class="table"
		style="font-size: 12px; background-color: #2874A6;">
		<thead style="color: white;">
			<tr>
				<th>File-Id</th>
				<th>Action</th>
				<th>Status</th>
				<th>Verified By</th>
				<th>Verified Date</th>
				<th>Reasons</th>
				<th>Comments</th>
				<c:if test="${DeleteButton eq '1' or uId.contains('UploadUser') }">
					<th>Neel Verified By</th>
					<th>Neel Verified Date</th>
					<th>Neel Reasons</th>
					<th>Neel Comments</th>
				</c:if>
				<th>Upload Date</th>
				<th>Volume No.</th>
				<th>Book No.</th>
				<th>Document No.</th>
				<th>Date Of Registration</th>
				<th>Document Type</th>
				<th>Registration District</th>
				<th>Sr Location</th>
				<th>Revenue District</th>
				<th>Action</th>
				<th></th>
				<th></th>
				<th></th>
				<th></th>
				<th></th>
			</tr>
		</thead>
		<tbody style="background: #e6f2ff;">

		</tbody>
	</table>

</div>



<div id="mainInnerTableDivRetrieve">
	<table id="mainInnerTableRetrieve" class="table"
		style="font-size: 12px; background-color: #2874A6;">
		<thead style="color: white;">
			<tr>
				<th><input type="checkbox" onclick="toggle1(this);"
					name="checkboxSelected" id="selectAll"
					style="width: 15px !important;"></th>
				<th>File-Id</th>
				<th>Action</th>
				<th>Verified By</th>
				<th>Verified Date</th>
				<th>Upload Date</th>
				<th>Volume No.</th>
				<th>Book No.</th>
				<th>Document No.</th>
				<th>Page From</th>
				<th>Page To</th>
				<th>Date Of Registration</th>
				<th>Document Type</th>
				<th>Registration District</th>
				<th>Sr Location</th>
				<th>Revenue District</th>
				<th></th>
				<th></th>
				<th></th>
				<th></th>
				<th></th>

			</tr>
		</thead>
		<tbody id="tbody" style="background: #e6f2ff;">
		</tbody>
	</table>

</div>

<div id="volumeTablePage"></div>

<!-- choose status end -->
<style>
@media screen and (min-width: 0px) and (max-width:757px) {
	.modal-content {
		width: 80% !important;
	}
}

.modal-content {
	background-color: #F1FEF8;
	margin: auto;
	padding: 20px;
	border: 1px solid #888;
	width: 40%;
}

/* The Close Button */
.close {
	color: #aaaaaa;
	float: right;
	font-size: 28px;
	font-weight: bold;
}

.close:hover, .close:focus {
	color: #000;
	text-decoration: none;
	cursor: pointer;
}

.modal-header {
	padding: 2px 16px;
	background-color: #5cb85c;
	color: white;
}

.modal-body {
	padding: 2px 16px;
}

.modal-footer {
	padding: 2px 16px;
	background-color: #5cb85c;
	color: white;
}

.fa-download {
	color: white;
}

#mainInnerTableVerify, #mainInnerTableRetrieve {
	overflow: scroll;
	display: inline-block;
	white-space: nowrap;
	width: 100%;
	max-height: 1000px;
}

#volumeTables tbody tr {
	background-image: linear-gradient(to bottom, #FFFFFF 0%, #F8F8F8 25%, #F5F5F5 51%, #F0F0F0
		71%, #E8E8E8 100%);
}

table {
	height: 100%;
	table-layout: fixed;
}

#volumeTables {
	/* display: inline-block; */
	white-space: nowrap;
	border-collapse: collapse;
}

table.dataTable.display tbody tr, table.dataTable.display tbody tr {
	background-image: linear-gradient(to bottom, #FFFFFF 0%, #F8F8F8 25%, #F5F5F5 51%, #F0F0F0
		71%, #E8E8E8 100%);
}

#volumeTables tbody thead tr {
	color: white;
	background-image: linear-gradient(to bottom, #00BFFF 0%, #00BFFF 25%, #00BFFF 51%, #00BFFF
		71%, #00BFFF 100%) !important;
}
</style>
