<%-- 
   Document   : Verify dashboard
   Created on : 03 11, 2020, 05:32:32 PM.
   Author     :  Preeti Rani 
   
   --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script type="text/javascript "
	src="${pageContext.request.contextPath}/staticResources/scripts/helpMenu.js"></script>
<script
	src="https://ajax.googleapis.com/ajax/libs/jquery/3.5.1/jquery.min.js"></script>

<script type="text/javascript">
	
</script>
<jsp:include page="../tiles/verifySubMenu.jsp" />

<!-- ============ Start breadcrumb ================== -->
<!-- <ul class="breadcrumb">
  <li><a href="#">Home</a></li>
  <li><a href="#">Pictures</a></li>
  <li><a href="#">Summer 15</a></li>
  <li>Italy</li>
</ul> -->
<!-- ============ Start End ================== -->
<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content" style="width: 40%;">
			<div class="base-container">
				<br>
				<p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="confBtn"
					style="margin-left: 45%; background-color: green; color: #ffffff;">
					<p class="h6" style="text-align: center;"
						onclick="document.getElementById('myModal').style.display='none'">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>
<div class="container" style="width: 100%">
	<%--  <c:if test="${not empty users}"> --%>
	<div class="form-style-8">
		<h2 style="text-align: center;">List Of District:</h2>
		<div class="panel-group">
			<div class="panel panel-default">
				<c:forEach items="${allDistricts}" var="district">
					<div class="panel-heading">
						<h4 class="panel-title">
							<i class="fa fa-building" style="color: crimson;"
								aria-hidden="true"></i> <a
								onclick="selectSubDistrictDropdown('${district}','${user}','1','Verify');"
								style="cursor: pointer;">${district} </a>
						</h4>
					</div>
				</c:forEach>

			</div>
		</div>

	</div>
	<%--  </c:if> --%>
</div>
<style>
.panel-heading {
	background-color: #ffebcc !important;
	color: #994d00 !important;
	border: 2px solid orange !important;
}

.list-group-item {
	display: flex;
	font: normal normal normal 18px/1 FontAwesome;
}

.dropdown-item {
	text-decoration: none;
	color: black !important;
	font-size: 17px;
}

.dropdown-item:hover {
	font-size: 100%;
	background: orange;
	color: white;
}

.list-group-small {
	position: fixed;
	display: block;
}

ul.breadcrumb {
	margin-top: 10px;
	padding: 10px 16px;
	list-style: none;
	background-color: #eee;
}

ul.breadcrumb li {
	display: inline;
	font-size: 18px;
}

ul.breadcrumb li+li:before {
	padding: 8px;
	color: black;
	content: "/\00a0";
}

ul.breadcrumb li a {
	color: #0275d8;
	text-decoration: none;
}

ul.breadcrumb li a:hover {
	color: #01447e;
	text-decoration: underline;
}
</style>
