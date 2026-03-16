<%-- 
    Document   : User Details
    Created on : 02 Mar, 2021, 05:00:32 PM
    URL        : /listUser, /userDetails
   Author      : Preeti Rani
     mobile view >> done
--%>

<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="userForm"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<script type="text/javascript"
	src="${pageContext.request.contextPath}/staticResources/scripts/sha.js"></script>

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/users.js' />"></script>
<script>
	function updateUser() {
		//Disabled To enabled
		var inputs = document.getElementsByTagName('input');
		for (var i = 0; i < inputs.length; i++) {
			if (inputs[i].type == 'checkbox' || inputs[i].type == 'select')
				inputs[i].disabled = false;
		}
		var isMulti = document.getElementById('district').multiple; // true/false
		if (isMulti) {
			var districtMenu = document.getElementById("district");
			for (var i = 0; i < districtMenu.options.length; i++) {
				districtMenu.options[i].disabled = false;
			}
		}
		var isMulti = document.getElementById('subDistrict').multiple; // true/false
		if (isMulti) {
			var subDistrictMenu = document.getElementById("subDistrict");
			for (var i = 0; i < subDistrictMenu.options.length; i++) {
				subDistrictMenu.options[i].disabled = false;
			}
		}
		document.getElementById('updateUserForm').submit();

	}

	function removeUser() {
		window.location = "removeUser?userId="
				+ document.getElementById('userId').value;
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

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}

	function selectDistrictDropdown() {
		var officeLevel = document.getElementById('officeLevel').value;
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

	function selectSubDistrictDropdown1() {
		var district = document.getElementById('allDistrict');

		var url = "getHelpByLevel?help=getSubDistrict&key=subDistrict&list=yes&value=";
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
			request.onreadystatechange = setSubDistrict1;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
			alert(e);
		}
	}
	function setSubDistrict1() {
		var subDistrictMenu = document.getElementById("allSubDistrict");
		var options;
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			subDistrictMenu.innerHTML = options;

			for (var i = 0; i < subDistrictMenu.options.length; i++)
				subDistrictMenu.options[i].selected = true;

		}
	}

	function selectUserDropdown1() {
		var subDistrict = document.getElementById('allSubDistrict');

		var url = "getHelpByLevel?help=getUser&key=user&list=yes&value=";
		for (var i = 0; i < subDistrict.length; i++) {
			if (subDistrict.options[i].selected) {
				url = url + subDistrict.options[i].value + ",";
			}
		}
		if (window.XMLHttpRequest) {
			request = new XMLHttpRequest();
		} else if (window.ActiveXObject)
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
</script>


<div class="desktopDisplay" style="display: none;"><jsp:include
		page="../tiles/userSubMenu.jsp" /></div>



<div id="authModal" class="modal text-center mt-3">
	<div class="w-50 bg-success" style="margin-left: 27%;">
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


<div id="confModal" class="base-modal" style="display: none;">
	<div id="div"
		class="base-modal-content base-card-8 base-animate-zoom text-center h-25">
		<p class="h4">
			<br>Are you sure about updating your details ?
		</p>
		<br>
		<button class="confBtn btn btn-success" onclick="updateUser();">
			<p class="h5 text-white text-center">OK</p>
		</button>
		<button class="confBtn btn btn-danger ml-2"
			onclick="document.getElementById('confModal').style.display='none'">
			<p class="h5 text-center text-white">Cancel</p>
		</button>
	</div>
</div>

<div id="confModal2" class="base-modal" style="display: none;">
	<div id="div"
		class="base-modal-content base-card-8 base-animate-zoom text-center h-25">
		<p class="h4 text-center">
			<br>Are you sure, you want to remove this user ?
		</p>
		<br>
		<button class="btn btn-success" onclick="removeUser();">
			<p class="h5 text-center text-white">Yes</p>
		</button>
		<button class="btn btn-danger ml-2"
			onclick="document.getElementById('confModal2').style.display='none'">
			<p class="h5 text-center text-white">No</p>
		</button>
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


<div class="container form-style-8">
	<c:if test="${not empty subDistrictUserDataViewPermissionAdmin}">
		<div class="row">
			<div class="col-12">
				<p class="h5 text-center font-weight-bold">Current User:${uId}</p>
			</div>
		</div>

		<form action="${pageContext.request.contextPath}/userDetails"
			method="post" class="form-group">
			<div class="row">
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="districts" class="font-wieght-bold">District:</label> <select
						class="form-control" id="allDistrict" name="allDistrict"
						onchange="selectSubDistrictDropdown1();" required>
						<option class="form-control" value="Select">Select</option>
						<c:forEach items="${allDistricts}" var="district">

							<option class="form-control" value="${district}">${district}</option>
						</c:forEach>
					</select>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="subDistrict" class="font-wieght-bold">Sub-Registrar:</label>
					<select class="form-control" id="allSubDistrict"
						name="allSubDistrict" onmousedown="selectUserDropdown1();"
						onchange="selectUserDropdown1();" required>
						<option class="form-control" value="Select">Select</option>
					</select>
				</div>
				<div class="col-lg-3 col-md-4 col-sm-6">
					<label for="fileNo" class="font-wieght-bold">Select
						User-Id:</label> <select class="form-control" id="userName" name="userId"
						required>
						<option class="form-control" value="Select">Select</option>
					</select>
				</div>
			</div>
			<div class="row mt-3">
				<div class="col-12 text-center">
					<input class="btn btn-info" type="submit" value="View">
				</div>
			</div>
		</form>
	</c:if>
</div>
<!-- container end -->

<div class="container form-style-8">
	<c:if test="${not empty userForm}">
		<div class="row">
			<div class="col-6">
				<p class="h3 float-right font-weight-bold">User Details:</p>

			</div>
			<div class="col-6">
				<input class="btn btn-success float-right" type="button"
					onclick="document.getElementById('confModal2').style.display='block'"
					value="Remove">
			</div>
		</div>

		<userForm:form action="updateUser" id="updateUserForm" method="post"
			modelAttribute="userForm" class="form-group">

			<div class="row">
				<div class="col-lg-3 col-md-4 col-6">
					<span class="text-danger font-weight-bold">User-Id:</span>
					<userForm:input id="userId" class="form-control" path="userId"
						autocomplete="off" pattern="/^[0-9a-zA-Z]+$/"
						onkeyup="userIdFunction();" required="true" readonly="true" />
					<span id="userIdEmptyError" class="text-danger"
						style="display: none;">UserId can't be null.</span> <span
						id="userIdPatternError" class="text-danger "
						style="display: none;">Please enter only alphabet and
						numeric value.</span>
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<span>Password:</span>
					<userForm:input type="password" class="form-control"
						path="password" id="password" onkeyup="passwordFunction();"
						autocomplete="off" required="true" />
					<span id="passwordEmptyError" class="text-danger"
						style="display: none;">Password can't be null.</span> <span
						id="passwordPatternError" class="text-danger"
						style="display: none;">At least 4 Char -[[Number and
						lowercase letter].</span>
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<span>Email-Id:</span>
					<userForm:input type="email" class="form-control" path="emailId"
						id="emailId" onkeyup="emailsFunction();" autocomplete="off"
						required="true" />
					<span id="emailEmptyError" class="text-danger"
						style="display: none;">Email can't be null.</span> <span
						id="emailPatternError" class="text-danger" style="display: none;">You
						have entered an invalid email address.</span>
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<span>Mobile No:</span>
					<userForm:input class="form-control" path="mobileNo"
						autocomplete="off" id="mobileNo" onkeyup="mobileNoFunction();" />
					<span id="mobileNoEmptyError" class="text-danger"
						style="display: none;">Number can't be null.</span> <span
						id="mobileNoPatternError" class="text-danger "
						style="display: none;">Only numeric value and 10 digits.</span>
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<span>First Name:</span>
					<userForm:input class="form-control" path="firstName"
						autocomplete="off" id="firstName" onkeyup="firstNameFunction();" />
					<span id="firstNameEmptyError" class="text-danger "
						style="display: none;">First Name can't be null.</span> <span
						id="firstNamePatternError" class="text-danger "
						style="display: none;">Please enter only alphabet and
						numeric value.</span>
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<span>Last Name:</span>
					<userForm:input class="form-control" path="lastName"
						onkeyup="lastNameFunction();" autocomplete="off" id="lastName" />
					<span id="lastNameEmptyError" class="text-danger "
						style="display: none;">Last Name can't be null.</span> <span
						id="lastNamePatternError" class="text-danger "
						style="display: none;">Please enter only alphabet and
						numeric value.</span>
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<span>Employee Id:</span>
					<userForm:input class="form-control" path="employeeId"
						readonly="true" onkeyup="employeeIdFunction();" autocomplete="off"
						id="employeeId" placeholder="Employee ID" />
					<span id="employeeIdEmptyError" class="text-danger "
						style="display: none;">Employee-Id can't be null.</span> <span
						id="employeeIdPatternError" class="text-danger "
						style="display: none;">Please enter only alphabet, numeric,
						UnderScore and Dash value.</span>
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
						</c:if>
						<c:if test="${not empty deputyRegistrarOfficePermissionAdmin}">
							<userForm:option class="form-control"
								value="Deputy Registrar Office" />
						</c:if>
					</userForm:select>
					<span id="officeLevelEmptyError" style="color: red; display: none;">Select
						Office Level.</span>
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<span>User Type:</span>
					<userForm:select class="form-control" path="userType"
						onchange="enableDropdown();" id="userType" required="true">
						<userForm:option class="form-control" value="Select User Type" />
						<userForm:option class="form-control" value="Administrator" />
						<userForm:option class="form-control" value="User" />
					</userForm:select>
					<span id="userTypeEmptyError" class="text-danger "
						style="display: none;"> User Type.</span>
				</div>
			</div>
			<div class="row">
				<div class="col-12">
					<p class="h4 mt-2 text-center font-weight-bold">Select:</p>
				</div>
			</div>
			<div class="row">
				<div class="col-md-6 col-sm-12">
					<span class="h7 font-weight-bold">District:</span>
					<userForm:select onchange="selectSubDistrictDropdown();"
						class="form-control h-75" path="district" id="district"
						required="true" multiple="true">

						<c:forEach items="${allDistricts}" var="district">
							<option value="${district}"
								${selectedDistrict.contains(district)?'selected':''}>${district}</option>
						</c:forEach>

						<%-- <c:forEach items="${selectedDistrict}" var="district">
							<option value="${district}" selected>${district}</option>
						</c:forEach> --%>
						<%-- <c:forEach items="${unSelectedDistrict}" var="district">
							<option value="${district}">${district}</option>
						</c:forEach> --%>
					</userForm:select>
				</div>
				<div class="col-md-6 col-sm-12">
					<span class="h7 font-weight-bold">Sub-Registrar:</span>
					<userForm:select class="form-control h-75" path="subDistrict"
						id="subDistrict" required="true" multiple="true">
						<c:forEach items="${selectedSubDistrict}" var="subDistrict">
							<option value="${subDistrict}" selected>${subDistrict}</option>
						</c:forEach>

					</userForm:select>
				</div>
			</div>
			<div class="row">
				<div class="col-12 float-right mt-3">
					<span class="h7 font-weight-bold">Select Permissions:<userForm:hidden
							path="sno" />
					</span>
				</div>
			</div>

			<div class="row">
				<div class="col-lg-2 col-md-12"></div>
				<div class="col-lg-2 col-md-3 col-sm-4 col-5">
					<userForm:checkbox path="upload" id="upload1" />
					Upload Records
				</div>
				<div class="col-lg-2 col-md-3 col-sm-4 col-5">
					<userForm:checkbox path="view" id="view" />
					View Records(Retrieve)
				</div>
				<div class="col-lg-2 col-md-3 col-sm-4 col-5">
					<userForm:checkbox value="true" path="update" id="update" />
					Update Records
				</div>
				<div class="col-lg-2 col-md-3 col-sm-4 col-5">
					<userForm:checkbox value="true" path="report" id="report" />
					Generate Reports
				</div>
				<div class="col-lg-2 col-md-3 col-sm-4 col-5">
					<userForm:checkbox value="true" path="logs" id="logs1" />
					View Logs
				</div>
				<div class="col-lg-2 col-md-3 col-sm-4 col-5">
					<userForm:checkbox value="true" path="verify" id="verify1" />
					Verify(Approve,Reject)
				</div>
				<div class="col-lg-2 col-md-3 col-sm-4 col-5">
					<userForm:checkbox value="true" path="registerFile"
						id="registerFile" />
					Register File
				</div>
				<div
					class="col-lg-2 col-md-3 col-sm-4 col-5 font-weight-bold text-danger">
					<userForm:checkbox value="true" path="disable" />
					Disable
				</div>
			</div>
			<div class="row">
				<div class="col-12 text-center">
					<input type="button" class="btn btn-success"
						onclick="return validateForm('updateUserForm')"
						value="Update Profile">
				</div>
			</div>
		</userForm:form>

	</c:if>
</div>
<!-- container end -->
