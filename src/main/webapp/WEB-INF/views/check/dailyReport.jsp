<%-- 
    Document   : User Daily Report 
    Created on : 21 Sept, 2022, 5:00:32 PM
    Updated by : Preeti Rani
--%>


<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="RegisterForm"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/dailyReport.js'/>"></script>
<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>

<style>
body {
  padding : 10px ;
  
}
#exTab1 .tab-content {
  color : white;
  background-color: #428bca;
  padding : 5px 15px;
}

#exTab2 h3 {
  color : white;
  background-color: #428bca;
  padding : 5px 15px;
}

/* remove border radius for the tab */

#exTab1 .nav-pills > li > a {
  border-radius: 0;
}

/* change border radius for the tab , apply corners on top*/

#exTab3 .nav-pills > li > a {
  border-radius: 4px 4px 0 0 ;
}

#exTab3 .tab-content {
  color : white;
  background-color: #428bca;
  padding : 5px 15px;
}


</style>
<script type="text/javascript">
	var request, fileId;
	$(document).ready(function() {
		$('#recordTable').DataTable({
			"pagingType" : "full_numbers"
		});
	});
	
	
	
	
	function missingReport(sno, right, flage) {
		if (isChecked == true)
			document.getElementById('missingReportForm').submit();
	}

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}

	function report(sno, right, flage, statusBut) {

		document.getElementById('searchReportForm').submit();
	}
	 

</script>



<div id="printModel" class="base-modal"
	style="display: none; z-index: 99999;">
	<a href="#"
		style="text-decoration: none; color: red; font-family: cambria; font-size: 20px;"><span
		onclick="deleteFile();"
		class="base-closebtn base-hover-red base-display-topright">Close
	</span></a>
	<div id="printDiv"
		class="base-modal-content base-card-8 base-animate-zoom"
		style="float: left; width: 50%; height: 99%;"></div>
</div>

<div id="singlePrintModal" class="modal"
	style="display: none; z-index: 100000;">
	<div class="modal-content">
		<div class="modal-header" style="background-color: #387403;"
			id="singlePrintDiv"></div>
	</div>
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




<c:if test="${not empty msg}">
	<div id="modal" class="modal"
		style="display: block; width: 35%; height: 200px; top: 15px; left: 30%;">
		<div class="modal-content" style="height: 100%;">
			<div class="modal-header" style="background-color: #387403;">
				<span class="close"
					onclick="document.getElementById('modal').style.display='none'"
					style="color: #FFFFFF;">&times;</span>

			</div>
			<div class="modal-body"
				style="background-color: #387403; padding-top: 5%;">
				<p style="text-align: center; color: #ffffff;" class="h3"
					id="contentPara">${msg}</p>
			</div>
		</div>
	</div>
</c:if>
<div id="txt" class="desktopDisplay" style="display: none;">
	<jsp:include page="../tiles/checkSubMenu.jsp" />
</div>
<div class="container" style="width: 100%">
	<div class="row">
		<div class="col-sm-12">
			<div class="form-style-8" style="padding-top: 15px !important;">
				<p class="h1"
					style="font-family: cambria; text-align: center; color: #387403;">
					Daily Report</p>

		<nav>
  <div class="nav nav-tabs" id="nav-tab" role="tablist">
    <a class="nav-item nav-link active" id="nav-home-tab" data-toggle="tab" href="#nav-home" role="tab" aria-controls="nav-home" aria-selected="true">Home</a>
    <a class="nav-item nav-link" id="nav-profile-tab" data-toggle="tab" href="#nav-srFiles" role="tab" aria-controls="nav-profile" aria-selected="false">Sr Files</a>
    <a class="nav-item nav-link" id="nav-contact-tab" data-toggle="tab" href="#nav-loginTime" role="tab" aria-controls="nav-contact" aria-selected="false">login Time</a>
  </div>
</nav>
<div class="" id="">
<a href="${pageContext.request.contextPath}/backupdbtosql">Click me</a>
</div>
<div class="tab-content" id="nav-tabContent">
  <div class="tab-pane fade show active" id="nav-home" role="tabpanel" aria-labelledby="nav-home-tab">
  SQL Query Runs
   <jsp:include page="queryRuns.jsp" />  
  </div>
  <div class="tab-pane fade" id="nav-srFiles" role="tabpanel" aria-labelledby="nav-profile-tab">
  	How many files SR have to do?
  	 <jsp:include page="bulkApprovedCount.jsp" />  
  
  </div>
  <div class="tab-pane fade" id="nav-loginTime" role="tabpanel" aria-labelledby="nav-contact-tab">
  All Users Login time
   <jsp:include page="userLoginTimes.jsp" />  
  </div>
</div>


		</div>
	</div>
</div>
</div>
<style>

hr {
	margin-top: -10px;
	margin-bottom: 10px;
}

tr {
	border-spacing: 5px;
}







</style>


<script>
function toggle1(source) {
	var checkboxes = document.querySelectorAll('input[type="checkbox"]');
	for (var i = 0; i < checkboxes.length; i++) {
		if (checkboxes[i] != source)
			checkboxes[i].checked = source.checked;
	}
}
</script>
