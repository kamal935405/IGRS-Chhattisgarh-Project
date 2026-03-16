<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<style>
.navbar {
	overflow: unset !important;
	background-color: none;
	width: auto !important;
	height: auto !important;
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

					<li class="nav-item"><a class="nav-link"
						href="${pageContext.request.contextPath}/verifyUserDashboard"><i
							class="fa fa-user-circle" aria-hidden="true"></i>Dashboard</a></li>
					<li class="nav-item"><a class="nav-link"
						href="${pageContext.request.contextPath}/addVerifyUser"><i
							class="fa fa-user-plus" aria-hidden="true"></i>Verify User</a></li>
					<li class="nav-item"><a class="nav-link"
						href="${pageContext.request.contextPath}/logsQCUser"><i
							class="fa fa-database" aria-hidden="true"></i>Logs</a></li>

					<li class="nav-item"><a class="nav-link"
						href="${pageContext.request.contextPath}/updateLogsQcUser"><i
							class="fa fa-cogs" aria-hidden="true"></i>Update Logs</a></li>
					<c:if test="${uId=='root' }">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/vendorReport"><i
								class="fa fa-handshake-o" aria-hidden="true"></i>Vendor Report</a></li>

						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/workReportVerifyUser"><i
								class="fa fa-table" aria-hidden="true"></i>work Report</a></li>										
					</c:if>
				</ul>
			</nav>
			<!--   End Profile Links -->
		</div>
		
	</div>
</div>
