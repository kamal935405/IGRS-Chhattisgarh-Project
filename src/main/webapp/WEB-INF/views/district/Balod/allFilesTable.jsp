<%-- 
    Document   : Verify Main Form
    Author     : Preeti Rani
--%>
<%@page pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<form action="generateReports" id="reportFormAllFileTable" method="post"
	class="mt-4">
	<input type="hidden" name="subDistrict" value="${subDistrict}">
	<input type="hidden" name="district" value="${district}"> <input
		type="hidden" name="statusBut" id="statusBut" value=""> <input
		type="hidden" name="deleteButton" id="DeleteButton"
		value=${DeleteButton }>

	<table id="recordTable" class="table display"
		style="font-size: 12px; background-color: #2874A6;">
		<thead style="color: white;">
			<tr>
				<th><input type="checkbox" style="width: 15px !important;"
					onclick="toggle1(this);" name="checkboxSelected"></th>
				<th>File-Id</th>
				<th>Action</th>
				<th>Status</th>
				<th>Verified By</th>
				<th>Verified Date</th>
				<th>Reasons</th>
				<th>Comments</th>
				<c:if test="${DeleteButton eq '1' || fn:contains(uId,'UploadUser') }">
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
				<!-- <th>Market Value</th>
				<th>Sale Value</th>
				<th>Stamp Duty</th> -->
				<!-- <th>Tehsil</th>
				<th>Village Name</th>
				<th>Village Name (Hindi)</th> -->
				<!-- <th>Ward Name</th>
				<th>Ward Name (Hindi)</th> -->
				<!-- <th>Ward/ Halka No.</th> -->

				<th>Action</th>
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
<c:if test="${uId eq 'root'}">
	<div class="row">
		<div class="col-lg-4 col-md-4 col-6">
			<input class="btn btn-success form-group" type="button"
				onclick="tableIsEmpty('${report}','S','${subDistrict}','${district}')"
				value="Export">
		</div>
		<div class="col-lg-4 col-md-4 col-6">
			<input class="btn btn-primary form-group" type="button"
				onclick="tableIsEmpty('${report}','','${subDistrict}','${district}','@All')"
				value="All Export">
		</div>

		<div class="col-lg-4 col-md-4 col-6">
			<input class="btn btn-primary form-group" type="button"
				onclick="tableIsEmpty('${report}','P','${subDistrict}','${district}')"
				value="All Pending Export">
		</div>
		<div class="col-lg-4 col-md-4 col-6">
			<input class="btn btn-primary form-group form-group" type="button"
				onclick="tableIsEmpty('${report}','R','${subDistrict}','${district}')"
				value="All Rejected Export">
		</div>
		<c:if test="${not empty verify}">
			<div class="col-lg-4 col-md-4 col-6" style="display: none">
				<input class="btn btn-primary" type="button"
					onclick="approveAll('','${approve}','1','A','${subDistrict}')"
					value="Bulk Approved">
			</div>
		</c:if>

	</div>
	
		<div class="row">


			<div class="col-lg-4 col-md-4 col-6">

				<input class="btn btn-primary" type="button"
					onclick="deleteRecord('${report}','D','${subDistrict}','${district}')"
					value="Bulk Delete">
			</div>

			<div class="col-lg-4 col-md-4 col-6">
				<a class="btn btn-primary" onclick="openbulkUpdateStatus();">Bulk
					Update Status</a>

			</div>


		</div>
	</c:if>

	<!-- update by ankush -->




	<%-- <input class="btn btn-info"
		style="width: 20% !important;margin-left: 2%;"
		type="button" onclick="approveAll('','${approve}','1','A','${subDistrict}')"
		value="Rejected Export"> --%>

</form>

<!-- choose status start -->
<div id="chooseStatus" style="display: none">
	<form class="form-horizontal"
		action="${pageContext.request.contextPath}/#" method="POST"
		id="chooseStatusForms">
		<div class="modal-body" style="border-radius: 3px;">
			<div class="row" style="line-height: 16px;">
				<div class="col-sm-12">
					<div class="row">
						<div class="col-sm-12">
							<div class="form-group" style="display: flex;">
								<input type="radio" id="statusChange" name="statusChange"
									value="A"> <label for="statusChange">A</label><br>
								<input type="radio" id="statusChange" name="statusChange"
									value="P"> <label for="statusChange">P</label><br>
								<input type="radio" id="statusChange" name="statusChange"
									value="NP"> <label for="statusChange">NP</label><br>
								<br> <input type="radio" id="statusChange"
									name="statusChange" value="NPP"> <label
									for="statusChange">NPP</label><br> <input type="radio"
									id="statusChange" name="statusChange" value="R"> <label
									for="statusChange">R</label><br> <input type="radio"
									id="statusChange" name="statusChange" value="NR"> <label
									for="statusChange">NR</label><br> <br>
							</div>
						</div>
					</div>
				</div>
			</div>
			<div class="row" style="line-height: 5px;">
				<div class="col-sm-12">
					<div class="row" id="addPageSuccess"
						style="color: red; display: none;">
						<h5>Page added successfully...</h5>
					</div>
					<div class="row" id="addPageSuccess2"
						style="color: red; display: none;">
						<h5>Sorry! You can't add file..</h5>
					</div>
					<div class="row" id="addPageError"
						style="color: red; display: none;">
						<h5>Something wrong(You can't add file in mid)...</h5>
					</div>
				</div>
			</div>
			<div class="row">
				<div class="col-12 text-center">
					<div id="loaderAdd" style="display: none">
						<img width="100" height="100"
							src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
					</div>
				</div>
			</div>
			<div class="row">
				<div class="col-sm-12 text-center">
					<input type="button" class="btn btn-danger"
						onclick="bulkUpdateStatus()" value="Sure" />
				</div>
			</div>

		</div>
	</form>
</div>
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
  
</style>
