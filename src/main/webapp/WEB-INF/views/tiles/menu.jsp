<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<div class="main-bar">
	<div class="sidenav">
		<div class="menuMobile text-center mb-2">
			<a href="#" onclick="showSideMenu();"> <i id="menuButton"
				style="font-size: 30px" class="fa fa-times mt-5"></i></a>
		</div>
		<c:if test="${empty userTest}">

			<!-- home menu -->
			<a class="desktopDisplay"
				href="${pageContext.request.contextPath}/home" id="home"> <i
				class="fa fa-home" aria-hidden="true">
					<p>Home</p>
			</i>
			</a>

			<div class="menuMobile">
				<a id="users" class="dropdown-btn"> <i class="fa fa-home"
					aria-hidden="true">
						<p>
							Home<i class="fa fa-caret-down"></i>
						</p>
				</i>
				</a>
				<div class="dropdown-container">
					<a href="${pageContext.request.contextPath}/home"
						style="color: white;"><i class="fa fa-file" aria-hidden="true"></i>Overview</a>
					<c:if test="${not empty registerReturnForm}">
						<a href="${pageContext.request.contextPath}/searchFile"
							style="color: white;"><i class="fa fa-search"
							aria-hidden="true"></i>Search File</a>
						<a href="${pageContext.request.contextPath}/register"
							style="color: white;"><i class="fa fa-pencil"
							aria-hidden="true"></i>Register Form</a>
						<a href="${pageContext.request.contextPath}/returnFiles"
							style="color: white;"><i class="fa fa-pencil"
							aria-hidden="true"></i>Return Form</a>
					</c:if>

					<c:if test="${not empty validationReportView}">
						<a href="${pageContext.request.contextPath}/validationReport"
							style="color: white;"><i class="fa fa-check-square-o"
							aria-hidden="true"></i>Validation Report</a>
					</c:if>
					<c:if test="${not empty missingVolumeView}">
						<a href="${pageContext.request.contextPath}/missingVolume"
							style="color: white;"><i class="fa fa-file-excel-o"
							aria-hidden="true"></i>Missing Volume</a>
					</c:if>


					<c:if test="${not empty upload1}">
						<a href="${pageContext.request.contextPath}/dataEntryCSV"
							style="color: white;"><i class="fa fa-file-excel-o"
							aria-hidden="true"></i>Data Entry Form</a>

					</c:if>
					<c:if test="${not empty testingModule}">


						<a href="${pageContext.request.contextPath}/verifyUserDashboard"
							style="color: white;"><i class="fa fa-file-excel-o"
							aria-hidden="true"></i>Testing Team Module</a>

					</c:if>



					<c:if test="${not empty registerReturnForm}">
						<a href="${pageContext.request.contextPath}/bulkUpdateVolume"
							style="color: white;"><i class="fa fa-cloud-upload "
							aria-hidden="true"></i>Bulk Update Volume </a>

					</c:if>
				</div>
			</div>
			<!-- home menu end -->
			<a class="desktopDisplay"
				href="${pageContext.request.contextPath}/currentUsers" id="users">
				<i class="fa fa-users" aria-hidden="true">
					<p>Users</p>
			</i>
			</a>
			<!-- user menu -->
			<div class="menuMobile">
				<a id="users" class="dropdown-btn"> <i class="fa fa-users"
					aria-hidden="true">
						<p>
							Users<i class="fa fa-caret-down"></i>
						</p>
				</i>
				</a>
				<div class="dropdown-container">
					<a href="${pageContext.request.contextPath}/currentUsers"><i
						class="fa fa-user"></i> Current Users</a>
					<c:if test="${not empty subDistrictUserDataViewPermissionAdmin}">
						<a href="${pageContext.request.contextPath}/addUser"><i
							class="fa fa-user-plus" aria-hidden="true"></i>Add New User</a>

						<a href="${pageContext.request.contextPath}/listUser"><i
							class="fa fa-user-plus" aria-hidden="true"></i>List User</a>
					</c:if>
				</div>
			</div>
			<!-- end user menu -->
		</c:if>
		<c:if test="${not empty bulkUploadView}">
			<a href="${pageContext.request.contextPath}/uploadDashboard"
				id="upload"> <i class="fa fa-upload" aria-hidden="true">
					<p>Upload</p>
			</i>
			</a>
		</c:if>
		<c:if test="${not empty bulkUploadView}">
			<a href="${pageContext.request.contextPath}/uploadBulk"
				id="uploadBulk"> <i class="fa fa-cloud-upload"
				aria-hidden="true">
					<p>
						Bulk <br>Upload
					</p>
			</i>
			</a>
		</c:if>
		<c:if test="${not empty view}">
			<a href="${pageContext.request.contextPath}/retrievalDashboard"
				id="retrieval"> <i class="fa fa-file-image-o" aria-hidden="true">
					<p>Retrieve</p>
			</i>
			</a>
		</c:if>
		<c:choose>
			<c:when test="${not empty upload && not empty verify}">
				<a href="${pageContext.request.contextPath}/verifyDashboard"
					id="verify"> <i class="fa fa-check-square-o" aria-hidden="true">
						<p>Verify</p>
				</i>
				</a>
			</c:when>
			<c:otherwise>
				<c:if test="${not empty verify}">
					<a href="${pageContext.request.contextPath}/verifyDashboard"
						id="verify"> <i class="fa fa-check-square-o"
						aria-hidden="true">
							<p>Verify</p>
					</i>
					</a>
				</c:if>
				<c:if test="${not empty upload}">
					<a href="${pageContext.request.contextPath}/verifyDashboard"
						id="verify"> <i class="fa fa-check-square-o"
						aria-hidden="true">
							<p>Files</p>
					</i>
					</a>
				</c:if>
			</c:otherwise>
		</c:choose>
		
		
		<c:if test="${not empty check || uId eq 'root'}">
					<a href="${pageContext.request.contextPath}/MismatchEntry"
						id="verify"> <i class="fa fa-search-plus"
						aria-hidden="true">
							<p>Check</p>
					</i>
					</a>
		</c:if>

		<c:if test="${not empty track}">
			<a href="${pageContext.request.contextPath}/logs" id="logs"><i
				class="fa fa-database" aria-hidden="true">
					<p>Logs</p>
			</i></a>
		</c:if>
		<a href="${pageContext.request.contextPath}/logout"> <i
			class="fa fa-sign-out" style="color: darkred;" aria-hidden="true">
				<p>Logout</p>
		</i>
		</a>
	</div>
</div>

<style>
p {
	text-decoration: underline !important;
}

.sidenav {
	background-image: linear-gradient(to bottom, #66bfff 0%, #61c2ff 25%, #61c2ff 51%, #66bfff
		71%, #458aff 100%);
	height: 100%;
	position: fixed;
	background-color: #387403;
	z-index: 1;
	top: 0;
	left: 0;
	overflow-x: hidden;
	padding-top: 10px;
	overflow-y: hidden;
}

.sidenav a {
	padding: 0px 18px 0px 25px;
	text-decoration: none;
	font-size: 25px;
	color: #818181;
	display: block;
}

.sidenav a:hover {
	color: #f1f1f1 !important;
}

.sidenav i {
	font-size: 30px;
	color: whitesmoke;
	text-align: center;
	margin: 2px auto;
}

.sidenav p {
	font-size: 18px;
	color: whitesmoke;
	line-height: 28px;
	text-align: center;
}

.main {
	margin-left: 160px; /* Same as the width of the sidenav */
	font-size: 28px; /* Increased text to enable scrolling */
	padding: 0px 10px;
}

.sidenav a {
	font-size: 17px;
}

@media screen and (max-height: 450px) {
	.sidenav {
		padding-top: 0px;
	}
	.sidenav a {
		font-size: 15px;
	}
}

.dropdown-container {
	display: none;
	background: #191a1a;
	color: white;
}
</style>
<script>
	/* Loop through all dropdown buttons to toggle between hiding and showing its dropdown content - This allows the user to have multiple dropdowns without any conflict */
	var dropdown = document.getElementsByClassName("dropdown-btn");
	var i;

	for (i = 0; i < dropdown.length; i++) {
		dropdown[i].addEventListener("click", function() {
			this.classList.toggle("active");
			var dropdownContent = this.nextElementSibling;
			if (dropdownContent.style.display === "block") {
				dropdownContent.style.display = "none";
			} else {
				dropdownContent.style.display = "block";
			}
		});
	}
</script>