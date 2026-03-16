<%-- 
    Document   : User Details
    Update      : Preeti Rani
    URL            : /currentUser
     mobile view >> done
--%>

<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="userForm"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/users.js' />"></script>
<script type="text/javascript "
	src="${pageContext.request.contextPath}/staticResources/scripts/sha.js"></script>
<script type="text/javascript">
	function updateUser() {
		var inputs = document.getElementsByTagName('input');
		for (var i = 0; i < inputs.length; i++) {
			if (inputs[i].type == 'checkbox' || inputs[i].type == 'select')
				inputs[i].disabled = false;
		}
		document.getElementById('updateUserForm').submit();
	}
</script>
<div class="desktopDisplay" style="display: none;"><jsp:include
		page="../tiles/userSubMenu.jsp" /></div>


<div id="confModal" class="base-modal" style="display: none;">
	<div id="div"
		class="base-modal-content base-card-8 base-animate-zoom text-center h-25 mt-5">
		<p class="h4 text-center">
			<br>Are you sure about updating your details ?
		</p>
		<br>
		<button class="confBtn btn-sm btn-success" onclick="updateUser();">
			<p class="h5 text-center text-white">OK</p>
		</button>
		<button class="confBtn btn-sm btn-danger ml-2"
			onclick="document.getElementById('confModal').style.display='none'">
			<p class="h5 text-center text-white">Cancel</p>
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
	<div class="row">
		<div class="col-12">
			<p class="h2 text-center text-dark">User Details:</p>
		</div>
	</div>

	<userForm:form action="updateUser" id="updateUserForm" method="post"
		modelAttribute="userForm" class="form-group">


		<div class="row">

			<div class="col-lg-3 col-md-4 col-sm-6">
				<span class="text-danger font-weight-bold">User-Id:</span>
				<userForm:input id="userId" class="form-control" path="userId"
					autocomplete="off" pattern="/^[0-9a-zA-Z]+$/"
					onkeyup="userIdFunction();" required="true" readonly="true" />
				<span id="userIdEmptyError" class="text-danger"
					style="display: none;">UserId can't be null.</span> <span
					id="userIdPatternError" class="text-danger" style="display: none;">Please
					enter only alphabet and numeric value.</span>

			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<span>Password:</span>
				<userForm:input type="password" class="form-control" path="password"
					id="password" onkeyup="passwordFunction();" autocomplete="off"
					required="true" />
				<span id="passwordEmptyError" class="text-danger"
					style="display: none;">Password can't be null.</span> <span
					id="passwordPatternError" class="text-danger"
					style="display: none;">At least 4 Char -[[Number and
					lowercase letter].</span>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<span>Email-Id:</span>
				<userForm:input type="email" class="form-control" path="emailId"
					id="emailId" onkeyup="emailsFunction();" autocomplete="off"
					required="true" />
				<span id="emailEmptyError" class="text-danger"
					style="display: none;">Email can't be null.</span> <span
					id="emailPatternError" class="text-danger" style="display: none;">You
					have entered an invalid email address.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<span>Mobile No:</span>
				<userForm:input class="form-control" path="mobileNo"
					autocomplete="off" id="mobileNo" onkeyup="mobileNoFunction();" />
				<span id="mobileNoEmptyError" class="text-danger"
					style="display: none;">Number can't be null.</span> <span
					id="mobileNoPatternError" class="text-danger"
					style="display: none;">Only numeric value and 10 digits.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<span>First Name:</span>
				<userForm:input class="form-control" path="firstName"
					autocomplete="off" id="firstName" onkeyup="firstNameFunction();" />
				<span id="firstNameEmptyError" class="text-danger"
					style="display: none;">First Name can't be null.</span> <span
					id="firstNamePatternError" class="text-danger"
					style="display: none;">Please enter only alphabet and
					numeric value.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<span>Last Name:</span>
				<userForm:input class="form-control" path="lastName"
					onkeyup="lastNameFunction();" autocomplete="off" id="lastName" />
				<span id="lastNameEmptyError" class="text-danger"
					style="display: none;">Last Name can't be null.</span> <span
					id="lastNamePatternError" class="text-danger"
					style="display: none;">Please enter only alphabet and
					numeric value.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<span>Employee Id:</span>
				<userForm:input class="form-control" path="employeeId"
					readonly="true" onkeyup="employeeIdFunction();" autocomplete="off"
					id="employeeId" placeholder="Employee ID" />
				<span id="employeeIdEmptyError" class="text-danger"
					style="display: none;">Employee-Id can't be null.</span> <span
					id="employeeIdPatternError" class="text-danger"
					style="display: none;">Please enter only alphabet, numeric,
					UnderScore and Dash value.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<span>Office Level:</span>
				<userForm:input path="officeLevel" class="form-control"
					id="officeLevel" readonly="true" />
				<span id="officeLevelEmptyError" class="text-danger"
					style="display: none;">Select Office Level.</span>
			</div>
			<div class="col-lg-3 col-md-4 col-sm-6">
				<span>User Type:</span>
				<userForm:input class="form-control" path="userType" id="userType"
					readonly="true" />
				<span id="userTypeEmptyError" class="text-danger"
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
				<userForm:select class="form-control h-75" path="district"
					id="district" disabled="true" multiple="true">
					<c:forEach items="${allDistricts}" var="district">
						<option value="${district}" selected>${district}</option>
					</c:forEach>
					<c:forEach items="${selectedDistrict}" var="district">
						<option value="${district}" selected>${district}</option>
					</c:forEach>
				</userForm:select>
			</div>
			<div class="col-md-6 col-sm-12">
				<span class="h7 font-weight-bold">Sub Registrar:</span>
				<userForm:select disabled="true" class="form-control h-75"
					path="subDistrict" id="subDistrict" required="true" multiple="true">
					<c:forEach items="${allSubDistrict}" var="subDistrict">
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
				<userForm:checkbox path="upload" id="upload" disabled="true" />
				Upload Records
			</div>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox path="view" id="view" disabled="true" />
				View Records(Retrieve)
			</div>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox value="true" path="update" disabled="true"
					id="update" />
				Update Records
			</div>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox value="true" path="report" id="report"
					disabled="true" />
				Generate Reports
			</div>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox value="true" path="logs" id="logs"
					disabled="true" />
				View Logs
			</div>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox value="true" path="verify" disabled="true"
					id="verify" />
				Verify(Approve,Reject)
			</div>
			<div class="col-lg-2 col-md-3 col-sm-4 col-5">
				<userForm:checkbox value="true" path="registerFile" disabled="true"
					id="registerFile" />
				Register Files
			</div>
		</div>
		<div class="row mt-4">
			<div class="col-12 text-center">
				<input type="button" class="btn btn-success"
					onclick="return validateForm('updateUserForm')"
					value="Update Profile">
			</div>
		</div>

	</userForm:form>


</div>
<!-- container end -->