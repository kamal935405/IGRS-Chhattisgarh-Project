<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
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
<div class="base-bar" style="">
	<div class="navBody"
		style="border-radius: 1px; background-color: green; padding: 10px;">



		<div id="on_attendance">
			<!--   Start Profile Links -->
			<nav class="navbar navbar-expand-lg"
				style="background: transparent; color: white !important">
				<ul class="nav navbar-nav">
				
				<c:if test="${not empty uploadDistrictAdmin}">
				   <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/retrieveTFile"><i class="fa fa-home" aria-hidden="true"></i>Dashboard</a></li>
				   <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/dataEntryCSV"><i class="fa fa-upload" aria-hidden="true"></i>Upload PDF</a></li>
				   <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/addUploadUser"><i class="fa fa-user-plus" aria-hidden="true"></i>Add New Upload User</a></li>
				  <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/logsUploadUser"><i class="fa fa-database" aria-hidden="true"></i>Logs</a></li>
				  <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/userWorkReport"><i class="fa fa-address-book-o" aria-hidden="true"></i>Work Report</a></li>
				  <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/totalReport"><i class="fa fa-list-alt" aria-hidden="true"></i>Total Report</a></li>
				  </c:if> 
				   <c:if test="${not empty uploadDistrictUser}">
				    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/retrieveTUFile"><i class="fa fa-user-circle" aria-hidden="true"></i>Dashboard</a></li>
				    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/assignUserWorkReport"><i class="fa fa-address-book-o" aria-hidden="true"></i>Work Report</a></li>
				   </c:if> 
					
				</ul>
			</nav>
			<!--   End Profile Links -->
		</div>
		
	</div>
</div>
