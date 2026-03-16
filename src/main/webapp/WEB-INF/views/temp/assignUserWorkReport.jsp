<%-- 
    Document   : data entry work report
    kamal
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>
	
	
<script type="text/javascript">
	$(document).ready(function() {
		$('#userDataEntryReport').DataTable({
			"pagingType" : "full_numbers"
		});
	});
	function selectSubDistrictDropdown(search) {
		searchD = search;

		if (search == 0) {
			var district = document.getElementById('district');
		} else {
			var district = document.getElementById('district1');
		}
		var url = "getHelp?help=getSubDistrict&key=subDistrict&value=";
		for (var i = 0; i < district.length; i++) {
			if (district.options[i].selected) {
				url = url + district.options[i].value + ",";
			}
		}
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		try {
			request.onreadystatechange = setSubDistrict;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
			alert(e);
		}
	}
	function setSubDistrict() {
		if (searchD == 0) {
			var subDistrictMenu = document.getElementById("subDistrict");
		} else {
			var subDistrictMenu = document.getElementById("subDistrict1");
		}
		var options;
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			subDistrictMenu.innerHTML = options;
		}
	}
	function selectUserDropdown() {
		var subDistrict = document.getElementById('subDistrict');

		var url = "getUploadHelp?help=getUser&key=user&value=";
		for (var i = 0; i < subDistrict.length; i++) {
			if (subDistrict.options[i].selected) {
				url = url + subDistrict.options[i].value + ",";
			}
		}
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		try {
			request.onreadystatechange = setUser;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
			alert(e);
		}
	}
	function setUser() {
		var userMenu = document.getElementById("userName");
		var options;
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			userMenu.innerHTML = options;
		}
	}

	
	function submitForm() {
		document.getElementById("userWorkReport").submit();
	}

	function setContent(msg) {
		document.getElementById("authModal").style.display = 'block';
		document.getElementById("authContentPara").innerHTML = msg;
	}
</script>

<div class="base-bar" style="">
	<div class="navBody"
		style="border-radius: 1px; background-color: green; padding: 10px;">



		<div id="on_attendance">
			<!--   Start Profile Links -->
			<nav class="navbar navbar-expand-lg"
				style="background: transparent; color: white !important">
				<ul class="nav navbar-nav">
				    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/retrieveTUFile"><i class="fa fa-user-circle" aria-hidden="true"></i>Dashboard</a></li>
				    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/assignUserWorkReport"><i class="fa fa-address-book-o" aria-hidden="true"></i>Work Report</a></li>
				</ul>
			</nav>
			<!--   End Profile Links -->
		</div>
		
	</div>
</div>

<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content" style="width: 40%;">
			<div class="base-container">
				<br>
				<p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="btn btn-success"
					style="margin-left: 45%; margin-bottom: 5%; cursor: pointer;"
					onclick="document.getElementById('myModal').style.display='none'">
					<p class="h5" style="font-family: cambria; text-align: center;">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>


<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 150px; top: 15px; margin-left: 435px;">
		<div class="modal-header" style="background-color: #387403;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none'"
				style="color: #FFFFFF; margin-left: 385px; cursor: pointer;">&times;</span>
		</div>
		<p style="text-align: center; color: #ffffff;" class="h3 mt-3"
			id="authContentPara"></p>

	</div>
</div>

<!-- *********************************************************************************************
     Table data for user work Report
********************************************************************************************	 -->

<div class="form-style-8">	
<p class="h2" style="text-align: center; color: #567080;">Data Entry
	Report</p>


	<table id="userDataEntryReport" class="display" style="width: 100%">
		<thead
			style="font-size: 15px; background-color: #2874A6; white-space: nowrap;">
			<tr style="color: white">
				<th>District</th>
				<th>Sub-District</th>
				<th>User-Id</th>
				<th>Date</th>
				<th>Total Data Entry</th>
			</tr>
		</thead>
		<tbody id="tbody" style="background: #e6f2ff;">
			<c:forEach items="${allData}" var="data">
				<tr>
					<td>${data.District}</td>
					<td>${data.subDistrict}</td>
					<td>${data.userId}</td>
					<td>${data.date}</td>
					<td>${data.DataEntryFile}</td>
			</c:forEach>
		</tbody>
	</table>
<c:if test="${msg != 'No record found'}">	
	<a class="btn btn-success" href="${pageContext.request.contextPath}/generateDataEntryWorkReport">
		Generate Work Report				
    </a>
</c:if>
</div>

	
<style>
.navbar {
  overflow: unset !important;
    background-color: none;
  width: auto !important; 
}
.fa{
    font-size: 23px;
    margin-right: 10px;
}
.nav-item:hover{
    background: lightskyblue;
    color: black !important;
    border-radius: 3px;
    font-size: 17px;
}
</style>	
