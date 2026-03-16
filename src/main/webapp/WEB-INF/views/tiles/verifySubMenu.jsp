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
		style="border-radius: 1px; background-color: #387403;background-image: linear-gradient(to bottom, #66bfff 0%, #61c2ff 25%, #61c2ff 51%, #66bfff 71%, #458aff 100%); height: 75px; padding: 10px;">
		
		
		
		<div id="on_attendance">
			<!--   Start Profile Links -->
			<nav class="navbar navbar-expand-lg"
				style="background: transparent; color: white !important">
				<ul class="nav navbar-nav">
						<%-- <c:if test="${not empty admin}"> --%>
					<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/verifyDashboard"><i class="fa fa-user-circle" aria-hidden="true"></i>
						<c:choose>
				<c:when test="${not empty upload && not empty verify}">
					
								Verify Overview
						
				</c:when>
				<c:otherwise>
					<c:if test="${not empty verify}">
						
								Verify Overview
							
					</c:if>
					<c:if test="${not empty upload}">
						
								Files Overview
							
					</c:if>
				</c:otherwise>
			</c:choose>
					
					</a></li>
					<%-- <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/users"><i class="fa fa-user-plus" aria-hidden="true"></i>Add New User</a></li> --%>
					<%-- </c:if> --%>
				</ul>
			</nav>
			<!--   End Profile Links -->
		</div>
		
	</div>
</div>
