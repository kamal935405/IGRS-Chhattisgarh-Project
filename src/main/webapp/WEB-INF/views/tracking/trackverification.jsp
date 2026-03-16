<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page contentType="text/html; charset=UTF-8"%>
<script type="text/javascript">
	$(document).ready(function() {
		$('#scanningTable').DataTable({
			"pagingType" : "full_numbers",
			'order' : []
		});
	});

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}
	
	
	function toggleTable(e) {
		const districtName = event.target.getAttribute("data-district");
		const loader = document.getElementById(districtName);

		loader.style.display = 'block';
		
        e.preventDefault(); // Prevent the default behavior of the anchor tag
        var clickedRow = e.target.closest('tr'); // Find the closest parent row

        // Check if the next sibling is a details row
        if (clickedRow.nextElementSibling && clickedRow.nextElementSibling.classList.contains('details-row')) {
            // If the details row already exists, toggle its display
            var detailsRow = clickedRow.nextElementSibling;
            detailsRow.style.display = (detailsRow.style.display === 'none' || detailsRow.style.display === '') ? 'table-row' : 'none';
        } else {
        	
        	// Fetch dynamic table data using AJAX
            fetch("${pageContext.request.contextPath}/getVerificationDetailByDistrict?district=" + event.target.getAttribute("data-district"))
                .then(response => response.json())
                .then(data => {
                    // Call a function to create and display the dynamic table
                	var detailsRow = createDetailsRow(data); // Create a new details row
                    clickedRow.parentNode.insertBefore(detailsRow, clickedRow.nextSibling);
					loader.style.display = 'none';
                })
                .catch(error =>
				 console.error('Error fetching data:', error));
        
        }
        
    }
	

	function createDetailsRow(data) {
		
		// Get the existing details row, if any
		var existingDetailsRow = document.querySelector('.details-row');

        if (existingDetailsRow) {
        existingDetailsRow.parentNode.removeChild(existingDetailsRow);
       }
	
        // Create a new tr element with a class for styling
        var detailsRow = document.createElement('tr');
        detailsRow.classList.add('details-row');

        // Create a td element to hold the nested table
        var detailsCell = document.createElement('td');
        detailsCell.setAttribute('colspan', '8'); // Set the colspan to match the number of columns in the main table

        // Create a nested table for the details
        var nestedTable = document.createElement('table');
        nestedTable.classList.add('table', 'table-responsive', 'nested-table');
        nestedTable.style.width = '100%';
        nestedTable.style.borderCollapse = 'collapse';

        /// Populate the table with data
        data.forEach(function (record) {
            var row = document.createElement('tr');
            var rowStyles = 'border: 1px solid #dddddd; text-align: left; padding: 8px;';
            var values = [record.subDistrictName, record.fileCount, record.approvedCount, record.approvedPercentageByIgrs, record.yesterdayApprovedFiles, record.rejectedCount, record.rejectPercentageByIgrs, record.yesterdayRejectedFiles];

            values.forEach(function (value) {
                var td = document.createElement('td');
                td.textContent = value;
                td.style.cssText = rowStyles;
                row.appendChild(td);
            });

            nestedTable.appendChild(row);
        });
        
        // Append the nested table to the details cell
        detailsCell.appendChild(nestedTable);

        // Append the details cell to the details row
        detailsRow.appendChild(detailsCell);

        return detailsRow;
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
			<h3 class="font-weight-bold">Track Verification</h3>
		</div>
	</div>
	<div class="row mt-5">

		<div class="col-12 ">
			<table class="table table-responsive" id="scanningTable">
				<thead class="bgTd text-white">
					<tr >
					    <th rowspan="3" style="vertical-align : middle;text-align:center;" >District Name</th>
						<th colspan="1" scope="colgroup" style="text-align: center;">Data Entry</th>
						<th colspan="3" scope="colgroup" style="text-align: center;">Verification Status By IGRS</th>
						<th colspan="3" scope="colgroup" style="text-align: center;">Rejection Status By IGRS</th>
						
					</tr>
					<tr>
                        <th colspan="1" scope="colgroup" style="text-align: center;">Total Data Entry Done Over Portal</th>
						<th colspan="2" scope="colgroup" style="vertical-align : middle;text-align:center;">Total Verification Done By IGRS Department</th>
						<th colspan="1" scope="colgroup" style="text-align: center;">Previous Day Verification Done By IGRS Department</th>
						<th colspan="2" scope="colgroup" style="vertical-align : middle;text-align:center;">Total Rejection Done By IGRS Department</th>
						<th colspan="1" scope="colgroup" style="text-align: center;">Previous Day Rejection Done By IGRS Department</th>
					</tr>
					<tr>
						<th>Documents In No.s</th>
						<th>Documents In No.s</th>
						<th>Documents In %</th>
						<th>Documents In No.s</th>
						<th>Documents In No.s</th>
						<th>Documents In %</th>
						<th>Documents In No.s</th>
						
					</tr>
				</thead>
				<tbody>
					<!-- Total Row -->
					<c:forEach items="${verificationDataDistrictWise}" var="record">
					<tr>
							<td style="font-weight: bold;"><a
								href="${pageContext.request.contextPath}/getVerificationDetailByDistrict?district=${record.districtName}"
								data-district="${record.districtName}"
								onclick="toggleTable(event)" style="text-decoration: underline;">
									${record.districtName} ▼<!-- Upward arrow -->
							</a>
							<span id="${record.districtName}" style="display: none;">
								<img width="20" height="20" src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
							</span>
						</td>
							<td style="font-weight: bold;">${record.fileCount}</td>
						<td style="font-weight: bold;">${record.approvedCount}</td>
						<td style="font-weight: bold;">${record.approvedPercentageByIgrs}</td>
						<td style="font-weight: bold;">${record.yesterdayApprovedFiles}</td>
						<td style="font-weight: bold;">${record.rejectedCount}</td>
						<td style="font-weight: bold;">${record.rejectPercentageByIgrs}</td>
						<td style="font-weight: bold;">${record.yesterdayRejectedFiles}</td>
					</tr>
					</c:forEach>

				</tbody>
			</table>
		</div>
	</div>

</div>

<script type="text/javascript">
	$(".clickable-row").click(function() {
		//window.location = $(this).data("href");
	});
</script>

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



table>*>tr>* {
	border: 1px inset #bbb;
}

table {border-collapse:collapse; table-layout:fixed; width:200px;border: 1px outset #bbb;}

       table td { width:100px; word-wrap:break-word;}


/* Right-align budget numbers in the first column: */
table>tbody>tr>td:first-child {
	text-align: center;
}




</style>
