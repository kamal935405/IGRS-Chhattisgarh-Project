<%-- 
   Document   : Add Users
   Author     : Preeti Rani
      URL            :  /addUser
   --%>
<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="VerifyUserForm"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script
	src="https://ajax.googleapis.com/ajax/libs/jquery/3.5.1/jquery.min.js"></script>
<script type="text/javascript "
	src="${pageContext.request.contextPath}/staticResources/scripts/sha.js"></script>
<script>
	$(document).ready(function() {
		$.noConflict();
		var table = $('#userTable').DataTable();
	});
</script>
<style>
table input[type=text], [type=password] {
	width: 285px;
	height: 35px;
	border-radius: 5px;
	padding-left: 10px;
}

td {
	padding-left: 2% !important;
	padding-right: 2% !important;
}
</style>
<script type="text/javascript">
	var request;


	function updateVerifyUser(sno,district1){
		
		 document.getElementById('district').value=district1;
		 selectSubDistrictDropdown();

		$.ajax({
			type : 'GET',
			url : 'updateVerifyData',
			processData : false,
			contentType : 'application/json',
			data : "sno=" + sno,
			success : function(res) {
				
				 /* document.getElementById('sno').value=res.sno;  */

				 document.getElementById('userId').value=res.userId;
				 document.getElementById('password').value=res.password;
				 document.getElementById('emailId').value=res.emailId;
				 document.getElementById('mobileNo').value=res.mobileNo;
				 document.getElementById('firstName').value=res.firstName;
				 document.getElementById('lastName').value=res.lastName;
				 document.getElementById('userType').value=res.userType;
				 document.getElementById('incorrectDataEntry').checked=res.incorrectData;
				 document.getElementById('isVendor').checked=res.isVendor;
				
				 document.getElementById('userId').readOnly = true;
				var s=document.getElementById('subDistrict').value;

				var options = document.getElementById('subDistrict').options;
				var userSubDistric=res.subDistrict;
				
				for(var i=0; i<userSubDistric.length; i++)
					{
					if(!userSubDistric[i].includes("(")){
						userSubDistric[i]=userSubDistric[i]+'('+district1+')';
					}
					}
				
				for (let i = 0; i < options.length; i++) { 
				
					 if(userSubDistric.indexOf(options[i].value)>-1){
						  options[i].selected = true;
						  }
				}
				document.getElementById("normalAddButton").style.display = "none";
				document.getElementById("updateVerifyUserdetail").style.display = 'block';
				
			},
			error : function(error) {
				alert("error" + error);
			
			}
		});

		}


	function setSelectedIndex(s, v) {

	    for ( var i = 0; i < s.options.length; i++ ) {
	        if ( s.options[i].value == v ) {
	            s.options[i].selected = true;
	            return;
	        }
	    }
	}

	function addUser() {
		var userId = document.getElementById('userId').value;
		var password = document.getElementById('password').value;
		var emailId = document.getElementById('emailId').value;
		var mobileNo = document.getElementById('mobileNo').value;
		var firstName = document.getElementById('firstName').value;
		var lastName = document.getElementById('lastName').value;
		var userType = document.getElementById('userType').value;
		if (userId == '' || password == '' || emailId == '' || mobileNo == ''
				|| firstName == '' || lastName == '' || userType == 'Select')
			setContent('All Parameters are mandatory!');
		else {

			var password = document.getElementById('password');
			var hashObj = new jsSHA("SHA-512", "TEXT", {
				numRounds : 1
			});
			hashObj.update(password.value);
			var hash = hashObj.getHash("HEX");
			password.value = hash;

			document.getElementById('addVerifyUserForm').submit();
		}
	}

	function myCommentModelClose() {
		document.getElementById("myCommentModal").style.display = "none";
	}

	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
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
		
		//clear lots
		$('#lots').empty();
		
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
			request.open("GET", url, false);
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

	function deleteUser() {
		alert("inside delete user function");
	}

	function updateVerifyU() {

		 /* var sno = document.getElementById("sno").value */

		var userId = document.forms["addVerifyUserForm"]["userId"].value;
		var password = document.forms["addVerifyUserForm"]["password"].value;

		var emailId = document.forms["addVerifyUserForm"]["emailId"].value;
		var mobileNo = document.forms["addVerifyUserForm"]["mobileNo"].value;
		var firstName = document.forms["addVerifyUserForm"]["firstName"].value;
		var lastName = document.forms["addVerifyUserForm"]["lastName"].value;
		var userType = document.forms["addVerifyUserForm"]["userType"].value;
		//var district = document.forms["addVerifyUserForm"]["district"].value;
		//var subDistrict = document.forms["addVerifyUserForm"]["subDistrict"].value;

		var district =getSelectValues($('#district')[0]);
		var subDistrict =getSelectValues($('#subDistrict')[0]);

		
		//var district=$("select#district option:checked" ).val() || [];
		//var subDistrict=$("select#subDistrict option:checked" ).val();

		var officeLevel = document.forms["addVerifyUserForm"]["officeLevel"].value;
	    var incorrect= document.forms["addVerifyUserForm"]["incorrectDataEntry"].checked;
	    var isVendor=$('#isVendor').is(':checked');
	    
		if(password.length >=20){
			var password=password;

			}
		else{
		var password = document.getElementById('password');
		var hashObj = new jsSHA("SHA-512", "TEXT", {
			numRounds : 1
		});
		hashObj.update(password.value);
		var hash = hashObj.getHash("HEX");
		password.value = hash;
		var password = password.value ;
		}

		if (district == "" || subDistrict == "" || userId == '' || password == '' || emailId == '' 
			|| mobileNo == '' || firstName == '' || lastName == '' || userType == ''  || officeLevel == ''
	
		) {
			setContent('Empty Parameters!');
			
		}
		else {
			var updateData = {
					 /* "sno": sno,  */
				"district": district,
				 "subDistrict":subDistrict,  
				"userId": userId,
				"incorrectData": incorrect ,
				"isVendor":isVendor,
				"password": password,
				"emailId": emailId,
				"mobileNo": mobileNo,
				"firstName": firstName,
				"lastName": lastName,
				"userType": userType,
				"officeLevel": officeLevel
				};
	       // console.log(JSON.stringify(registerData));
	        var verifyUsers = JSON.stringify(updateData);
	        
	   	$.ajax({
	   		type : 'POST', 
	        url: 'verifyUserUpdate',
	         processData: false,
	        contentType: 'application/json',
	        data : verifyUsers,
	      
	        success : function(response){
	        	 if(response=="success"){
	 	        	setContent('userId updated successfully!');
	 	        	window.location.reload();
	 		        }
	 		        if(response=="district"){
	 		        	setContent('district cant  blank!');
	 		        
	 			        }
	 		        if(response=="subdistrict"){
	 		        	setContent('subdistrict cant  blank!');
	 		        
	 			        }
	
	 	        },
	 	        error : function(error){
	 	        	setContent('something went wrong	!');
	 	        }
	    });
	    
	    }
		};
	  
		function getSelectValues(select) {
			  var result = [];
			  var options = select && select.options;
			  var opt;

			  for (var i=0, iLen=options.length; i<iLen; i++) {
			    opt = options[i];

			    if (opt.selected) {
			      result.push(opt.value || opt.text);
			    }
			  }
			  return result;
			}	
		
</script>
<jsp:include page="../tiles/userVerifySubMenu.jsp" />

<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 150px; top: 15px; left: 30%;">
		<div class="modal-header"
			style="background-color: #387403; display: contents;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none'"
				style="color: #FFFFFF;">&times;</span>
			<p style="text-align: center; color: #ffffff;" class="h3"
				id="authContentPara"></p>
		</div>
	</div>
</div>
<c:if test="${not empty msg}">
	<div id="modal" class="modal"
		style="display: block; width: 35%; height: 200px; top: 15px; left: 30%;">
		<div class="modal-content" style="height: 100%;">
			<div class="modal-header" style="background-color: #387403;">
				<span class="close"
					onclick="document.getElementById('modal').style.display='none'"
					style="color: #FFFFFF;">&times;</span>

			</div>
			<div class="modal-body"
				style="background-color: #387403; padding-top: 5%;">
				<p style="text-align: center; color: #ffffff;" class="h3"
					id="contentPara">${msg}</p>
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
			onclick="document.getElementById('addVerifyUserForm').submit();"
			style="margin-left: 29%; background-color: green;">
			<p class="h5" style="text-align: center; color: white;">OK</p>
		</button>
		<button class="confBtn"
			onclick="document.getElementById('confModal').style.display='none'"
			style="margin-left: 5%; background-color: red;">
			<p class="h5" style="text-align: center; center; color: white;">Cancel</p>
		</button>
	</div>
</div>


<div id="confModalDeleteUser" class="base-modal"
	style="display: none; margin: 0px; padding: 0px;">
	<div id="div" class="base-modal-content base-card-8 base-animate-zoom"
		style="margin-top: 10%; margin-left: 35%; float: left; width: 30%; height: 22%;">
		<p class="h4" style="font-family: cambria; text-align: center;">
			<br>Are you sure you want to Delete this user ?
		</p>
		<br>
		<button class="confBtn"
			onclick="document.getElementById('deleteUser').submit();"
			style="margin-left: 29%; background-color: green;">
			<p class="h5" style="text-align: center; color: white;">OK</p>
		</button>
		<button class="confBtn"
			onclick="document.getElementById('confModalDeleteUser').style.display='none'"
			style="margin-left: 5%; background-color: red;">
			<p class="h5" style="text-align: center; center; color: white;">Cancel</p>
		</button>
	</div>
</div>





<div class="container">
	<div class="form-style-8">
		<div class="WelTxtHd">Add Verify User</div>
		<br>

		<!-- ================================================================================================ -->
		<VerifyUserForm:form action="verifyUser" id="addVerifyUserForm"
			method="post" modelAttribute="VerifyUserForm">
			<TABLE>
				<TR>
					<TD><span>User-Id:(Formate: Neel+Name+Verify)</span> <VerifyUserForm:input
							id="userId" class="form-control" path="userId" autocomplete="off"
							pattern="/^[0-9a-zA-Z]+$/" required="true" /> <span
						id="userIdEmptyError" style="color: red; display: none;">UserId
							can't be null.</span> <span id="userIdPatternError"
						style="color: red; display: none;">Please enter only
							alphabet and numeric value.</span></TD>

					<TD><span>Password:</span> <VerifyUserForm:input
							type="password" class="form-control" path="password"
							id="password" autocomplete="off" required="true" /> <span
						id="passwordEmptyError" style="color: red; display: none;">Password
							can't be null.</span> <span id="passwordPatternError"
						style="color: red; display: none;">At least 3-12
							Characters-[Number and lowercase letter].</span></TD>
					<TD><span>Email-Id:</span> <VerifyUserForm:input type="email"
							class="form-control" path="emailId" id="emailId"
							autocomplete="off" required="true" /> <span id="emailEmptyError"
						style="color: red; display: none;">Email can't be null.</span> <span
						id="emailPatternError" style="color: red; display: none;">Please
							enter only email address.</span></TD>

					<TD><span>Mobile No:</span> <VerifyUserForm:input
							class="form-control" path="mobileNo" autocomplete="off"
							id="mobileNo" required="true" /> <span id="mobileNoEmptyError"
						style="color: red; display: none;">Number can't be null.</span> <span
						id="mobileNoPatternError" style="color: red; display: none;">Only
							numeric value and 10 digits.</span></TD>
				</TR>


				<TR>
					<TD><span>First Name:</span> <VerifyUserForm:input
							class="form-control" path="firstName" autocomplete="off"
							id="firstName" required="true" /> <span id="firstNameEmptyError"
						style="color: red; display: none;">First Name can't be
							null.</span></TD>
					<TD><span>Last Name:</span> <VerifyUserForm:input
							class="form-control" path="lastName" autocomplete="off"
							id="lastName" required="true" /> <span id="lastNameEmptyError"
						style="color: red; display: none;">Last Name can't be null.</span>
						<span id="lastNamePatternError" style="color: red; display: none;">Please
							enter only alphabet and numeric value.</span></TD>
					<td></td>
				</TR>

				<TR>


					<TD><span>Office Level:</span> <VerifyUserForm:select
							class="form-control" path="officeLevel" id="officeLevel"
							required="true">


							<VerifyUserForm:option class="form-control"
								value="Deputy Registrar Office" />


						</VerifyUserForm:select> <span id="officeLevelEmptyError"
						style="color: red; display: none;">Select Office Level.</span></TD>
					<TD><span>User Type:</span> <VerifyUserForm:select
							class="form-control" path="userType" id="userType"
							required="true">
							<VerifyUserForm:option class="form-control" value="User" />

						</VerifyUserForm:select> <span id="userTypeEmptyError" style="color: red; display: none;">Select
							User Type.</span></TD>
					<TD></TD>
					<TD></TD>
				</TR>
				<TR>
					<TD><span
						style="font-size: 21; font-weight: 700; float: right;">Select:</span></TD>
					<td ALIGN="CENTER"><br> <span
						style="font-size: 21; font-weight: 700;">Select District:</span> <VerifyUserForm:select
							class="form-control" style="height: 10%;" path="district"
							onchange="selectSubDistrictDropdown();" id="district"
							required="true" multiple="multiple">
							<VerifyUserForm:options items="${allDistricts}" />
						</VerifyUserForm:select> <span id="districtTypeValidate"
						style="color: red; display: none;">Select District.</span></td>
					<TD ALIGN="CENTER"><br> <span
						style="font-size: 21; font-weight: 700;">Select
							Sub-Registrar:</span> <VerifyUserForm:select class="form-control"
							style="height: 10%;" path="subDistrict" id="subDistrict"
							required="true" multiple="multiple">
							<VerifyUserForm:options items="${subDistrict}" />
						</VerifyUserForm:select></TD>


					<TD ALIGN="CENTER"><br></TD>
				</TR>
				<TR>
					<TD colspan="4"><span style="font-size: 21; font-weight: 700;">Select
							Permissions:</span></TD>
				</TR>
				<TR>
					<TD colspan="3">&nbsp;&nbsp; &nbsp;&nbsp; &nbsp;&nbsp;
						&nbsp;&nbsp;&nbsp;&nbsp; &nbsp;&nbsp;<VerifyUserForm:checkbox
							name="checkbox" value="true" path="incorrectData"
							id="incorrectDataEntry" />&nbsp;Bulk Approve&nbsp;&nbsp;

						<VerifyUserForm:checkbox name="isVendor" value="true"
							path="isVendor" id="isVendor" />&nbsp;Vendor User
					</TD>
				</TR>

				<tr>
					<td colspan="4" align="center"><br> <input type="button"
						id="normalAddButton" onclick="addUser()" value="Add User"></td>
					<td colspan="4" align="center"><br> <input type="button"
						id="updateVerifyUserdetail" onclick="updateVerifyU()"
						value="update User" style="margin-left: -1203px; display: none"></td>


				</tr>
				<TR>
					<TD colspan="4">&nbsp;</TD>
				</TR>
			</TABLE>
		</VerifyUserForm:form>

	</div>
	<div class="form-style-8">
		<table id="userTable" class="display" style="width: 100%">
			<thead
				style="font-size: 15px; background-color: #2874A6; white-space: nowrap;">
				<tr style="color: white">
					<th>District</th>
					<th>Sub-District</th>
					<th>User-Id</th>
					<th>Email-Id</th>
					<th>Mobile-No</th>
					<th>First-Name</th>
					<th>Last-Name</th>
					<th>Action</th>
					<!-- <th>Details</th> -->
				</tr>

			</thead>
			<tbody id="tbody" style="background: #e6f2ff;">
				<c:forEach items="${allVerifyUser}" var="allVerifyUser">
					<tr>
						<td>${allVerifyUser.district[0]}</td>
						<td>${allVerifyUser.subDistrict.toString()}</td>
						<td><b>${allVerifyUser.userId}</b></td>
						<td>${allVerifyUser.emailId}</td>
						<td>${allVerifyUser.mobileNo}</td>
						<td>${allVerifyUser.firstName}</td>
						<td>${allVerifyUser.lastName}</td>
						<td><c:if test="${allVerifyUser.disable }">
								<a
									href="${pageContext.request.contextPath}/disableVerifyUser?userId=${allVerifyUser.userId}&disable=0"
									class="btn btn-success"
									style="cursor: pointer; text-decoration: none;">Enable</a>

							</c:if> <c:if test="${!allVerifyUser.disable }">
								<a
									href="${pageContext.request.contextPath}/disableVerifyUser?userId=${allVerifyUser.userId}&disable=1"
									class="btn btn-danger"
									style="cursor: pointer; text-decoration: none;">Disable</a>

							</c:if> <a href="#"
							onclick="updateVerifyUser(${allVerifyUser.sno},'${allVerifyUser.district[0]}');"
							class="btn btn-danger"
							style="cursor: pointer; text-decoration: none;">update</a> <%-- <form action="disableVerifyUser" method="post" id="deleteUser">

								<input class="btn btn-danger" type="button" value="Disable"
									onclick="document.getElementById('confModalDeleteUser').style.display='block'" />
								<input type="hidden" id="custId" name="userId"
									value="${allVerifyUser.userId}">
							</form> --%></td>

						<!-- <td><button class="btn btn-default">Check...</button></td>  -->
					</tr>
				</c:forEach>
			</tbody>
		</table>







	</div>

</div>



<style>
.form-style-8 input[type="text"], .form-style-8 input[type="date"],
	.form-style-8 input[type="datetime"], .form-style-8 input[type="email"],
	.form-style-8 input[type="number"], .form-style-8 input[type="search"],
	.form-style-8 input[type="time"], .form-style-8 input[type="url"],
	.form-style-8 input[type="password"], .form-style-8 textarea,
	.form-style-8 select {
	width: 220px;
}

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
