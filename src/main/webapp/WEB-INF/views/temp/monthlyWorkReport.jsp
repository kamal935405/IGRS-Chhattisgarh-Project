<%-- 
    Document   : monthly work report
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
		
		var start = 2021;
		 var end = new Date().getFullYear();
		 var options='<option value="Select">Select</option>';
		 
		 var year=document.getElementById("year");
		 for(var y = end; y>=start; y--){
			 options=options+'<option value="'+y+'">'+ y +"</option>";
		 }
		 year.innerHTML=options;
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
		var uId=document.getElementById("userName").value;
		if(uId==="Select" ||uId==="")
			{
			setContent("Please select user id  !");
			return;
			}
		var month=document.getElementById("month").value;
		var year=document.getElementById("year").value;
		if(month===""||year==="Select")
			{
			setContent("Please select month and year !");
			return;
			}
		
		document.getElementById("totalWorkReport").submit();
	}

	function setContent(msg) {
		document.getElementById("authModal").style.display = 'block';
		document.getElementById("authContentPara").innerHTML = msg;
	}
</script>
<jsp:include page="../tiles/userUploadSubMenu.jsp" />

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




<div class="form-style-8">
<p class="h2" style="text-align: center; color: #567080;">MONTHLY WORK REPORT</p>

	<form action="monthlyWorkReport" method="POST" id="totalWorkReport">
		<!------------------------------------------------------------------------------------
    	 ------------------------------------For User-Id Search ------------------------------
    	-------------------------------------------------------------------------------------->
		<table class="table" id="userTable">
			<tr>
				<td><label for="districts"><b>District:</b></label> <select
					class="form-control" style="height: 36px; width: 150px;"
					id="district" name="district"
					onchange="selectSubDistrictDropdown(0);" required>
						<option class="form-control" value="Select">Select</option>
						<c:forEach items="${allDistricts}" var="district">
							<option class="form-control" value="${district}">${district}</option>
						</c:forEach>
				</select></td>
				<td><label for="subDistrict"><b>Sub-Registrar:</b></label> <select
					class="form-control" style="height: 36px; width: 150px;"
					id="subDistrict" name="subDistrict"
					onmousedown="selectUserDropdown();"
					onchange="selectUserDropdown(0);" required>
						<option class="form-control" value="Select">Select</option>

				</select></td>
				<td><label for="fileNo"><b>Select User-Id:</b></label> <select
					class="form-control"  id="userName" name="userId" 
					style="width: 210px; height: 100px"  multiple="true">
						<option class="form-control" value="Select">Select</option>
				</select></td>

				<td><label for="month"><b>Select Month</b> </label> <br> 
					<select id="month" name="month" style="width: 150px; height: 36px">
						<option value=''>--Select Month--</option>
						<option value='01'>January</option>
						<option value='02'>February</option>
						<option value='03'>March</option>
						<option value='04'>April</option>
						<option value='05'>May</option>
						<option value='06'>June</option>
						<option value='07'>July</option>
						<option value='08'>August</option>
						<option value='09'>September</option>
						<option value='10'>October</option>
						<option value='11'>November</option>
						<option value='12'>December</option>
				</select></td>



				<td><label for="year"><b>Year<span
							style="color: red">&#42;</span>:
					</b></label><br> <select class="form-control"
					style="height: 36px; width: 150px;" id="year" name="year">
						<option class="form-control" value="Select">Select</option>
				</select></td>



			</tr>

			<tr>
				<td style="text-align: center; position: relative; left: 400px;"><input
					class="btn btn-primary" type="button" value="Search"
					onclick="submitForm()"></td>
			</tr>

			<tr>
			</tr>
		</table>
	</form>
</div>	
<!-- *********************************************************************************************
     Table data for user work Report
********************************************************************************************	 -->
<c:if test="${not empty allData}">
<div class="form-style-8">	



	<table id="userDataEntryReport" class="display" style="width: 100%">
		<thead
			style="font-size: 15px; background-color: #2874A6; white-space: nowrap;">
			<tr style="color: white">
				<th>District</th>
				<th>Sub-District</th>
				<th>User-Id</th>
				<th>From Date</th>
				<th>To Date</th>
				<th>Total Data Entry</th>
			</tr>
		</thead>
		<tbody id="tbody" style="background: #e6f2ff;">
			<c:forEach items="${allData}" var="data">
				<tr>
					<td>${data.District}</td>
					<td>${data.subDistrict}</td>
					<td>${data.userId}</td>
					<td>${data.fromDate}</td>
				    <td>${data.toDate}</td>
					<td>${data.DataEntryFile}</td>
			</c:forEach>
		</tbody>
	</table>
	<a class="btn btn-success" href="${pageContext.request.contextPath}/generateMonthlyWorkReport">
		Generate Work Report				
    </a>
</div>
</c:if>	
	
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
	
	
	
	
	
	
