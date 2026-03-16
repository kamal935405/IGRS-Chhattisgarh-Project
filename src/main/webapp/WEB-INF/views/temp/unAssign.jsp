<%-- 
    Document   : Un-Assign Pdf
    Created on : 24 Dec, 2021, 11:00:32 AM
    Author     : Preeti Rani
--%>

 <%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="RegisterForm"%> 
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>
	
	<script type="text/javascript">
	var request, fileId;
	$(document).ready(function() {
		$('#recordTable').DataTable({
			"pagingType" : "full_numbers"
		});
	});
	
	
	function formSubmit()
	{
		var district=document.getElementById("district").value;
		var subDistrict=document.getElementById("subDistrict").value;
		if(district=="" || district=="Select")
		{
		  setContent("Please Select District")
		  return false
		}
		if(subDistrict=="" || subDistrict=="Select")
			{
			  setContent("Please Select Sub-District")
			  return false
			}
	
		else{
			document.getElementById("UnAssignPDFForm").submit();
		    }
	}
	
	function checkDistrictSubDistrict()
	{
	var district = document.getElementById("district").value;
	var subDistrict = document.getElementById("subDistrict").value;
	if(district=="Select" && subDistrict=="Select")
	{
	setContent("District cannot be null");
	}
	else
	{
	document.getElementById('reportFormAssignReport').submit();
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
			}
		}
	  
	  function report(sno,right,flage)
		{
				document.getElementById('searchReportForm').submit();
		}
	
	 
	 function setContent(content) {
			document.getElementById('authContentPara').innerHTML = content;
			document.getElementById('authModal').style.display = 'block';
		}
	 
	 function assignData(sno,right,flage)
		{
		 var allCheckBox = document.getElementsByName('userList');
			var isCheckBoxChecked = false;
			for (var i = 0; i < allCheckBox.length; i++) {
				isCheckBoxChecked = allCheckBox[i].checked;
				if (isCheckBoxChecked)
					break;
			}

		if (isCheckBoxChecked) {
			document.getElementById('assignDataForm').submit();
		} else {
			setContent('Please select records. by check checkbox');
		}

	}

	function deleteFile(sno,fileId) {

		$.ajax({
			type : "GET",
			url : "DeleteFile?sno=" + sno +"&userId=" +fileId,
			success : function(response) {
				 window.location.reload();
				setContent('delete success');
			},
			error : function(error) {
				setContent('failed');
			}

		});
	}
</script>



<div id="printModel" class="base-modal"
	style="display: none; z-index: 99999;">
	<a href="#"
		style="text-decoration: none; color: red; font-family: cambria; font-size: 20px;"><span
		onclick="deleteFile();"
		class="base-closebtn base-hover-red base-display-topright">Close
	</span></a>
	<div id="printDiv"
		class="base-modal-content base-card-8 base-animate-zoom"
		style="float: left; width: 50%; height: 99%;"></div>
</div>

<div id="singlePrintModal" class="modal"
	style="display: none; z-index: 100000;">
	<div class="modal-content">
		<div class="modal-header" style="background-color: #387403;"
			id="singlePrintDiv"></div>
	</div>
</div>

<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content" style="width: 35%;background-color: #387403;
    height: 200px;
    top: 15px;
    left: 30%;">
<div class="modal-content" style="height: 100%;">
		<div class="modal-header" style="background-color: #387403;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none'"
				style="color: #FFFFFF;">&times;</span>
			</div>
			<div class="modal-body"  style="background-color: #387403;padding-top: 5%;">
			<p style="text-align: center; color: #ffffff;" class="h3"
				id="authContentPara"></p>
		</div>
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
<jsp:include page="../tiles/userUploadSubMenu.jsp" />

	<div class="form-style-8" style="padding-top: 15px !important;">
<div class="container" style="width: 100%">
	<div class="row">
		<div class="col-sm-12">
	
<p class="h1"
	style="font-family: cambria; text-align: center; color: #387403;">Un-Assign PDF</p>
    <div>
    <form action="unAssignPdf" id="UnAssignPDFForm" method="POST"
		>
		<table
			style="">
    	<tr>
                <td><label for="districts"><b>District<span style="color:red">&#42;</span>:</b></label>
                    <select class="form-control" style="height: 36px; width: 210px;" id="district" name="district" onchange="selectSubDistrictDropdown();" required>
                    	<option class="form-control" value="Select">Select</option>
        				<c:forEach items="${allDistricts}" var="district">
                        	<option class="form-control" value="${district}">${district}</option>
                        </c:forEach>
        			</select>
                </td>
                 <td ><label for="subDistrict"><b>Sub-Registrar<span style="color:red">&#42;</span>:</b></label>
                    <select class="form-control" style="height: 36px; width: 210px;"  id="subDistrict" name="subDistrict"   required>
                    	<option class="form-control" value="Select">Select</option>
        				
        			</select>
                </td>
               <td><input type="button" class="btn btn-primary" onclick="formSubmit();"
					 value="Search" ></td>
                   
           
				
				 </tr>
				 </table>
				 </form>
			</div>	 
		</div>		 
				 
		</div>		
		 <c:if test="${ not empty userList}">
		<form action="assignData" id="assignDataForm" method="post"
					class="form-style-8">
					<h5 style="color:blue">Your ${unAssignList[0].subDistrict} User</h5>
			<c:forEach items="${userList}" var="userList">
			  <input type="checkbox" name="userList" value="${userList}"> ${userList}
			</c:forEach>
			 <input type="hidden"id="district1" name="district1" value="${unAssignList[0].districts}"> 
								 <input type="hidden" id="subDistrict1" name="subDistrict1" value="${unAssignList[0].subDistrict}">
						
			 <input type="button" value="Assign PDF" onclick="assignData();">
		</form> 
		 <c:if test="${ not empty status}">
		<div id="statusLink" class="text-center mt-3" >
		<a class="h3 text-danger"
			href="${pageContext.request.contextPath}/downloadExcelFileStatus"
			style="cursor: pointer;"> Download Upload Status </a>
	    </div>
	    </c:if>
		</c:if>
		 <c:if test="${ not empty unAssignList}">
		<div class="row">
			<div class="col-sm-12">
				<form action="generateunAssignListReport" id="reportFormAssignReport" method="post"
					class="form-style-8">
					<table id="recordTable" class="table display"
						style="font-size: 12px; background-color: #2874A6; overflow: scroll;  white-space: nowrap; width: 1250px;">
						<thead>
							<tr style="color: white">
							<th>District</th>
							<th>Sub-District</th>
							<th>File Id</th>
									<c:if test="${not empty DeleteButton}">
										<th>Action</th>
									</c:if>
						</tr>
					</thead>
					<tbody id="tbody" style="background: #e6f2ff;">
					
						<c:forEach items="${unAssignList}" var="unAssignList">
							<tr>
									 	<td>${unAssignList.districts}</td>
										<td>${unAssignList.subDistrict}</td>
									    <td>${unAssignList.fileId}</td>  
										<c:if test="${not empty DeleteButton}">
											<td><a class="btn btn-danger"
												style="cursor: pointer; text-decoration: none !important ;"
												onclick="deleteFile(${unAssignList.sno},'${unAssignList.fileId}');"> Delete file
											</a></td>
										</c:if>
									</tr>
								</c:forEach>
							</tbody>
						</table>
						<input class="btn btn-success" type="button"
							onclick="checkDistrictSubDistrict()" value="All UnAssign Report">
						<input type="hidden" id="district" name="district"
							value="${unAssignList[0].districts}"> <input
							type="hidden" id="subDistrict" name="subDistrict"
							value="${unAssignList[0].subDistrict}">
					</form>


			</div>
			<br>
			
		</div>
	</c:if>
    </div>
</div>


<style>
hr{
margin-top: -10px;
    margin-bottom: 10px;
}
tr{
border-spacing:5px;
}
</style>
<script>
function toggle1(source){
var checkboxes = document.querySelectorAll('input[type="checkbox"]');
for (var i = 0; i < checkboxes.length; i++) {
    if (checkboxes[i] != source)
        checkboxes[i].checked = source.checked;
}
}
</script>