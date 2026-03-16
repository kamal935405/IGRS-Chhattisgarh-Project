<%-- 
    Document   : Lots
    Author     : Preeti Rani
--%>
<%@page pageEncoding="UTF-8"%>

<form action="generateLotsReports" id="reportLotsForm" method="post"
	class="mt-4">
	<input type="hidden" name="subDistrict1" value="${subDistrict}">
	<input type="hidden" name="district1" value="${district}"> 
		
	<table id="recordTable1" class="table display"
		style="font-size: 12px; background-color: #2874A6;">
		<thead>
		<tr style="color:white;">
		        <th>S. No.</th>
		        <th>Financial Year</th>
				<th>Total Volumes</th>
				<th>Total Files</th>
				<th>Approved Files</th>
				<th>Approved Files Percentage</th>
		</tr>
		</thead>
		<tbody id="tbody" style="background: #e6f2ff;">

		</tbody>
		</table>
	<div class="row">
			<input class="btn btn-primary form-group" type="submit"
				<%-- onclick="tableIsEmptyLots('${report}','','${subDistrict}','${district}')" --%>
				value="All Export">
	</div>


</form>