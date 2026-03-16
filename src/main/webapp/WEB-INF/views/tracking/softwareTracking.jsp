<%-- 
    Document   : Files Info
    Created on : 25 10, 2021, 01:00:32 PM
    Author     : Preeti Rani
--%>

<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="RegisterForm"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/searchFile.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>
	 <link href = "https://code.jquery.com/ui/1.10.4/themes/ui-lightness/jquery-ui.css"
         rel = "stylesheet">
      <!-- <script src = "https://code.jquery.com/jquery-1.10.2.js"></script> -->
      <script src = "https://code.jquery.com/ui/1.10.4/jquery-ui.js"></script>

<script type="text/javascript">


	
	 var request, fileId;
		$(document).ready(function() {
			$('#recordTable1').DataTable({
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
	
	/* author:kamal
	Api note: this mathod used for showing loader while data search  */
		   function submitFrom()
		  {
		
		var district=document.getElementById('district').value;
		if(district=='Select' || district=='select'){
			setContent("Please Select district !");
		}
		else{
			  // alert("I am an alert box!");
			  document.getElementById("loaderFileInformation").style.display = 'block'; 
				 document.getElementById("filesInfoForm").submit();
		}
		  } 
		   function setContent(msg) {
				document.getElementById("authModal").style.display = 'block';
				document.getElementById("authContentPara").innerHTML = msg;
			}
</script>
<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 150px; top: 15px; margin-left: 435px;">
		<div class="modal-header" style="background-color: #387403;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none'"
				style="color: #FFFFFF; margin-left: 385px; cursor: pointer;">&times;</span>
		</div>
		<p style="text-align: center; color: #ffffff;" class="h3 mt-3"
			id="authContentPara"></p>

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
<div id="txt">
<jsp:include page="../tiles/dashboardSubMenu.jsp" />
</div>
  <!--   edit by:-kamal
	Api Note:- show loader while search [change in line no:149 to 154] -->

			<div class="col-sm-12" id="filesDetails">
				<!-- 	====================== Start Table =============================== -->
							<div class="container" style="width: 100%">
			<div class="row">
				<div class="col-sm-12">
				<div class="WelTxtHd">Track Software</div>
					<form action="generateReportSystemInfo" id="reportForm" method="get"
						class="form-style-8">
								<table id="recordTable1" class="table display"
							style="font-size: 12px; background-color: #2874A6; overflow: scroll;  white-space: nowrap; width: 1250px;">
							
							<thead>
								<tr style="color: white">
									<th>District</th>
									<th>Sub-District</th>
									<th>PDF Received</th>
									<th>PDF Scanning</th>
									<th>PDF Upload</th>
									<th>Total Page</th>
									<th>Data Entry</th>
								
								</tr>
								
							</thead>
							<tbody id="tbody" style="background: #e6f2ff;">
						
								 <c:forEach items="${allDistrictsData}" var="allDistricts">
										<tr>
											<td>${allDistricts.districtName}</td>
											 <td>${allDistricts.subDistrictName}</td>
											 <td>${allDistricts.fileCount}</td> 
											<td>${allDistricts.pdfUpload}</td>
											<td>${allDistricts.pdfUpload}</td>
											<td>${allDistricts.totalPageCount}</td>
											<td>${allDistricts.fileCount}</td> 
											
										
										
										</tr>
								</c:forEach> 
							</tbody>
						</table>
						<br>
						
						<center>
						<input class="btn btn-success"
		style="width: 15% !important;" type="submit"
		
		value="Export">
		</center>
					</form>
				</div>
				</div>
				</div>
		<br>
		
			<!-- 	====================== End Table =============================== -->		
					
					
				
			</div>

			
		
		
