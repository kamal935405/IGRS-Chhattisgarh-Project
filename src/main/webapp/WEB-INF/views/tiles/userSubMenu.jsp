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
<div class="base-bar">
	<div class="navBody"
		style="border-radius: 1px; background-color: #387403;background-image: linear-gradient(to bottom, #66bfff 0%, #61c2ff 25%, #61c2ff 51%, #66bfff 71%, #458aff 100%); height: 75px; padding: 10px;">
		
		
		
		<div id="on_attendance">
			<!--   Start Profile Links -->
			<nav class="navbar navbar-expand-lg"
				style="background: transparent; color: white !important">
				<ul class="nav navbar-nav">
				   <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/currentUsers"><i class="fa fa-user-circle" aria-hidden="true"></i>Current Users</a></li>
					<c:if test="${not empty subDistrictUserDataViewPermissionAdmin}">
					<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/addUser"><i class="fa fa-user-plus" aria-hidden="true"></i>Add New User</a></li>
					<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/listUser"><i class="fa fa-user-plus" aria-hidden="true"></i>List User</a></li>
					</c:if>
				</ul>
			</nav>
			<!--   End Profile Links -->
		</div>
		
	</div>
</div>
