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
		style="border-radius: 1px; background-color: #387403;background-image: linear-gradient(to bottom, #66bfff 0%, #61c2ff 25%, #61c2ff 51%, #66bfff 71%, #458aff 100%); height: auto; padding: 10px;">
		
		
		
		<div id="on_attendance">
			<!--   Start Profile Links -->
			<nav class="navbar navbar-expand-lg"
				style="background: transparent; color: white !important">
				<ul class="nav navbar-nav">

					<li class="nav-item"><a class="nav-link"
						href="${pageContext.request.contextPath}/home"
						style="color: white;"><i class="fa fa-file" aria-hidden="true"></i>Overview</a></li>
				
					<c:if test="${not empty registerReturnForm}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/searchFile"
							style="color: white;"><i class="fa fa-search"
								aria-hidden="true"></i>Search File</a></li>
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/register"
							style="color: white;"><i class="fa fa-pencil"
								aria-hidden="true"></i>Register Form</a></li>
					<li class="nav-item"><a class="nav-link"
						href="${pageContext.request.contextPath}/returnFiles"
						style="color: white;"><i class="fa fa-pencil"
							aria-hidden="true"></i>Return Form</a></li>
                      </c:if>
                      
					<c:if test="${not empty validationReportView}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/validationReport"
							style="color: white;"><i class="fa fa-check-square-o"
								aria-hidden="true"></i>Validation Report</a></li>
								</c:if>
						
						
					<%-- <c:if test="${not empty missingVolumeView}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/missingPdf"
							style="color: white;"><i class="fa fa-file-excel-o"
								aria-hidden="true"></i>Missing PDF</a></li>
					</c:if> --%>
					
					<%--  <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/missingVolume"><i class="fa fa-file-excel-o" aria-hidden="true"></i>Missing Volume</a></li> 		 --%>
					
					
					<c:if test="${not empty upload1}">
								<li class="nav-item">
								
								 <a class="nav-link"
							href="${pageContext.request.contextPath}/dataEntryCSV"
							style="color: white;"><i class="fa fa-file-excel-o"
								aria-hidden="true"></i>Data Entry Form</a></li>
								
								</c:if>
								<c:if test="${not empty testingModule}">
									<li class="nav-item">
									
									 <a class="nav-link"
								href="${pageContext.request.contextPath}/verifyUserDashboard"
								style="color: white;"><i class="fa fa-file-excel-o"
									aria-hidden="true"></i>Testing Team Module</a></li>
								
								</c:if>



					<c:if test="${not empty registerReturnForm}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/bulkUpdateVolume"
							style="color: white;"><i class="fa fa-Link"
								aria-hidden="true"></i>Bulk Update Volume </a></li>

					</c:if>
					<c:if test="${uId=='CHIPS' || uId=='root' }">

						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/activitiesHistory"
							style="color: white;"><i class="fa fa-history"
								aria-hidden="true"></i>Freeze History</a></li>


					</c:if>
					<c:if test="${uId=='root' }">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/dailyScanningReport"
							style="color: white;"><i class="fa fa-industry"
								aria-hidden="true"></i> Monthly Report</a></li>
					</c:if>
					
					<li class="nav-item"><a class="nav-link"
						href="${pageContext.request.contextPath}/trackigrs"
						style="color: white;"><i class="fa fa-balance-scale"
							aria-hidden="true"></i>Track IGRS</a></li>


					<c:if test="${uId=='CHIPS' || uId=='root' || uId=='IGRS' }">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/trackverification"
							style="color: white;"><i class="fa fa-balance-scale"
								aria-hidden="true"></i>Track Verification</a></li>
				    </c:if>

					<c:if test="${uId=='root' }">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/dailyProgressReport"
							style="color: white;"><i class="fa fa-bar-chart"
								aria-hidden="true"></i> Daily Progress Report </a></li>
					</c:if>

				</ul>
			</nav>
			<!--   End Profile Links -->
		</div>
		
	</div>
</div>
