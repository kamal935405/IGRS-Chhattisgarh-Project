 <%-- 
    Document   : notifications
    Created on : 30 Sept, 2021, 5:00:32 PM
    Author     : Preeti Rani
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/searchFile.js'/>"></script>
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
	 function validationReport(sno,right,flage){
		 var isChecked = $("input[type=checkbox]").is(":checked");
		 if(isChecked == true)
		 document.getElementById('searchReportForm').submit();
		 else
			 setContent('Please select Volumn No. by check checkbox');
	 }
	 
	 function setContent(content) {
			document.getElementById('authContentPara').innerHTML = content;
			document.getElementById('authModal').style.display = 'block';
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
<div id="txt">
<jsp:include page="../tiles/dashboardSubMenu.jsp" />
</div>
<div class="container" style="width: 100%">
	<div class="row">
	<div class="col-sm-12">
			<form action="notifications" id="notificationsForm" method="POST"
				class="form-style-8">
				<p class="h2" style="font-family: cambria; text-align: center; color: #387403;">Notifications</p>
				<table id="" class="table display"
					style="font-size: 12px;  white-space: nowrap;">
						<tr>
						   <td style="width: 25%;">
						      <label for="districts"><b>District:</b></label> 
							      <select class="form-control" style="height: 36px;" id="district" name="district" onchange="selectSubDistrictDropdown();" onmousedown="selectSubDistrictDropdown();" required>
							           <option class="form-control" value="Select">Select</option>
								         <c:forEach items="${allDistricts}" var="district">
								            <option class="form-control" value="${district}">${district}</option>
								         </c:forEach>
							      </select>
						      </td>
							   <td style="width: 25%;">
							      <label for="subDistrict"><b>Sub-Registrar:</b></label> 
								      <select class="form-control" style="height: 36px;" id="subDistrict" name="subDistrict"  required>
								         <option class="form-control" value="Select">Select</option>
								      </select>
							   </td>
							  <!--  <td style="width: 25%;">
							      <label for="fileNo"><b>Select From Date:</b></label> <br>
								      <input type="date" name="fromDate" id="fromDate" style="height: 36px;width: 100%;">
							   </td>
							    <td style="width: 25%;">
							      <label for="fileNo"><b>Select To Date:</b></label> <br>
								     <input type="date" name="toDate" id="toDate" style="height: 36px;width: 100%;">
							   </td> -->
							   <td align="center">
							  		 <input class="btn btn-primary" type="button" style="margin-top:25px;width:100px" onclick="submit()"  value="Search">
							    </td>
						</tr>
				</table>
			</form>
		</div>
		<c:if test="${not empty notificationData}">
	 <div class="col-sm-12">
			<div class="form-style-8" style="padding-top: 15px !important;">
				  <div class="container">
					<div class="col-md-11">
						<div class="row">
						<c:if test="${ empty data}">
						<center style="padding: 22px 39%;"><h5>No Notifications For You</h5></center>
						</c:if>
						
						<c:forEach items="${data}" var="allDistricts">
							<div class="col-md-12">
								<!--div class="well well-sm"-->
								<div class="row">

									<div class="panel panel-default panel-horizontal">
										<div class="panel-heading text-center" style="width: 10em;">
											<span style="color:red"><h3>Date</h3></span> <span>${allDistricts.pendingUploadData}</span>
											<hr />
											<div class="userId" style="padding-top: 10px;">Uploaded
												By : ${allDistricts.pendingUploadedBy}</div>
										</div>

										<div class="panel-body">

											<!--div class="col-xs-2 col-md-3 text-center age">
                            <img src="https://placeholdit.imgix.net/~text?txtsize=40&txt=John%20Doe&w=200&h=200" class="img-circle img-responsive" alt="" />
    					</div-->
											<div class="col-xs-12 col-md-12 section-box">
												<div class="userId" style="padding-top: 10px;">District : ${allDistricts.pendingDistrictName}</div>
												<h2 style="margin: 0px;">
													Sub-Registar : ${allDistricts.pendingSubDistrictName} <a href="http://bootsnipp.com/"
														target="_blank"><span
														class="glyphicon glyphicon-new-window"> </span></a>
												</h2>
												<p>Total pending files <b>${allDistricts.pandingFiles}</b> in ${allDistricts.pendingDistrictName}. The Administrator Should be verify as soon as possible.</p>
												<div class="row rating-desc">
													<!-- 
													<div class="col-md-12">
														<span class="glyphicon glyphicon-comment"></span>(100
														Comments)<span class="separator">|</span>
													</div>
												 -->
												</div>
											</div>

										</div>
										<div class="panel-footer text-center"
											style="width: 4em; background: #ff7f7f; color: white">Pending</div>
									</div>




								</div>
								<!--/div-->
							</div>
							</c:forEach>
							
							
							
						</div>
					</div>
				</div>
			</div>
			<br>
			<br>
			<br>
			<br>
	</div>
	</c:if>
</div>
</div>

<style>
body {
	margin-top: 20px;
}

.glyphicon {
	margin-right: 5px;
}

.section-box h2 {
	margin-top: 0px;
}

.section-box h2 a {
	font-size: 15px;
}

.glyphicon-heart {
	color: #e74c3c;
}

.glyphicon-comment {
	color: #27ae60;
}

.separator {
	padding-right: 5px;
	padding-left: 5px;
}

.panel-default {
    border-color: #ddd;
}
.panel {
    margin-bottom: 20px;
    background-color: #fff;
    border: 1px solid transparent;
    border-radius: 4px;
    box-shadow: 0 1px 1px rgb(0 0 0 / 5%);
}
.panel.panel-horizontal {
	display: table;
	width: 100%;
   border-top: 5px solid green;
    margin: 10px;
    border-right: 1px solid grey;
     border-left: 1px solid grey;
      border-bottom: 1px solid grey;
}

.panel.panel-horizontal>.panel-heading, .panel.panel-horizontal>.panel-body,
	.panel.panel-horizontal>.panel-footer {
	display: table-cell;
}

.panel.panel-horizontal>.panel-heading, .panel.panel-horizontal>.panel-footer
	{
	width: 25%;
	border: 0;
	vertical-align: middle;
}

.panel.panel-horizontal>.panel-heading {
	border-right: 1px solid #ddd;
	border-top-right-radius: 0;
	border-bottom-left-radius: 4px;
}

.panel.panel-horizontal>.panel-footer {
	border-left: 1px solid #ddd;
	border-top-left-radius: 0;
	border-bottom-right-radius: 4px;
}

.userId {
	font-size: 1em;
	white-space: nowrap;
	overflow: hidden;
	text-overflow: ellipsis;
}


tr {
	border-spacing: 5px;
}

.nav>li>a:hover, .nav>li>a:focus{
background-color: none;
}

.navbar-nav>li>a {
    padding-top: auto; 
     padding-bottom: auto; 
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