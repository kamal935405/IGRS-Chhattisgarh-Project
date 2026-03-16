
<%-- 
    Document   : Retrieve Data QC User
--%>
<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="BalodForm"%>
<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="RejectForm"%>
<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="ApproveForm"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page buffer="8192kb"%>
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/require.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/r.js'/>"></script>
<script
	src="https://ajax.googleapis.com/ajax/libs/jquery/3.5.1/jquery.min.js"></script>

<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/DataVerify.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/virtualKeyboard.js'/>"></script>

<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />
<script type="text/javascript">
	$(document).ready(function() {
		$.noConflict();
		var table = $('#DataTable').DataTable();
	});

	function selectSubDistrictDropdown() {
		var district = document.getElementById('district');

		if (district.value == "Select") {
			return;
		}
		//
		var url = "getVerifyUserHelp?help=getSubDistrict&key=subDistrict&value="
				+ district.value;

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
		}
	}
</script>


<div id="txt">
	<%-- <jsp:include page="../tiles/verifySubMenu.jsp" /> --%>
</div>
<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content" style="width: 40%;">
			<div class="base-container">
				<br>
				<p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="confBtn"
					style="margin-left: 45%; background-color: green; color: #ffffff;"
					onclick="document.getElementById('myModal').style.display='none'">
					<p class="h6" style="text-align: center;">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>


<div class="form-style-8 text-center">

<c:if test="${not empty incorrectDataEntry }">
<a href="${pageContext.request.contextPath}/incorrectDataEntry"><button class="btn btn-success" style="float: right; margin-right: 10px; cursor: pointer;">Incorrect Data Entry</button></a>
</c:if>
	<h3 class="text-center">Overview</h3>


	<form action="qcUserHome" class="form-group mt-4" method="POST">
		<label for="districts"><b>District:</b></label> <select
			style="height: 36px;" id="district" name="district"
			onchange="selectSubDistrictDropdown();" required>
			<option class="form-control" value="Select">Select</option>
			<c:forEach items="${districts}" var="district">
				<option class="form-control" value="${district}">${district}</option>
			</c:forEach>
		</select> <label for="subDistrict"><b>Sub-Registrar:</b></label> <select
			style="height: 36px;" id="subDistrict" name="subDistrict"
			onchange="selectUserDropdown()" required>
			<option class="form-control" value="Select">Select</option>
		</select> 
		
		<label for="rejectFile"><b>Reject File</b></label><select style="height: 36px;" id="rejectFile" name="rejectFile">
		<option class="form-control" value="Select">Select</option>
		<option class="form-control" value="Reject">Reject</option>
		</select>
		
		<br> <input type="submit" class="btn btn-primary mt-4"
			value="Search" style="width: 80px !important;">

	</form>

<div><h4>Today Data: ${countPerDay}</h4></div>

	
		<p style="text-align:left;">
		<b>Note Points</b>
		<br>
		<b style="color: #e77474">1.Yellow Color Files Rejected By Neel Users</b>
		<br>
		<b style="color: #e77474">2.Red Color Files Rejected By Clients</b>
		</p>
	


	<c:if test="${not empty records }">

		<table id="DataTable" class="table" style="width: 100%">
			<thead>
				<tr>
					<th>File Id</th>
					<th>Action</th>
				</tr>
			</thead>
			<tbody>
				<c:forEach items="${records }" var="data">
					<!-- '<a href="#" onclick="viewFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">View</a>'; -->
					<tr>
						
						<c:if test="${data.status=='NP' }">
							<td>${data.fileId }</td>
						</c:if>
						<c:if test="${data.status=='R' }">
							<td style="background: #e77474">${data.fileId }</td>
						</c:if>
						<c:if test="${data.status=='NR' }">
							<td style="background: #FFFFA7">${data.fileId }</td>
						</c:if>
						<td><a
							onclick='viewFileForVerify("${data.fileId }","${data.sno }","1","SubDistrict","${data.district }","${data.subDistrict }");'
							style="cursor: pointer;">View</a></td>
					</tr>
				</c:forEach>

			</tbody>
		</table>


	</c:if>
</div>
<!-- update form -->


<script>
	document.oncontextmenu = function() {
		return false;
	};
	function fixPdfDiv() {
		alert('ok');
	}
</script>
<div id="id01" oncontextmenu="return false;" class="base-modal"
	style="display: none; z-index: 99999; margin: 0px; padding: 0px;">

	<table style="width: 100%;">

		<tr>

			<td style="width: 100%; padding-left: 22%; background: orange">

				<p
					style="margin-left: 2%; font-family: cambria; font-size: 18px; color: #ffffff; display: inline;">Page
					No.:</p> <input id="pageNoN" type="text"
				style="width: 10% !important; margin-right: 4%;"> <!-- <button style="margin-left: 20%;" class="btn btn-primary"
					id="preButNote" onclick="firLas('noteDiv','fir');">First</button> -->
				<button class="btn btn-primary" id="preButNote"
					onclick="nexPre('noteDiv','pre');">Previous</button> <select
				style="width: 70px; height: 25px;" id="notePage"
				onchange="getPage('notePage','self');"></select>
				<button class="btn btn-primary" id="nexButNote"
					onclick="nexPre('noteDiv','nex');">Next</button> <!-- <button class="btn btn-primary" id="preButNote"
					onclick="firLas('noteDiv','las');">Last</button> --> <%-- <c:if
					test="${verify=='1'}"> --%>
				<button class="btn btn-info" style="margin-left: 8%;"
					onclick="document.getElementById('printConfModal').style.display='block';document.getElementById('commentForm1').style.display='block';document.getElementById('commentForm2').style.display='none';document.getElementById('commentForm3').style.display='none';document.getElementById('commentForm4').style.display='none';">Reject
					File</button>
				<button class="btn btn-info" style=""
					onclick="document.getElementById('printConfModal').style.display='block';document.getElementById('commentForm2').style.display='block';document.getElementById('commentForm1').style.display='none';document.getElementById('commentForm3').style.display='none';document.getElementById('commentForm4').style.display='none';">Approve
					File</button>
				<button class="btn btn-info" style=""
					onclick="document.getElementById('printConfModal').style.display='block';document.getElementById('commentForm3').style.display='block';document.getElementById('commentForm1').style.display='none';document.getElementById('commentForm2').style.display='none';document.getElementById('commentForm4').style.display='none';">Add
					Page</button>
				<button class="btn btn-info" style=""
					onclick="document.getElementById('printConfModal').style.display='block';document.getElementById('commentForm4').style.display='block';document.getElementById('commentForm1').style.display='none';document.getElementById('commentForm2').style.display='none';document.getElementById('commentForm3').style.display='none';">Delete
					Page</button> <%-- </c:if> --%> <a onclick="closeUpdateForm1()"
				style="font-size: 26px;"><span
					style="float: right; color: black; margin-top: -1%; margin-right: 11px;"><b>X</b></span></a>
			</td>


		</tr>
	</table>

	<div id="noteDiv"
		class="base-modal-content base-card-8 base-animate-zoom"
		style="float: left; width: 50%; height: 100%;"></div>

	<div id="updateDiv"
		class="base-modal-content base-card-8 base-animate-zoom"
		style="float: right; width: 50%; height: 100%; overflow: scroll;">


		<pre>
<b style="color: red">Warning</b>!  For Data Verification, Please remember Easy points.
1. All Field check is compulsory.
2. If you want reject any file with data entry issue then check one check box at least.
3. If you want to update meta data then first check the column check box then update.
4. Please check registration date very carefully.
5. Hindi Metadata should not contain English data.
<b style="color:red">6. For Hindi Virtual Keyboard, click Hindi column then press Enter key.</b>
				 			
<b style="color: red">चेतावनी:</b> डेटा सत्यापन के लिए, कृपया आसान बिंदु याद रखें
1. सभी फील्ड जांच अनिवार्य है।
2. यदि आप डेटा प्रविष्टि समस्या वाली किसी फ़ाइल को अस्वीकार करना चाहते हैं तो कम से कम एक चेक बॉक्स चेक करें।
3. अगर आप मेटा डेटा अपडेट करना चाहते हैं तो पहले कॉलम चेक बॉक्स चेक करें फिर अपडेट करें।
4. कृपया पंजीकरण तिथि बहुत सावधानी से जांचें। 
5. हिंदी मेटाडेटा में अंग्रेजी डेटा नहीं होना चाहिए।
<b style="color:red">6. हिंदी टाइपिंग के लिए, हिंदी कॉलम पर क्लिक करें और फिर एंटर की दबाएं</b>

	</pre>

		<BalodForm:form action="updateMetaData" id="BalodUpdateForm1"
			method="POST" modelAttribute="BalodForm"
			enctype="multipart/form-data">
			<table class="table" id="updateMetaDataTable1">
				<tr>
					<td colspan="4"><b>Software Details:</b></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">File Id:</label><br> <BalodForm:input
							path="fileId" id="fileId1" required="true" /></td>
					<td></td>
					<td></td>
					<td></td>
				</tr>
				<tr>
					<td colspan="4"><b>DEED DETAILS:</b></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Volume No.:</label><br>
						<BalodForm:input path="volumeNo" id="volumeNo1" required="true" />
					</td>
					<td><label style="color: #567080;">Book No.:</label><br>
						<BalodForm:input path="bookNo" id="bookNo1" required="true" /></td>
					<td><label style="color: #567080;">Document No.:</label><br>
						<BalodForm:input path="documentNo" id="documentNo1"
							required="true" /></td>
					<td><label style="color: #567080;">Page From:</label><br>
						<BalodForm:input path="pageFrom" id="pageFrom1" required="true" />
					</td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Page To:</label><br> <BalodForm:input
							path="pageTo" id="pageTo1" required="true" /></td>
					<td><label style="color: #567080;">Date Of
							Registration:</label><br> <BalodForm:input type="date"
							path="dateOfRegistration" id="dateOfRegistration1"
							required="true" /></td>
					<td><label style="color: #567080;">Document Type:</label><br>

						<BalodForm:input path="documentType" id="documentType1"
							list="documentType11" /> <datalist id="documentType11">
							<option value="Sale Deed">
							<option value="Lease">
							<option value="Mortgage">
							<option value="Partition">
							<option value="Hak Tyag Patra">
							<option value="Transfer">
							<option value="Security Bond">
							<option value="Quary Lease">
							<option value="Gift">
							<option value="Surrender of lease">
							<option value="Bond">
							<option value="Agreement">
							<option value="Correction Deed">
							<option value="Power of Attorney">
							<option value="Declaration">
						</datalist></td>
					<td><label style="color: #567080;">Registration
							District:</label><br> <BalodForm:input path="registrationDistrict"
							id="registrationDistrict1" required="true" /></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">SR Location:</label><br>
						<BalodForm:input path="srLocation" id="srLocation1"
							required="true" /></td>
					<td><label style="color: #567080;">Revenue District:</label><br>
						<BalodForm:input path="revenueDistrict" id="revenueDistrict1"
							required="true" /></td>
					<td><label style="color: #567080;">Market Value:</label><br>
						<BalodForm:input path="marketValue" id="marketValue1"
							required="true" /></td>
					<td><label style="color: #567080;">Sale Value:</label><br>
						<BalodForm:input path="saleValue" id="saleValue1" required="true" />
					</td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Stamp Duty:</label><br>
						<BalodForm:input path="stampDuty" id="stampDuty1" required="true" />
					</td>
					<td><label style="color: #567080;">Registration Fee:</label><br>
						<BalodForm:input path="registrationFee" id="registrationFee1"
							required="true" /></td>
				</tr>
				<tr>
					<td colspan="4"><b>Property Details:</b></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Tehsil:</label><br> <BalodForm:input
							path="tehsil" id="tehsil1" required="true" /></td>
					<td><label style="color: #567080;">Area Type
							(NN/NP/NPP/Janpad):</label><br> <BalodForm:input path="areaType"
							id="areaType1" required="true" style="width: 130px;" /> 
							<datalist id="areaTypes">
							<option value="NN">
							<option value="NP">
							<option value="NNP">
							<option value="JANPAD">
						</datalist></td>
							
					<td><label style="color: #567080;">Village Name:</label><br>
						<BalodForm:input list="vName" path="villageName" id="villageName1"
							required="true" onchange="onTypeEnglish('villageName1')"
							autocomplete="off" /> <datalist id="vName">

						</datalist></td>
					<td><label style="color: #567080;">Village Name
							(Hindi):</label><br> <BalodForm:input path="villageNameHindi"
							id="villageName1Hindi"
							onkeypress="virtualKeyboard('villageName1Hindi')" required="true" /></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Ward Name:</label><br>
						<BalodForm:input path="wardName" id="wardName1" required="true"
							onchange="onTypeEnglish('wardName1')" autocomplete="off" />
							<datalist id="wardName"></datalist></td>
							
					<td><label style="color: #567080;">Ward Name (Hindi):</label><br>
						<BalodForm:input path="wardNameHindi" id="wardName1Hindi"
							onkeypress="virtualKeyboard('wardName1Hindi')" required="true" /></td>

					<td><label style="color: #567080;">Area Name:</label><br>
						<BalodForm:input path="areaName" id="areaName1" required="true" />
					</td>
					<td><label style="color: #567080;">House No./Plot
							No./Flat No.:</label><br> <BalodForm:input path="houseNo"
							id="houseNo1" required="true" /></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Ward/ Halka No.:</label><br>
						<BalodForm:input path="halkaNo" id="halkaNo1" required="true" />
					</td>
					<td><label style="color: #567080;">Village Code:</label><br>
						<BalodForm:input path="villageCode" id="villageCode1"
							required="true" /></td>

					<td><label style="color: #567080;">Khasra No.: </label><input
						type="checkbox" name="rejectCheckbox"
						style="width: 25px !important; border: solid 1px red"
						value="khasraNo1" /> <br> <BalodForm:textarea
							path="khasraNo" id="khasraNo1" required="true" rows="3" /></td>
					<td><label style="color: #567080;">Area:</label><br> <BalodForm:input
							path="area" id="area1" required="true" /></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Area Units:</label><br>
						<BalodForm:input path="areaUnit" id="areaUnit1" required="true"
							list="areaUnits" /> <datalist id="areaUnits">
                                <option value="HCTR">
                                <option value="SQ.MTR">
						</datalist></td>
				</tr>
				
				         <!-- VirtualKeyboard -->
							<div id="confirmVirtualKeyboard3" class="container"
								style="display: none;">
								<div class="row">
									<div class="col-5">
										<jsp:include page="virtualKeyboard.jsp" />
									</div>

									<div class="col-7" style="position: relative; left: 50px;">
										<input
											onclick="document.getElementById('confirmVirtualKeyboard3').style.display = 'none';"
											class="btn-sm btn-danger" value="X"
											style="cursor: pointer; width: 30px !important;">
									</div>
								</div>
							</div> <!-- end VirtualKeyboard -->
				
				
				
				<tr id="updateMetaDataTableTr1">
					<td colspan="4"><b>Party 1 Details:</b>
					<span  class="btn btn-success" id="addParty" onclick="addNewParty('updateMetaDataTableTr1')">
					 <i class="fa fa-user-plus"  aria-hidden="true"></i>
					</span >
					<div id='showCount'></div>
					 <!-- <i class="fa fa-user-plus" aria-hidden="true"> -->
					
					 <!-- all data list -->
<!-- VirtualKeyboard -->
					<div id="confirmVirtualKeyboard" class="container positionClass"
						style="display: none;">
						<div class="row">
							<div class="col-5">
								<jsp:include page="virtualKeyboard.jsp" />
							</div>

							<div class="col-3 float-right" style="position: relative; left: 50px;">
								<input onclick="document.getElementById('confirmVirtualKeyboard').style.display = 'none';" class="btn-sm btn-danger" value="X" style="max-width: 30px">
							</div>
						</div>
					</div>
					<!-- end VirtualKeyboard -->
						<datalist id="partyTypes1">
							<option value="Seller">
							<option value="Donor">
							<option value="Lessor">
							<option value="Mortgager">
							<option value="Party 1">
							<option value="Hak Tyag Karta">
							<option value="Transferor">
						</datalist> <datalist id="relativeTypes1">
							<option value="BEWA">
							<option value="KARTA">
							<option value="S/O">
							<option value="W/O">
							<option value="D/O">
							<option value="S/O W/O">
							<option value="SELF">
							<option value="Others">
						</datalist> <datalist id="sex11">
							<option value="Male">
							<option value="Female">
							<option value="Others">
						</datalist> <datalist id="Castes1">
							<option value="General">
							<option value="OBC">
							<option value="SC/ST">
							<option value="Others">
						</datalist></td>
				</tr>


				<tr>
					<td colspan="4" align="center"><br> <BalodForm:input
							type="hidden" path="location" name="location" id="fileLocation1" />
						<BalodForm:input type="hidden" path="sno" name="sno" id="sno1"></BalodForm:input>
						<BalodForm:input type="hidden" path="uploadDate" name="uploadDate"
							id="uploadDate1"></BalodForm:input> <BalodForm:input
							type="hidden" path="uploadedBy" name="uploadedBy"
							id="uploadedBy1"></BalodForm:input> <BalodForm:input
							type="hidden" path="verifiedBy" name="verifiedBy"
							id="verifiedBy1"></BalodForm:input> <BalodForm:input
							type="hidden" path="verifiedDate" name="verifiedDate"
							id="verifiedDate1"></BalodForm:input> <BalodForm:input
							type="hidden" path="comments" name="comments" id="comments1"></BalodForm:input>
						<BalodForm:input type="hidden" path="reasons" name="reasons"
							id="reasons1"></BalodForm:input> <BalodForm:input type="hidden"
							path="totalPage" name="totalPage" id="totalPage1"></BalodForm:input>

						<!-- loader --> <BalodForm:input type="hidden" path="status"
							name="status" id="status1"></BalodForm:input> <BalodForm:input
							type="hidden" path="district" name="district" id="district1"
							value="${records[0].district}"></BalodForm:input> <BalodForm:input
							type="hidden" path="subDistrict" name="subDistrict"
							id="subDistrict1" value="${records[0].subDistrict}"></BalodForm:input>
						<center>
							<div id="loaderG" style="display: none;">
								<img width="100" height="100"
									src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
							</div>
							<input class="btn btn-success " 
								type="button" onclick="updateMetaData1();" value="Update/Approve"></td>
					</center>
				</tr>
			</table>
		</BalodForm:form>

	</div>

</div>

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
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 150px; top: 15px;">
		<div class="modal-header"
			style="background-color: #387403; height: 88px; display: contents;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none'"
				style="color: #FFFFFF;">&times;</span>
			<p style="text-align: center; color: #ffffff;" class="h3"
				id="authContentPara"></p>
		</div>
	</div>
</div>

<!-- view page>>confirm & approve -->
<div id="printConfModal" class="modal"
	style="display: none; z-index: 1000000;">
	<div class="modal-content" style="width: 35%; top: 45px;">
		<div class="modal-header" style="color: black">
			<div class="closeAll" style="margin-left: 85%;">
				<span class="close"
					onclick="document.getElementById('printConfModal').style.display='none'"
					style="color: red; opacity: 1">&nbsp&times;&nbsp&nbsp</span> <span
					class="close"
					onclick="document.getElementById('printConfModal').style.display='none'"
					style="color: blue; opacity: 1"> &nbsp -</span>
			</div>
		</div>
		<div class="modal-body" style="color: black">
			<table style="width: 100%;">
				<tr>
					<td align="center">
						<div id="commentForm1" style="display: none">

							<RejectForm:form action="rejectFile" id="RejectForm"
								method="post" modelAttribute="RejectForm">

								<label>File</label>
								<RejectForm:input type="text" path="fileNum" id="fileNum"
									readonly="true" />&nbsp&nbsp&nbsp
									<label>Reason</label>
								<RejectForm:select path="reasons" id="reasons">
									<RejectForm:option class="form-control" value="">Select</RejectForm:option>
									<RejectForm:option class="form-control" value="Scanning Issue">Scanning Issue</RejectForm:option>
									<RejectForm:option class="form-control"
										value="Data Entry Issue">Data Entry Issue</RejectForm:option>
										<RejectForm:option class="form-control" value="Both">Both</RejectForm:option>
									<RejectForm:option class="form-control" value="Others">Others</RejectForm:option>
								</RejectForm:select>

								<RejectForm:textarea rows="4" cols="52" maxlength="500"
									minlength="100" id="comments" path="comments"
									placeholder="Enter comment with page number..."
									style="margin-bottom: 5px; height: auto;border-radius: 5px;
                                                    color: black;" />
								<br>
								<RejectForm:input type="hidden" path="userId" id="userId"
									value="${user}" style="width: 45px;" readonly="true" />
								<br>
								<RejectForm:input type="hidden" path="district" id="district"
									value="${records[0].district}" style="width: 45px;"
									readonly="true" />
								<RejectForm:input type="hidden" path="type" id="type"
									value="${records[0].subDistrict}" style="width: 45px;"
									readonly="true" />
								<div class="row" style="line-height: 5px;">
									<div class="col-sm-12">
										<div class="row" id="rejectFileSuccess"
											style="color: red; display: none; margin: 5px 0px 20px;">
											<h5>File rejected...</h5>
										</div>
										<div class="row" id="rejectFileError"
											style="color: red; display: none; margin: 5px 0px 20px;">
											<h5>Something wrong...</h5>
										</div>
									</div>
								</div>
								<input type="button" class="btn btn-primary"
									style="color: white" value="Reject File" id="rejectButton"
									onclick="rejectFile();">
							</RejectForm:form>

							<div id="loaderReject" class="text-center" style="display: none">
								<img width="100" height="100"
									src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
							</div>
							<br>
						</div>

						<div id="commentForm2" style="display: none">
							<ApproveForm:form action="approveFile" id="ApproveForm"
								method="POST" modelAttribute="ApproveForm">
								<label>File No.:</label>
								<ApproveForm:input type="text" path="fileNum" id="fileNumA"
									readonly="true" />
								<br>
								<p>You want to approve this file:</p>
								<ApproveForm:input type="hidden" path="userId" id="userId"
									value="${user}" style="width: 45px;" readonly="true" />
								<ApproveForm:input type="hidden" path="district" id="district"
									value="${records[0].district}" style="width: 45px;"
									readonly="true" />
								<ApproveForm:input type="hidden" path="type" id="type"
									value="${records[0].subDistrict}" style="width: 45px;"
									readonly="true" />
								<div class="row" style="line-height: 5px;">
									<div class="col-sm-12">
										<div class="row" id="approveFileSuccess"
											style="color: red; display: none; margin: 5px 0px 20px;">
											<h5>Approve successfully...</h5>
										</div>
										<div class="row" id="approveFileError"
											style="color: red; display: none; margin: 5px 0px 20px;">
											<h5>Something wrong...</h5>
										</div>
									</div>
								</div>
								<input type="button" class="btn btn-primary"
									style="color: white" value="Approve File"
									onclick="approveFile();">
							</ApproveForm:form>

							<div id="loaderApprove" class="text-center" style="display: none">
								<img width="100" height="100"
									src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
							</div>
							<br>

						</div>
						<div id="commentForm3" style="display: none">
							<form class="form-horizontal"
								action="${pageContext.request.contextPath}/addPage"
								method="POST" id="addPageForms" enctype="multipart/form-data">
								<div class="modal-body" style="border-radius: 3px;">
									<div class="row" style="line-height: 16px;">
										<div class="col-sm-12">
											<div class="row">
												<div class="col-sm-12">
													<div class="form-group" style="display: flex;">
														<label for="leaveTypeId" class="col-form-label">File
															No:</label> <input type="text" class="form-control"
															id="autoPPONo1" name="autoPPONo"
															style="margin-bottom: 5px;" readonly> <label
															for="leaveTypeId" class="col-form-label">Page No:</label>
														<input type="text" class="form-control" id="pageNoAdd"
															name="pageNoAdd" style="margin-bottom: 5px;" readonly>
														<input type="hidden" class="form-control" id="districtDEL"
															name="district" value="${records[0].district}"> <input
															type="hidden" class="form-control" id="type" name="type"
															value="${records[0].subDistrict}"
															style="margin-bottom: 5px;">
													</div>
												</div>
											</div>

										</div>
									</div>
									<div class="row" style="line-height: 5px;">
										<div class="col-sm-12">
											<div class="form-group">
												<label for="toDate" class="col-form-label">File:</label> <input
													type="file" class="form-control" id="newPage"
													name="newPage" style="margin-bottom: 5px;">
											</div>
											<div class="row" id="addPageSuccess"
												style="color: red; display: none; margin: 5px 0px 20px;">
												<h5>Page added successfully...</h5>
											</div>
											<div class="row" id="addPageSuccess2"
												style="color: red; display: none; margin: 5px 0px 20px;">
												<h5>Sorry! You can't add file in mid...</h5>
											</div>
											<div class="row" id="addPageError"
												style="color: red; display: none; margin: 5px 0px 20px;">
												<h5>Something wrong(You can't add file in mid)...</h5>
											</div>
										</div>
									</div>
									<div class="row">
										<div class="col-sm-12">
											<div class="form-group">
												<input type="button" class="btn btn-danger"
													onclick="addPageSubmit();" id="btnSubmit" style=""
													value="Add Page" />
											</div>


											<div id="loaderAdd" class="text-center" style="display: none">
												<img width="100" height="100"
													src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
											</div>
											<br>
										</div>
									</div>

								</div>
							</form>
						</div>
						<div id="commentForm4" style="display: none">
							<form class="form-horizontal"
								action="${pageContext.request.contextPath}/deletePage"
								method="GET" id="deletePageForms">
								<div class="modal-body" style="">
									<c:if test="${not empty msg}">
										<div id="myModal" class="base-modal" style="display: block;">
										</div>
									</c:if>
									<div class="row" style="line-height: 5px;">
										<div class="col-sm-12">
											<div class="form-group">
												<label for="leaveTypeId" class="col-form-label">PPO
													No:</label> <input type="text" class="form-control" id="autoPPONo"
													name="autoPPONo" style="margin-bottom: 5px;" readonly>
												<label for="leaveTypeId" class="col-form-label">Page
													No:</label> <input type="text" class="form-control"
													id="pageNoDelete" name="pageNoDelete"
													style="margin-bottom: 5px;" readonly> <input
													type="hidden" class="form-control" id="districtDelete"
													name="districtDelete" value="${records[0].district}">
												<input type="hidden" class="form-control" id="typeDelete"
													name="typeDelete" value="${records[0].subDistrict}"
													style="margin-bottom: 5px;">


											</div>
										</div>
									</div>

									<div class="row" id="deletePageSuccess"
										style="color: red; display: none; margin: 5px 0px 20px;">
										<h5>Page deleted successfully...</h5>
									</div>
									<div class="row" id="deletePageError"
										style="color: red; display: none; margin: 5px 0px 20px;">
										<h5>Something wrong...</h5>
									</div>
									<div class="row">
										<div class="col-sm-12">
											<div class="form-group">
												<input type="button" onclick="applyDeletePage();"
													class="btn btn-danger" name="submit"
													style="float: right; margin-right: 14px;"
													value="Delete Page" />
											</div>

											<div id="loaderDelete" class="text-center"
												style="display: none">
												<img width="100" height="100"
													src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
											</div>
											<br>
										</div>
									</div>
								</div>
							</form>
						</div>

					</td>
				</tr>
			</table>
		</div>
	</div>
</div>

<div id="myCommentModal" class="modal">
	<!-- Modal content -->
	<div class="modal-content">
		<div class="modal-header">
			<span class="close" onclick="myCommentModelClose();"
				style="color: white; opacity: 1;">&times;</span>
			<h2>Comments</h2>
		</div>
		<div class="modal-body">
			<center>
				<table
					style="width: 80%; margin: 5px 0px; border-collapse: collapse;">
					<tr>
						<td>Rejected By :</td>
						<td><p id="userId1"></p></td>
					</tr>
					<tr>
						<td>Comment :</td>
						<td>
							<p id="comment1"></p>
						</td>
					</tr>
				</table>
			</center>
		</div>
		<div class="modal-footer"></div>
	</div>
</div>


<style>
table:first-child td {
	width: 25%;
	border-top: 1px solid #e9ecef;
	padding: .75rem;
	vertical-align: top;
}

input {
	width: 90% !important;
}

label {
	font-size: 13px;
}
</style>
<style>
#fileTable {
	background-color: green;
	overflow-x: scroll !important;
	clear: both;
	display: inline-block;
	white-space: nowrap;
}

#fileTable tr {
	width: 100px !important;
}

.dataTable td {
	width: 100px !important;
}

#commentForm {
	background: green;
	/*  height: 245px; */
	width: 500px;
	margin: 10px 32%;
	color: whitesmoke;
	border-radius: 20px;
}

#commentForm input {
	height: 35px;
	width: 125px;
	border-radius: 6px;
	margin: 5px;
	color: black;
}

.form-style-8 input[type="text"], .form-style-8 input[type="date"] {
	width: 100%;
}
</style>
<style>
#commentForm1 #commentForm3 input {
	width: 192px;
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

/* Modal Content */
.modal-content {
	background-color: #F1FEF8;
	margin: auto;
	padding: 20px;
	border: 1px solid #888;
	width: 30%;
}

/* The Close Button */
.close {
	color: #aaaaaa;
	float: right;
	/* font-size: 28px; */
	font-weight: bold;
}

.close:hover, .close:focus {
	color: #000;
	text-decoration: none;
	cursor: pointer;
}

.modal-header {
	padding: 2px 16px;
	background-color: #5cb85c;
	color: white;
}

.modal-body {
	padding: 2px 16px;
}

.modal-footer {
	padding: 2px 16px;
	background-color: #5cb85c;
	color: white;
}

#recordTable tr>:nth-child(1) {
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
}

#recordTable tr>:nth-child(2) {
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
}

#recordTable tr {
	white-space: nowrap;
	overflow: hidden;
}

#recordTable tr>:last-child {
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
}

/* 
.div3 {
 
  max-height: 1000px;
  overflow: scroll;
  position: relative;
} */
#recordTable {
	font-size: 12px;
	background-color: #2874A6;
	overflow: scroll;
	display: inline-block;
	white-space: nowrap;
	width: 1250px;
	max-height: 1000px;
	border-collapse: collapse;
}

.pdfDivFix {
	position: fixed;
	overflow: scroll;
	top: 66px;
}
</style>


<style>
td {
	text-align: left;
}

.modal-content {
	width: 35%;
	top: 45px;
	margin: 2% 32%;
}

.modal-header {
	background-color: #387403;
	height: inherit;
}

#confirmVirtualKeyboard {
	position: relative;
	left: 120px !important;
}
</style>
