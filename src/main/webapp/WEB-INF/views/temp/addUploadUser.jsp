<%-- 
   Document   :add Data Entry Users
   Author     : Preeti Rani
      URL            : /listUser, /addUser
   --%>
<%@ taglib uri="http://www.springframework.org/tags/form"
   prefix="uploadUserForm"%>
  
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script type="text/javascript "src="${pageContext.request.contextPath}/staticResources/scripts/sha.js"></script>
<script type="text/javascript"
   src="<c:url value='/staticResources/scripts/uploadUsers.js'/>"></script>
   
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/popper.js'/>"></script>

<script
	src="https://ajax.googleapis.com/ajax/libs/jquery/3.5.1/jquery.min.js"></script>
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
td{
    padding-left: 2% !important;
    padding-right: 2% !important;
}
</style>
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
		if (userLocation == '' || userId == '' || password == '' || employeeId == '' || emailId == '' || mobileNo == '' || firstName == '' || lastName == '' || userType == 'Select')
			setContent('All Parameters are mandatory!');
		else{
		   	mscConfirm("Confirm these details before proceeding?", function() {
		   		document.getElementById('adduploadUserForm').submit();
		   	});
		}
   }
   
  
   
  
   
   
   	function addLocation(){
   		document.getElementById("myCommentModal").style.display = "block";
   	}
   	
   	
   	function myCommentModelClose(){
		document.getElementById("myCommentModal").style.display = "none";
		}
   	
   
   function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}
   	function enableDropdown(){
   	//disable validation error
	     var e = document.getElementById("userType");
		  if (e.selectedIndex == 0) {
			document.getElementById("userTypeEmptyError").style.display = 'block';
			 return false;
		}
		else {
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
	              }
		   else{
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
  function selectDistrictDropdown(){
	  var officeLevel=document.getElementById('officeLevel').value;
	  //disable validation error
	     var e = document.getElementById("officeLevel");
		  if (e.selectedIndex == 0) {
			document.getElementById("officeLevelEmptyError").style.display = 'block';
			 return false;
		}
		else {
			document.getElementById("officeLevelEmptyError").style.display = 'none';
		}
	  
	  
	  var select=document.getElementById("district");
	  var length = select.options.length;
	  for (i = length-1; i >= 0; i--) {
	    select.options[i] = null;
	  }
		
		var url="getHelpForAddUser?help=getDistrict&key=district&officeLevel="+officeLevel+"&value=";
		for(var i=0;i<subDistrict.length;i++)
		{
			if(subDistrict.options[i].selected){
				url=url+subDistrict.options[i].value+",";
			}
		}
		if(window.XMLHttpRequest)  
			request=new XMLHttpRequest();  
		else if(window.ActiveXObject)  
			request=new ActiveXObject("Microsoft.XMLHTTP");
		try
		{
			request.onreadystatechange=setDistrict;
			request.open("GET",url,true);  
			request.send();
		}
		catch(e)
		{
			alert(e);
		}
  }
  
  function setDistrict()
	{
		var districtMenu=document.getElementById("district");
		var options;
		if(request.readyState==4)
		{
			var val=request.responseText.split('<@>');
			for(var i=0;i<val.length;i++)
				options=options+'<option value="'+val[i]+'">'+val[i]+"</option>";
				districtMenu.innerHTML=options;
			if(document.getElementById("officeLevel").value=='Headquarters / Head Office' && document.getElementById('userType').value!='Select')
			{
				for(var i=0;i<districtMenu.options.length;i++){
					districtMenu.options[i].selected=true;
					districtMenu.options[i].disabled=true;
				}
				selectSubDistrictDropdown();
			}
			if(document.getElementById("officeLevel").value=='District Registrar Office' && document.getElementById('userType').value!='Select')
			{
				for(var i=0;i<districtMenu.options.length;i++){
					districtMenu.options[i]=true;
				}
			}
		}
	}
  
  function selectSubDistrictDropdown(){
	  var district=document.getElementById('district');
		
		var url="getHelp?help=getSubDistrict&key=subDistrict&value=";
		for(var i=0;i<district.length;i++)
		{
			if(district.options[i].selected){
				url=url+district.options[i].value+",";
			}
		}
		if(window.XMLHttpRequest)  
			request=new XMLHttpRequest();  
		else if(window.ActiveXObject)  
			request=new ActiveXObject("Microsoft.XMLHTTP");
		try
		{
			request.onreadystatechange=setSubDistrict;
			request.open("GET",url,true);  
			request.send();
		}
		catch(e)
		{
			alert(e);
		}
  }
  function setSubDistrict()
	{
		var subDistrictMenu=document.getElementById("subDistrict");
		var options;
		if(request.readyState==4)
		{
			var val=request.responseText.split('<@>');
			for(var i=0;i<val.length;i++)
				options=options+'<option value="'+val[i]+'">'+val[i]+"</option>";
				subDistrictMenu.innerHTML=options;
			if(document.getElementById("officeLevel").value=='Headquarters / Head Office' && document.getElementById('userType').value!='Select')
			{
				for(var i=0;i<subDistrictMenu.options.length;i++){
					subDistrictMenu.options[i].selected=true;
					subDistrictMenu.options[i].disabled=true;
				}
			}
			if(document.getElementById("officeLevel").value=='District Registrar Office' && document.getElementById('userType').value!='Select')
			{
				for(var i=0;i<subDistrictMenu.options.length;i++){
					subDistrictMenu.options[i].selected=true;
					subDistrictMenu.options[i].disabled=true;
				}
			}
			if(document.getElementById("officeLevel").value=='Deputy Registrar Office' && document.getElementById('userType').value!='Select')
			{
				for(var i=0;i<subDistrictMenu.options.length;i++){
					subDistrictMenu.options[i];
				}
			}
			
		}
	}

  
  
  
  
  
   function deleteUser()
   {
	   alert("inside delete user function");
   }
  
	
</script>
<jsp:include page="../tiles/userUploadSubMenu.jsp" />

 <div id="authModal" class="modal" style="display: none;">
	<div class="modal-content" style="width: 35%;background-color: #387403;
    height: 150px;
    top: 15px;
    left: 30%;">
		<div class="modal-header" style="background-color: #387403;display: contents;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none'"
				style="color: #FFFFFF;">&times;</span>
			<p style="text-align: center; color: #ffffff;" class="h3"
				id="authContentPara"></p>
		</div>
	</div>
</div>
<c:if test="${not empty msg}">
   <div id="modal" class="modal" style="display: block;width: 35%; height: 200px;
    top: 15px;
    left: 30%;">
		<div class="modal-content" style="height: 100%;">
			<div class="modal-header" style="background-color: #387403;">
				<span class="close"
					onclick="document.getElementById('modal').style.display='none'"
					style="color: #FFFFFF;">&times;</span>
				
			</div>
			<div class="modal-body"  style="background-color: #387403;padding-top: 5%;">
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
			onclick="document.getElementById('adduploadUserForm').submit();"
			style="margin-left: 29%; background-color: green;">
			<p class="h5" style="text-align: center; color: white;">OK</p>
		</button>
		<button class="confBtn"
			onclick="document.getElementById('confModal').style.display='none'"
			style="margin-left: 5%; background-color: red;">
			<p class="h5" style="text-align: center; center; color:white;">Cancel</p>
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
			<p class="h5" style="text-align: center; center; color:white;">Cancel</p>
		</button>
	</div>
</div>











<div class="container">
	<div class="form-style-8">
		<div class="WelTxtHd">Add New Upload User</div>
		<br>

   <!-- ================================================================================================ -->
   <uploadUserForm:form action="UploadUser" id="adduploadUserForm" method="post"
      modelAttribute="uploadUserForm">
     	<TABLE ALIGN="center" BORDER=0 CELLSPACING=0 CELLPADDING=0
				WIDTH="100%">
				<TR>
					<TD>
					<span>User-Id:</span>
					<uploadUserForm:input id="userId" class="form-control"
							path="userId" autocomplete="off" 
							pattern="/^[0-9a-zA-Z]+$/" onkeyup="userIdFunction();"
							required="true" /> <span id="userIdEmptyError"
						style="color: red; display: none;">UserId can't be null.</span> <span
						id="userIdPatternError" style="color: red; display: none;">Please
							enter only alphabet and numeric value.</span></TD>
							
					<TD>
					<span>Password:</span>
					<uploadUserForm:input type="password" class="form-control"
							path="password" id="password" 
							onkeyup="passwordFunction();" autocomplete="off" required="true" />
						<span id="passwordEmptyError" style="color: red; display: none;">Password
							can't be null.</span> <span id="passwordPatternError"
						style="color: red; display: none;">At least 
							3-12 Characters-[Number and lowercase letter].</span></TD>
					<TD>
					<span>Email-Id:</span>
					<uploadUserForm:input type="email" class="form-control"
							path="emailId" id="emailId" 
							onkeyup="emailsFunction();" autocomplete="off" required="true" />
						<span id="emailEmptyError" style="color: red; display: none;">Email
							can't be null.</span> <span id="emailPatternError"
						style="color: red; display: none;">Please enter only
							 email address.</span></TD>
							
							<TD>
							<span>Mobile No:</span>
							<uploadUserForm:input class="form-control" path="mobileNo"
							autocomplete="off" id="mobileNo"	onkeyup="mobileNoFunction();" required="true" /> <span
						id="mobileNoEmptyError" style="color: red; display: none;">Number
							can't be null.</span> <span id="mobileNoPatternError"
						style="color: red; display: none;">Only numeric value and
							10 digits.</span></TD>
				</TR>


				<TR>
					<TD>
					<span>First Name:</span>
					<uploadUserForm:input class="form-control" path="firstName"
							autocomplete="off" id="firstName"
							onkeyup="firstNameFunction();" required="true" /> <span
						id="firstNameEmptyError" style="color: red; display: none;">First
							Name can't be null.</span> </TD>
					<TD>
						<span>Last Name:</span>
					<uploadUserForm:input class="form-control" path="lastName"
							onkeyup="lastNameFunction();" autocomplete="off" id="lastName"
							 required="true" /> <span
						id="lastNameEmptyError" style="color: red; display: none;">Last
							Name can't be null.</span> <span id="lastNamePatternError"
						style="color: red; display: none;">Please enter only
							alphabet and numeric value.</span></TD>
					<TD>
						<span>Employee Id:</span>
					<uploadUserForm:input class="form-control" path="employeeId"
							onkeyup="employeeIdFunction();" autocomplete="off"
							id="employeeId"  required="true" /> <span
						id="employeeIdEmptyError" style="color: red; display: none;">Employee-Id
							can't be null.</span> <span id="employeeIdPatternError"
						style="color: red; display: none;">Please enter only
							numeric, UnderScore, Dash value.</span></TD>
							<td></td>
				</TR>

				<TR>
					
							
					<TD>
					<span>Office Level:</span>
					<uploadUserForm:select class="form-control" path="officeLevel"
							
							id="officeLevel" required="true">
								
								
								<uploadUserForm:option class="form-control" value="Deputy Registrar Office" />
								
							
						</uploadUserForm:select>
						
						 <span id="officeLevelEmptyError" style="color: red; display: none;">Select
							Office Level.</span>
						</TD>
						<TD>
					<span>User Type:</span>
					<uploadUserForm:select class="form-control" path="userType"
							 
							id="userType" required="true">
							<uploadUserForm:option class="form-control" value="User" />
						
						</uploadUserForm:select> 
						<span id="userTypeEmptyError" style="color: red; display: none;">Select
							User Type.</span>
							</TD>
					<TD></TD>
					<TD></TD>
				</TR>
				<TR>
					<TD><span
						style="font-size: 21; font-weight: 700; float: right;">Select:</span></TD>
					<td ALIGN="CENTER"><br> <span
						style="font-size: 21; font-weight: 700;">Select District:</span> <uploadUserForm:select
							class="form-control" style="height: 10%;" path="district" onchange="selectSubDistrictDropdown();"
							 id="district" required="true"
							multiple="true">
							<uploadUserForm:options items="${allDistricts}" />
						</uploadUserForm:select>
						 <span id="districtTypeValidate" style="color: red; display: none;">Select
							District.</span>
						</td>
						<TD ALIGN="CENTER"><br>
						<span
						style="font-size: 21; font-weight: 700;">Select Sub-Registrar:</span> <uploadUserForm:select
							class="form-control" style="height: 10%;" path="subDistrict"
							 id="subDistrict" required="true"
							multiple="true">
							<%-- <uploadUserForm:options items="${subDistrict}" /> --%>
						</uploadUserForm:select>
						 </TD>
					<TD ALIGN="CENTER"><br> </TD>
				</TR>
				<TR>
					<TD colspan="4"><span style="font-size: 21; font-weight: 700;">Select
							Permissions:</span></TD>
				</TR>
				<TR>
					<TD colspan="4">
					&nbsp;&nbsp; &nbsp;&nbsp; &nbsp;&nbsp; &nbsp;&nbsp;&nbsp;&nbsp; 
					&nbsp;&nbsp;<uploadUserForm:checkbox name="checkbox" value="true" path="upload" id="upload1" />&nbsp;Data Entry 
					&nbsp;&nbsp;<uploadUserForm:checkbox style="opacity:0; position:absolute; left:9999px;"  name="checkbox" value="true" path="update" id="update" />&nbsp;
				    &nbsp;&nbsp;<uploadUserForm:checkbox  style="opacity:0; position:absolute; left:9999px;"   name="checkbox" value="true" path="report" id="report" />&nbsp; 
				    &nbsp;&nbsp;<uploadUserForm:checkbox   style="opacity:0; position:absolute; left:9999px;"  name="checkbox" value="true" path="logs" id="logs1" />&nbsp;
					&nbsp;&nbsp;<uploadUserForm:checkbox  style="opacity:0; position:absolute; left:9999px;"   name="checkbox" value="true" path="verify" id="verify1" />&nbsp;
					</TD>
				</TR>
				<tr>
					<td colspan="4" align="center"><br> <input type="button"
						onclick="return validateForm('adduploadUserForm')" value="Add User"></td>
				</tr>
				<TR>
					<TD colspan="4">&nbsp;</TD>
				</TR>
			</TABLE>
		</uploadUserForm:form>

</div>

<div >
	<table id="userTable" class="display" style="width: 100%">
		<thead
			style="font-size: 15px; background-color: #2874A6; white-space: nowrap;">
				<tr style="color: white">
					<th>District</th>
					<th>Sub-District</th>
					<th>User-Id</th>
					<!-- <th>Email-Id</th> -->
					<th>Mobile-No</th>
					<th>First-Name</th>
					<th>Last-Name</th>
					<th>Empl-Id</th>
					<th>Action</th>
					<th>Disable user</th>
					<!-- <th>Details</th> -->
				</tr>

			</thead>
			<tbody id="tbody" style="background: #e6f2ff;">
				<c:forEach items="${allUploadUser}" var="allUploadUser">
					<tr>
						<td>${allUploadUser.district[0]} </td>
						<td>${allUploadUser.subDistrict[0]}</td>
						<td><b>${allUploadUser.userId}</b></td>
						<%-- <td>${allUploadUser.emailId}</td> --%>
						<td>${allUploadUser.mobileNo}</td>
						<td>${allUploadUser.firstName}</td>
						<td>${allUploadUser.lastName}</td>
						<td>${allUploadUser.employeeId}</td>
						<td>

							<a
							href="${pageContext.request.contextPath}/disableUser?userId=${allUploadUser.userId}"
							class="btn btn-danger">Delete</a>
						</td>	
						<td>
						<c:if test="${allUploadUser.disable }">	
							<a
							href="${pageContext.request.contextPath}/unableUserDataEntry?userId=${allUploadUser.userId}"
							class="btn btn-success">Enable</a>
						</c:if>
					    <c:if test="${!allUploadUser.disable }">
					    
					    <a
							href="${pageContext.request.contextPath}/disableUserDataEntry?userId=${allUploadUser.userId}"
							class="btn btn-danger">Disable</a>
							
						</c:if>
						</td> 
						
						<!-- <td><button class="btn btn-default">Check...</button></td>  -->
					</tr>
				</c:forEach>
			</tbody>
		</table>




	</div>



</div>





<style>
.form-style-8 input[type="text"],
 .form-style-8 input[type="date"],
  .form-style-8 input[type="datetime"],
   .form-style-8 input[type="email"],
    .form-style-8 input[type="number"], 
    .form-style-8 input[type="search"], 
    .form-style-8 input[type="time"], 
    .form-style-8 input[type="url"], 
    .form-style-8 input[type="password"], 
    .form-style-8 textarea, 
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
  background-color: rgb(0,0,0); /* Fallback color */
  background-color: rgba(0,0,0,0.4); /* Black w/ opacity */
}



/* The Close Button */
.close {
  color: black;
  float: right;
  font-size: 28px;
  font-weight: bold;
}

.close:hover,
.close:focus {
  color: #000;
  text-decoration: none;
  cursor: pointer;
}


</style>