<%-- 
   Document   : Users
   Author     : Preeti Rani
   URL        : /listUser, /addUser
      mobile view >> done
   --%>
<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="userForm"%>
<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="locationForm"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script type="text/javascript "
	src="${pageContext.request.contextPath}/staticResources/scripts/sha.js"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/users.js'/>"></script>

<script type="text/javascript">
	var request;

	function addUser() {
		var userId = document.getElementById('userId').value;
		var password = document.getElementById('password').value;
		var employeeId = document.getElementById('employeeId').value;
		var emailId = document.getElementById('emailId').value;
		var mobileNo = document.getElementById('mobileNo').value;
		var firstName = document.getElementById('firstName').value;
		var lastName = document.getElementById('lastName').value;
		var userType = document.getElementById('userType').value;
		var userLocation = document.getElementById('userLocation').value;
		if (userLocation == '' || userId == '' || password == ''
				|| employeeId == '' || emailId == '' || mobileNo == ''
				|| firstName == '' || lastName == '' || userType == 'Select')
			setContent('All Parameters are mandatory!');
		else {
			mscConfirm("Confirm these details before proceeding?", function() {
				document.getElementById('addUserForm').submit();
			});
		}
	}

	function addLocation() {
		document.getElementById("myCommentModal").style.display = "block";
	}

	function myCommentModelClose() {
		document.getElementById("myCommentModal").style.display = "none";
	}

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}
	function enableDropdown() {
		//disable validation error
		var e = document.getElementById("userType");
		if (e.selectedIndex == 0) {
			document.getElementById("userTypeEmptyError").style.display = 'block';
			return false;
		} else {
			document.getElementById("userTypeEmptyError").style.display = 'none';
		}
		if (document.getElementById('userType').value == "Administrator") {
			document.getElementById("upload1").checked = true;
			document.getElementById("upload1").disabled = true;
			document.getElementById("view").checked = true;
			document.getElementById("view").disabled = true;
			document.getElementById("update").checked = true;
			document.getElementById("update").disabled = true;
			document.getElementById("report").checked = true;
			document.getElementById("report").disabled = true;
			document.getElementById("logs1").checked = true;
			document.getElementById("logs1").disabled = true;
			document.getElementById("verify1").checked = true;
			document.getElementById("verify1").disabled = true;
			document.getElementById("registerFile").checked = true;
			document.getElementById("registerFile").disabled = true;
		} else {
			document.getElementById("upload1").checked = false;
			document.getElementById("upload1").disabled = false;
			document.getElementById("view").checked = false;
			document.getElementById("view").disabled = false;
			document.getElementById("update").checked = false;
			document.getElementById("update").disabled = false;
			document.getElementById("report").checked = false;
			document.getElementById("report").disabled = false;
			document.getElementById("logs1").checked = false;
			document.getElementById("logs1").disabled = false;
			document.getElementById("verify1").checked = false;
			document.getElementById("verify1").disabled = false;
			document.getElementById("registerFile").checked = false;
			document.getElementById("registerFile").disabled = false;
		}
	}
	function selectDistrictDropdown() {
		var userId = $('#userId').val();
		if (userId == '') {
			setContent("UserId can't be null.");
			return;
		}
		userId=userId.replace("sruser","");
        userId=userId.replace("DistrictAdmin","");
		
        var currentUserId=document.getElementById('uId').value
        if(currentUserId!='root')
            {
        $("#userId").prop("readonly", true);
            }
		
		var officeLevel = document.getElementById('officeLevel').value;
		if (officeLevel == 'Deputy Registrar Office') {
			if (!userId.includes('sruser')) {
				$('#userId').val(userId + 'sruser');
			}
			setContent('Please Verify USER ID, Some Key Word Added.');
		}

		if (officeLevel == 'District Registrar Office') {
			if (!userId.includes('DistrictAdmin')) {
				$('#userId').val(userId + 'DistrictAdmin');
			}
			setContent('Please Verify USER ID, Some Key Word Added.');
		}

		//disable validation error
		var e = document.getElementById("officeLevel");
		if (e.selectedIndex == 0) {
			document.getElementById("officeLevelEmptyError").style.display = 'block';
			return false;
		} else {
			document.getElementById("officeLevelEmptyError").style.display = 'none';
		}

		var select = document.getElementById("district");
		var length = select.options.length;
		for (i = length - 1; i >= 0; i--) {
			select.options[i] = null;
		}

		var url = "getHelpForAddUser?help=getDistrict&key=district&officeLevel="
				+ officeLevel + "&value=";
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
			request.onreadystatechange = setDistrict;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
			alert(e);
		}
	}

	function setDistrict() {
		var districtMenu = document.getElementById("district");
		var options;
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			districtMenu.innerHTML = options;
			if (document.getElementById("officeLevel").value == 'Headquarters / Head Office'
					&& document.getElementById('userType').value != 'Select') {
				for (var i = 0; i < districtMenu.options.length; i++) {
					districtMenu.options[i].selected = true;
					districtMenu.options[i].disabled = true;
				}
				selectSubDistrictDropdown();
			}
			if (document.getElementById("officeLevel").value == 'District Registrar Office'
					&& document.getElementById('userType').value != 'Select') {
				for (var i = 0; i < districtMenu.options.length; i++) {
					districtMenu.options[i] = true;
				}
			}
		}
	}

	function selectSubDistrictDropdown() {
		var district = document.getElementById('district');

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
		var subDistrictMenu = document.getElementById("subDistrict");
		var options;
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			subDistrictMenu.innerHTML = options;
			if (document.getElementById("officeLevel").value == 'Headquarters / Head Office'
					&& document.getElementById('userType').value != 'Select') {
				for (var i = 0; i < subDistrictMenu.options.length; i++) {
					subDistrictMenu.options[i].selected = true;
					subDistrictMenu.options[i].disabled = true;
				}
			}
			if (document.getElementById("officeLevel").value == 'District Registrar Office'
					&& document.getElementById('userType').value != 'Select') {
				for (var i = 0; i < subDistrictMenu.options.length; i++) {
					subDistrictMenu.options[i].selected = true;
					subDistrictMenu.options[i].disabled = true;
				}
			}
			if (document.getElementById("officeLevel").value == 'Deputy Registrar Office'
					&& document.getElementById('userType').value != 'Select') {
				for (var i = 0; i < subDistrictMenu.options.length; i++) {
					subDistrictMenu.options[i];
				}
			}

		}
	}
</script>
<div class="desktopDisplay" style="display: none;"><jsp:include
		page="../tiles/userSubMenu.jsp" /></div>


<div id="authModal" class="modal text-center mt-3">
	<div class="w-50 bg-success" style="margin-left: 25%;">
		<div class="modal-content bg-success">
			<div class="modal-header">
				<span class="close text-white" style="cursor: pointer;"
					onclick="document.getElementById('authModal').style.display='none'">&times;</span>
			</div>
			<div class="modal-body pt-3">
				<p class="h3 text-center text-white" id="authContentPara"></p>
			</div>
		</div>
	</div>
</div>

<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content w-50 h-25" style="margin-left: 27%">
			<div class="base-container text-center">
				<br>
				<p class="h4 text-center">${msg}</p>
				<button class="confBtn btn btn-success"
					onclick="document.getElementById('myModal').style.display='none'">
					<p class="h5 text-center text-white">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>

<div id="confModal" class="base-modal"
	style="display: none; margin: 0px; padding: 0px;">
	<div id="div" class="base-modal-content base-card-8 base-animate-zoom"
		style="margin-top: 10%; margin-left: 35%; float: left; width: 30%; height: 22%;">
		<p class="h4" style="font-family: cambria; text-align: center;">
			<br>Are you sure you want to add this user ?
		</p>
		<br>
		<button class="confBtn"
			onclick="document.getElementById('addUserForm').submit();"
			style="margin-left: 29%; background-color: green;">
			<p class="h5" style="text-align: center; color: white;">OK</p>
		</button>
		<button class="confBtn"
			onclick="document.getElementById('confModal').style.display='none'"
			style="margin-left: 5%; background-color: red;">
			<p class="h5" style="text-align: center;color: white;">Cancel</p>
		</button>
	</div>
</div>


<div class="container form-style-8">
	<div class="row">
		<div class="col-12">
			<p class="text-center h3">Add New User</p>
		</div>
	</div>


	<userForm:form action="saveUser" id="addUserForm" method="post"
		modelAttribute="userForm" class="form-group">
		<div class="row">
			<div class="col-lg-3 col-md-4 col-6">
			
			   <input type="hidden" name="uId" id="uId" value="${uId }">
			
				<span>User-Id:</span>
				<userForm:input id="userId" class="form-control" path="userId"
					autocomplete="off" pattern="/^[0-9a-zA-Z]+$/"
					onkeyup="userIdFunction();" required="true" />
				<span id="userIdEmptyError" class="text-danger"
					style="display: none;">UserId can't be null.</span><span
					id="userIdPatternError" class="text-danger " style="display: none;">Please
					enter only alphabet and numeric value.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<span>Password:</span>
				<userForm:input type="password" class="form-control" path="password"
					id="password" onkeyup="passwordFunction();" autocomplete="off"
					required="true" />
				<span id="passwordEmptyError" class="text-danger"
					style="display: none;">Password can't be null.</span> <span
					id="passwordPatternError" class="text-danger "
					style="display: none;">At least 3-12 Characters-[Number and
					lowercase letter].</span>
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<span>Email-Id:</span>
				<userForm:input type="email" class="form-control" path="emailId"
					id="emailId" onkeyup="emailsFunction();" autocomplete="off"
					required="true" />
				<span id="emailEmptyError" class="text-danger"
					style="display: none;">Email can't be null.</span> <span
					id="emailPatternError" class="text-danger " style="display: none;">Please
					enter only email address.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<span>Mobile No:</span>
				<userForm:input class="form-control" path="mobileNo"
					autocomplete="off" id="mobileNo" onkeyup="mobileNoFunction();"
					required="true" />
				<span id="mobileNoEmptyError" class="text-danger"
					style="display: none;">Number can't be null.</span> <span
					id="mobileNoPatternError" class="text-danger "
					style="display: none;">Only numeric value and 10 digits.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<span>First Name:</span>
				<userForm:input class="form-control" path="firstName"
					autocomplete="off" id="firstName" onkeyup="firstNameFunction();"
					required="true" />
				<span id="firstNameEmptyError" class="text-danger"
					style="display: none;">First Name can't be null.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<span>Last Name:</span>
				<userForm:input class="form-control" path="lastName"
					onkeyup="lastNameFunction();" autocomplete="off" id="lastName"
					required="true" />
				<span id="lastNameEmptyError" class="text-danger"
					style="display: none;">Last Name can't be null.</span> <span
					id="lastNamePatternError" class="text-danger "
					style="display: none;">Please enter only alphabet and
					numeric value.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<span>Employee Id:</span>
				<userForm:input class="form-control" path="employeeId"
					onkeyup="employeeIdFunction();" autocomplete="off" id="employeeId"
					required="true" />
				<span id="employeeIdEmptyError" class="text-danger"
					style="display: none;">Employee-Id can't be null.</span> <span
					id="employeeIdPatternError" class="text-danger "
					style="display: none;">Please enter only numeric,
					UnderScore, Dash value.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<span>Office Level:</span>
				<userForm:select class="form-control" path="officeLevel"
					onchange="selectDistrictDropdown();" id="officeLevel"
					required="true">
					<userForm:option class="form-control" value="Select Office Level" />
					<c:if test="${not empty headOfficePermissionAdmin}">
						<userForm:option class="form-control"
							value="Headquarters / Head Office" />
						<userForm:option class="form-control"
							value="District Registrar Office" />
						<userForm:option class="form-control"
							value="Deputy Registrar Office" />
					</c:if>
					<c:if test="${not empty districtRegistrarOfficePermissionAdmin}">
						<userForm:option class="form-control"
							value="District Registrar Office" />
							<userForm:option class="form-control"
							value="Deputy Registrar Office" />
					</c:if>
					<c:if test="${not empty deputyRegistrarOfficePermissionAdmin}">
						<userForm:option class="form-control"
							value="Deputy Registrar Office" />
					</c:if>

				</userForm:select>
				<span id="officeLevelEmptyError" class="text-danger"
					style="display: none;">Select Office Level.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<span>User Type:</span>
				<userForm:select class="form-control" path="userType"
					onchange="enableDropdown();" id="userType" required="true">
					<userForm:option class="form-control" value="Select User Privilege" />
					<c:if test="${uId eq 'root'}">
					 <userForm:option class="form-control" value="Administrator" />
					</c:if>
					<userForm:option class="form-control" value="User" />

				</userForm:select>
				<span id="userTypeEmptyError" class="text-danger"
					style="display: none;">Select User Type.</span>
			</div>
		</div>
		<div class="row mt-2">
			<div class="col-12">
				<p class="h4 mt-2 text-center font-weight-bold">Select:</p>
			</div>
		</div>
		<div class="row">
			<div class="col-md-6 col-sm-12 mt-2">
				<span class="h7 font-weight-bold">Select District:</span>
				<userForm:select class="form-control h-75" path="district"
					onchange="selectSubDistrictDropdown();" id="district"
					required="true" multiple="true">
					<userForm:options items="${allDistricts}" />
				</userForm:select>
				<span id="districtTypeValidate" class="text-danger"
					style="display: none;">Select District.</span>
			</div>
			<div class="col-md-6 col-sm-12 mt-2">
				<span class="h7 font-weight-bold">Select Sub-Registrar:</span>
				<userForm:select class="form-control h-75" path="subDistrict"
					id="subDistrict" required="true" multiple="true">
					<userForm:options items="${allSubDistrict}" />
				</userForm:select>
			</div>
		</div>

		<div class="row">
			<div class="col-12 float-right mt-3">
				<span class="h7 font-weight-bold">Select Permissions: </span>
			</div>
		</div>

		<div class="row">
			<div class="col-lg-2 col-md-12"></div>
			<c:if test="${uId eq 'root' }">
            <div class="col-lg-2 col-md-3 col-sm-4 col-5">
                <userForm:checkbox  name="checkbox" value="false" path="upload"
                    id="upload1" />
                Upload Records
            </div>
            </c:if>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox name="checkbox" value="true" path="view"
					id="view" />
				View Records(Retrieve)
			</div>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox name="checkbox" value="true" path="update"
					id="update" />
				Update Records
			</div>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox name="checkbox" value="true" path="report"
					id="report" />
				Generate Reports
			</div>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox name="checkbox" value="true" path="logs"
					id="logs1" />
				View Logs
			</div>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox name="checkbox" value="true" path="verify"
					id="verify1" />
				Verify(Approve,Reject)
			</div>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox value="true" path="registerFile"
					id="registerFile" />
				Register Files
			</div>
		</div>

		<div class="row">
			<div class="col-12 text-center">
				<input type="button" class="btn btn-info"
					onclick="validateForm('addUserForm')" value="Add User">
			</div>
		</div>


	</userForm:form>

	<!-- ================================================================================================ -->
</div>
<!-- end container -->


<style>

/* The Modal (background) */
#myCommentModal {
	display: none; /* Hidden by default */
	position: fixed; /* Stay in place */
	z-index: 1; /* Sit on top */
	padding-top: 100px; /* Location of the box */
	left: 0;
	top: 0;
	width: 100%; /* Full width */
	height: 100%; /* Full height */
	overflow: auto; /* Enable scroll if needed */
	background-color: rgb(0, 0, 0); /* Fallback color */
	background-color: rgba(0, 0, 0, 0.4); /* Black w/ opacity */
}

/* The Close Button */
.close {
	color: black;
	float: right;
	font-size: 28px;
	font-weight: bold;
}

.close:hover, .close:focus {
	color: #000;
	text-decoration: none;
	cursor: pointer;
}
</style>