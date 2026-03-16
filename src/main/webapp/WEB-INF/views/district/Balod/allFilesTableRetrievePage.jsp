<%-- 
    Document   : Retrieve Page Table
    Author     : @Ankush 
--%>
<%@page pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<form action="generateApprovedReports" id="reportForm" method="POST">
	<!-- hidden values -->
	<input type="hidden" name="subDistrict" value="${subDistrict}">
	<input type="hidden" name="district" value="${district}"> <input
		type="hidden" name="statusBut" value="A">

	<table id="recordTable" class="table table-responsive display"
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
	<c:if test="${not empty report}">
		<div class="text-center m-3">
			<input class=" text-center btn btn-primary" type="Submit"
				value="All Export">
		</div>
	</c:if>
</form>
