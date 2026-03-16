<%-- 
    Document   : Verify Main Form
    Author     : Preeti Rani
--%>
<%@page pageEncoding="UTF-8"%>
<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="BalodForm"%>
<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="RejectForm"%>
<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="ApproveForm"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page buffer="8192kb"%>


<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>

<link
	href="https://code.jquery.com/ui/1.10.4/themes/ui-lightness/jquery-ui.css"
	rel="stylesheet">
<script src="https://code.jquery.com/jquery-1.10.2.js"></script>
<script src="https://code.jquery.com/ui/1.10.4/jquery-ui.js"></script>


<script>
	document.oncontextmenu = function() {
		return false;
	};
	function fixPdfDiv() {
		alert('ok');
	}
</script>


<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content" style="width: 40%;">
			<div class="base-container">
				<br>
				<p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="confBtn"
					style="margin-left: 45%; background-color: #009ee5; color: #ffffff;"
					onclick="document.getElementById('myModal').style.display='none'">
					<p class="h6" style="text-align: center;">OK</p>
				</button>


			</div>
		</div>
	</div>
</c:if>


<div id="id01" oncontextmenu="return false;"
	class="base-modal form-style-8"
	style="display: none; z-index: 99999; margin: 0px; padding: 0px;">
	<div class="row p-3 text-center" style="background: orange;">
		<div class="col-12">
			<p
				style="font-family: cambria; font-size: 18px; color: #ffffff; display: inline;">Total
				Pages :</p>
			<input type="text" id="notePage" readonly="true" style="width: 50px">

			<!-- <button class="btn btn-primary" id="preButNote"
				onclick="nexPre('noteDiv','pre');">Previous</button>
			<select style="width: 70px; height: 25px;" id="notePage"
				onchange="getPage('notePage','self');"></select>
			<button class="btn btn-primary" id="nexButNote"
				onclick="nexPre('noteDiv','nex');">Next</button> -->
			<c:if test="${verify=='1'}">
				<button class="btn btn-info"
					onclick="document.getElementById('printConfModal').style.display='block';document.getElementById('commentForm1').style.display='block';document.getElementById('commentForm2').style.display='none';document.getElementById('commentForm3').style.display='none';document.getElementById('commentForm4').style.display='none'; puttingRejectComment()">Reject
					File</button>
				<button class="btn btn-info"
					onclick="document.getElementById('printConfModal').style.display='block';document.getElementById('commentForm2').style.display='block';document.getElementById('commentForm1').style.display='none';document.getElementById('commentForm3').style.display='none';document.getElementById('commentForm4').style.display='none';">Approve
					File</button>
			</c:if>
			<c:if test="${upload=='1'}">
				<button class="btn btn-info"
					onclick="document.getElementById('printConfModal').style.display='block';document.getElementById('commentForm3').style.display='block';document.getElementById('commentForm1').style.display='none';document.getElementById('commentForm2').style.display='none';document.getElementById('commentForm4').style.display='none';">Add
					Page</button>

				<button class="btn btn-info mt-1"
					onclick="document.getElementById('printConfModal').style.display='block';document.getElementById('commentForm4').style.display='block';document.getElementById('commentForm1').style.display='none';document.getElementById('commentForm2').style.display='none';document.getElementById('commentForm3').style.display='none';">Delete
					Page</button>
			</c:if>
			<a onclick="closeUpdateForm1()" style="font-size: 26px;"><span
				style="float: right; color: black; margin-top: -1%; margin-right: 11px;"><b>X</b></span></a>
		</div>
	</div>


	<div class="row">
		<c:if test="${empty update }">
			<div id="noteDiv"
				class="base-modal-content base-card-8 base-animate-zoom col-12"
				style="float: left; width: 100%; height: 100%;"></div>
		</c:if>

		<!-- update by ankush 25-11-2021 -->
		<c:if test="${not empty update }">
			<div id="noteDiv"
				class="base-animate-zoom base-card-8 col-md-6 col-12"
				style="float: left; overflow: scroll; max-height: 600px;"></div>

			<div id="updateDiv"
				class="base-modal-content base-card-8 base-animate-zoom col-md-6 col-12"
				style="float: right; overflow: scroll; max-height: 600px; padding-right: 0px !important;">
				<BalodForm:form class="mx-2" action="updateMetaData"
					id="BalodUpdateForm1" method="POST" modelAttribute="BalodForm"
					enctype="multipart/form-data">
					<table id="updateMetaDataTable1">
						<tr>
							<td colspan="4"><b>Software Details:</b></td>
						</tr>
						<tr>
							<td><label style="color: #567080;">File Id:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="FileId"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="fileId" id="fileId1" required="true" readonly="true" /></td>
							<td></td>
							<td></td>
							<td></td>
						</tr>
						<tr>
							<td colspan="4"><b>Deed Details:</b></td>
						</tr>
						<tr>
							<td><label style="color: #567080;">Volume No.:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="VolumeNO"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="volumeNo" id="volumeNo1" required="true" /></td>
							<td><label style="color: #567080;">Book No.:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="BookNo"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="bookNo" id="bookNo1" required="true" /></td>
							<td><label style="color: #567080;">Document No.:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="DocumentNo"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="documentNo" id="documentNo1" required="true" /></td>
							<td><label style="color: #567080;">Page From:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="PageFrom"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="pageFrom" id="pageFrom1" required="true" /></td>
						</tr>
						<tr>
							<td><label style="color: #567080;">Page To:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="PageTo"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="pageTo" id="pageTo1" required="true" /></td>
							<td><label style="color: #567080;">Date Of
									Registration: <input type="checkbox" name="rejectCheckbox"
									style="width: 25px !important;" value="DateOfRegistration"
									onclick="changeTheColor()" />
							</label><br> <BalodForm:input type="text" path="dateOfRegistration"
									onkeyup="formateDOR('dateOfRegistration1')"
									id="dateOfRegistration1" required="true" /></td>
							<td><label style="color: #567080;">Document Type:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="DocumentType"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="documentType" id="documentType1" list="documentType11" />
								<datalist id="documentType11">
									<option value="Sale">
									<option value="Sale Deed">
									<option value="Donor">
									<option value="Lease">
									<option value="Mortgage">
									<option value="Partition">
									<option value="Hak Tyag Patra">
									<option value="Transfer">
									<option value="Security Bond">
									<option value="Gift">
									<option value="Surrender of lease">
									<option value="Bond">
									<option value="Agreement">
									<option value="Correction Deed">
									<option value="Power of Attorney">
									<option value="Declaration">
									<option value="Release">
								</datalist> <%-- <BalodForm:select path="documentType" id="documentType1"
								required="true">
								<option value="NA">Select Document Type</option>
								<option value="SALE">SALE</option>
								<option value="Buyer">Buyer</option>
								<option value="Donor">Donor</option>
							</BalodForm:select> --%></td>
							<td><label style="color: #567080;">Registration
									District:</label> <input type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="RegistrationDistrict"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="registrationDistrict" id="registrationDistrict1"
									required="true" /></td>
						</tr>
						<tr>
							<td><label style="color: #567080;">SR Location:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="SRlocation"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="srLocation" id="srLocation1" required="true" /></td>
							<td><label style="color: #567080;">Revenue District:</label>
								<input type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="RevenueDistrict"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="revenueDistrict" id="revenueDistrict1" required="true" /></td>
							<td style="display: none"><label style="color: #567080;">Market
									Value:</label> <input type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="MarketValue"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="marketValue" id="marketValue1" required="true" /></td>
							<td style="display: none"><label style="color: #567080;">Sale
									Value:</label> <input type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="SaleValue"
								onclick="changeTheColor()" /><br> <BalodForm:input
									path="saleValue" id="saleValue1" required="true" /></td>
						</tr>
						<tr style="display: none">
							<td><label style="color: #567080;">Stamp Duty:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="StampDuty"
								onclick="changeTheColor()" /><br> <BalodForm:input
									path="stampDuty" id="stampDuty1" required="true" /></td>
							<td><label style="color: #567080;">Registration Fee:</label>
								<input type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="RegistrationFee"
								onclick="changeTheColor()" /><br> <BalodForm:input
									path="registrationFee" id="registrationFee1" required="true" /></td>
						</tr>
						<tr>
							<td colspan="4"><b>Property Details:</b></td>
						</tr>
						<tr>
							<td><label style="color: #567080;">Tehsil:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="Tehsil"
								onclick="changeTheColor()" /><br> <BalodForm:input
									path="tehsil" id="tehsil1" required="true" /></td>
							<td style="display: none"><label style="color: #567080;">Area
									Type (NN/NP/NPP/Janpad):</label> <input type="checkbox" name="AreaType"
								style="width: 25px !important;" value="AreaType" /><br> <BalodForm:input
									path="areaType" id="areaType1" required="true"
									style="width: 130px;" /></td>
							<td><label style="color: #567080;">Village Name:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="VillageName"
								onclick="changeTheColor()" /><br> <BalodForm:input
									path="villageName" id="villageName1" required="true" /></td>
							<td><label style="color: #567080;">Village Name
									(Hindi): <input type="checkbox" name="rejectCheckbox"
									style="width: 25px !important;" value="VillageNameHindi"
									onclick="changeTheColor()" />
							</label><br> <BalodForm:input path="villageNameHindi"
									id="villageName1Hindi" name="villageName1Hindi" required="true" /></td>
							<td><label style="color: #567080;">Ward/ Halka No.:</label>
								<input type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="WardNo/HalkaNo"
								onclick="changeTheColor()" /><br> <BalodForm:input
									path="halkaNo" id="halkaNo1" required="true" /></td>
						</tr>
						<tr style="display: none">
							<td><label style="color: #567080;">Ward Name:</label> <input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="WardName"
								onclick="changeTheColor()" /><br> <BalodForm:input
									path="wardName" id="wardName1" required="true" /></td>
							<td><label style="color: #567080;">Ward Name
									(Hindi):</label> <input type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="WardNameHindi"
								onclick="changeTheColor()" /><br> <BalodForm:input
									path="wardNameHindi" id="wardName1Hindi" required="true" /></td>

							<td><label style="color: #567080;">Area Name:</label><br>
								<BalodForm:input path="areaName" id="areaName1" required="true" />
							</td>

						</tr>
						<tr>
							<td><label style="color: #567080;">House/Plot /Flat
									No.:</label> <input type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="HouseNo/PlotNo"
								onclick="changeTheColor()" /><br> <BalodForm:input
									path="houseNo" id="houseNo1" required="true" /></td>
							<td style="display: none"><label style="color: #567080;">Village
									Code:</label> <input type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="VillageCode" /><br>
								<BalodForm:input path="villageCode" id="villageCode1"
									required="true" /></td>

							<td><label style="color: #567080;">Khasra No.:</label><input
								type="checkbox" name="rejectCheckbox"
								style="width: 25px !important;" value="khasraNo"
								onclick="changeTheColor()" /> <br> <BalodForm:input
									path="khasraNo" id="khasraNo1" required="true" /></td>
							<td style="display: none"><label style="color: #567080;">Area:</label><br>
								<BalodForm:input path="area" id="area1" required="true" /></td>
						</tr>
						<tr>
							<td style="display: none"><label style="color: #567080;">Area
									Units:</label><br> <BalodForm:input path="areaUnit" id="areaUnit1"
									required="true" /></td>
							<td>
								<!-- VirtualKeyboard -->
								<div id="confirmVirtualKeyboard1" class="container"
									style="display: none;">
									<div class="row">
										<div class="col-5">
											<jsp:include page="virtualKeyboard.jsp" />
										</div>

										<div class="col-7" style="position: relative; left: 285px;">
											<input
												onclick="document.getElementById('confirmVirtualKeyboard1').style.display = 'none';"
												class="btn-sm btn-danger" value="X"
												style="cursor: pointer; width: 30px !important;">
										</div>
									</div>
								</div> <!-- end VirtualKeyboard -->
							</td>
						</tr>
						<tr id="updateMetaDataTableTr1">
                            <td colspan="4"><b>Party 1 Details:</b> <label for="addNewParty1" class="h4 font-weight-bold" style="cursor: pointer;" onclick="incrementParty1()">+</label> </td>
                        </tr>


						<tr>
							<td colspan="4" align="center"><br> <BalodForm:input
									type="hidden" path="location" name="location"
									id="fileLocation1" /> <BalodForm:input type="hidden"
									path="sno" name="sno" id="sno1"></BalodForm:input> <BalodForm:input
									type="hidden" path="uploadDate" name="uploadDate"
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


								<BalodForm:input type="hidden" path="status" name="status"
									id="status1"></BalodForm:input> <BalodForm:input type="hidden"
									path="district" name="district" id="district1"
									value="${district}"></BalodForm:input> <BalodForm:input
									type="hidden" path="subDistrict" name="subDistrict"
									id="subDistrict1" value="${subDistrict}"></BalodForm:input> <input
								class="btn btn-success" style="width: 100px !important;"
								type="button" id="updateMetaData1Button"
								onclick="updateMetaData1();" value="Update"></td>
						</tr>
					</table>
				</BalodForm:form>
			</div>
		</c:if>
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

<!-- reject modal end -->
<div id="printConfModal" class="modal"
	style="display: none; z-index: 1000000;">
	<div class="modal-content" style="top: 45px;">

		<div class="modal-header" style="color: black">
			<div class="closeAll" style="margin-left: 85%;">
				<span class="close"
					onclick="document.getElementById('printConfModal').style.display='none'"
					style="color: red; opacity: 1; float: right;">&nbsp;&times;</span>
				<span class="close"
					onclick="document.getElementById('printConfModal').style.display='none'"
					style="color: blue; opacity: 1; float: right;">&nbsp;-</span>
			</div>
		</div>
		<div class="modal-body" style="color: black">

			<!-- start reject form -->
			<div id="commentForm1" style="display: none;">
				<RejectForm:form action="rejectFile" id="RejectForm" method="post"
					modelAttribute="RejectForm" class="form-group">
					<div class="row m-2">
						<div class="col-1">
							<label for="fileNum" class="col-form-label">File:</label>
						</div>
						<div class="col-11">
							<RejectForm:input type="text" path="fileNum" id="fileNum"
								readonly="true" class="form-control" />
						</div>
					</div>
					<div class="row m-2">
						<div class="col-3">
							<label for="reasons" class="col-form-label">Reason:</label>
						</div>
						<div class="col-8">
							<RejectForm:select path="reasons" id="reasons"
								class="form-control">
								<RejectForm:option class="form-control" value="">Select</RejectForm:option>
								<RejectForm:option class="form-control" value="Scanning Issue">Scanning Issue</RejectForm:option>
								<RejectForm:option class="form-control" value="Data Entry Issue">Data Entry Issue</RejectForm:option>
								<RejectForm:option class="form-control" value="Both">Both</RejectForm:option>
								<RejectForm:option class="form-control" value="Others">Others</RejectForm:option>
							</RejectForm:select>
						</div>
					</div>
					<div class="row">
						<div class="col-12">
							<RejectForm:textarea rows="4" id="comments" path="comments"
								class="form-control"
								placeholder="Enter comment with page number..." />
						</div>
					</div>
					<div class="row">
						<div class="col-12">
							<!-- some hidden field's -->
							<RejectForm:input type="hidden" path="userId" id="userId"
								value="${user}" readonly="true" />
							<RejectForm:input type="hidden" path="district" id="district"
								value="${district}" readonly="true" />
							<RejectForm:input type="hidden" path="type" id="type"
								value="${subDistrict}" readonly="true" />

						</div>
					</div>

					<div class="row" style="line-height: 5px;">
						<div class="col-sm-12">
							<div class="row" id="rejectFileSuccess"
								style="color: red; display: none;">
								<h5>File rejected (Now refreshing the page)...</h5>
							</div>
							<div class="row" id="rejectFileError"
								style="color: red; display: none;">
								<h5>Something wrong...</h5>
							</div>
						</div>
					</div>
					<div class="row col-12 text-center" id="loaderReject"
						style="display: none">
						<img width="100" height="100"
							src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
					</div>
					<div class="row">
						<div class="col-12 text-center">
							<input type="button" class="btn btn-primary" style="color: white"
								value="Reject File" onclick="rejectFile();">
						</div>
					</div>
				</RejectForm:form>
			</div>
			<!-- end reject form -->
			<!-- ApproveForm form start -->
			<div id="commentForm2" style="display: none">

				<ApproveForm:form action="approveFile" id="ApproveForm"
					method="POST" modelAttribute="ApproveForm" class="form-group">

					<label>File No.:</label>
					<ApproveForm:input type="text" path="fileNum" id="fileNumA"
						readonly="true" />
					<p>You want to approve this file:</p>


					<!-- some hidden field's -->
					<ApproveForm:input type="hidden" path="userId" id="userId"
						value="${user}" readonly="true" />
					<ApproveForm:input type="hidden" path="district" id="district"
						value="${district}" readonly="true" />
					<ApproveForm:input type="hidden" path="type" id="type"
						value="${subDistrict}" readonly="true" />


					<div class="row" style="line-height: 5px;">
						<div class="col-sm-12">
							<div class="row" id="approveFileSuccess"
								style="color: red; display: none;">
								<h5>Approve successfully (Now refreshing the page)...</h5>
							</div>
							<div class="col-sm-12" id="approveFileError"
								style="color: red; display: none;">
								<h5>Something wrong...</h5>
							</div>
						</div>
					</div>

					<div class="row col-12 text-center">
						<div id="loaderApprove" style="display: none">
							<img width="100" height="100"
								src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
						</div>
					</div>
					<div class="row">
						<div class="col-12 text-center">
							<input type="button" class="btn btn-primary" style="color: white"
								id="approveBtnBalod" value="Approve File"
								onclick="approveFile();">
						</div>
					</div>
				</ApproveForm:form>
			</div>
			<!-- ApproveForm form end -->

			<!-- add Page Forms start -->
			<div id="commentForm3" style="display: none">
				<form class="form-horizontal"
					action="${pageContext.request.contextPath}/addPage" method="POST"
					id="addPageForms" enctype="multipart/form-data">
					<div class="modal-body" style="border-radius: 3px;">
						<div class="row" style="line-height: 16px;">
							<div class="col-sm-12">
								<div class="row">
									<div class="col-sm-12">
										<div class="form-group" style="display: flex;">
											<label for="leaveTypeId" class="col-form-label">File
												No:</label> <input type="text" class="form-control" id="autoPPONo1"
												name="autoPPONo" style="margin-bottom: 5px;" readonly>
											<label for="leaveTypeId" class="col-form-label">Position
												of Page No:</label> <input type="text" class="form-control"
												id="pageNoAdd" name="pageNoAdd" style="margin-bottom: 5px;"
												required="required">

											<!-- hidden data -->
											<input type="hidden" class="form-control" id="district"
												name="district" value="${district}"> <input
												type="hidden" class="form-control" id="type" name="type"
												value="${subDistrict}">
										</div>
									</div>
								</div>
							</div>
						</div>
						<div class="row" style="line-height: 5px;">
							<div class="col-sm-12">
								<div class="form-group">
									<label for="toDate" class="col-form-label">File:</label> <input
										type="file" class="form-control" id="newPage" name="newPage"
										style="margin-bottom: 5px;">
								</div>
								<div class="row" id="addPageSuccess"
									style="color: red; display: none;">
									<h5>Page added successfully...</h5>
								</div>
								<div class="row" id="addPageSuccess2"
									style="color: red; display: none;">
									<h5>Sorry! You can't add file..</h5>
								</div>
								<div class="row" id="addPageError"
									style="color: red; display: none;">
									<h5>Something wrong(You can't add file in mid)...</h5>
								</div>
							</div>
						</div>
						<div class="row">
							<div class="col-12 text-center">
								<div id="loaderAdd" style="display: none">
									<img width="100" height="100"
										src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
								</div>
							</div>
						</div>
						<div class="row">
							<div class="col-sm-12 text-center">
								<input type="button" class="btn btn-danger"
									onclick="addPageSubmit();" id="btnSubmit" value="Add Page" />
							</div>
						</div>

					</div>
				</form>
			</div>
			<!-- add Page Forms end -->
			<!-- delete Page Forms start -->
			<div id="commentForm4" style="display: none">
				<form class="form-horizontal"
					action="${pageContext.request.contextPath}/deletePage" method="GET"
					id="deletePageForms">
					<div class="modal-body" style="">
						<c:if test="${not empty msg}">
							<div id="myModal" class="base-modal" style="display: block;">
							</div>
						</c:if>
						<div class="row" style="line-height: 5px;">
							<div class="col-sm-12">
								<div class="form-group">
									<label for="leaveTypeId" class="col-form-label">PPO No:</label>
									<input type="text" class="form-control" id="autoPPONo"
										name="autoPPONo" style="margin-bottom: 5px;" readonly>


									<label for="leaveTypeId" class="col-form-label">Page
										No:</label> <input type="text" class="form-control" id="pageNoDelete"
										name="pageNoDelete" style="margin-bottom: 5px;">

									<!-- hidden data -->
									<input type="hidden" class="form-control" id="districtDelete"
										name="districtDelete" value="${district}"> <input
										type="hidden" class="form-control" id="typeDelete"
										name="typeDelete" value="${subDistrict}">
								</div>
							</div>
						</div>

						<div class="row" id="deletePageSuccess"
							style="color: red; display: none;">
							<h5>Page deleted successfully...</h5>
						</div>
						<div class="row" id="deletePageError"
							style="color: red; display: none;">
							<h5>Something wrong...</h5>
						</div>


						<div class="row">

							<div class="col-12 text-center">

								<div id="loaderDelete" style="display: none">
									<img width="100" height="100"
										src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
								</div>
							</div>
						</div>
						<div class="row">
							<div class="col-12 text-center">
								<input type="button" onclick="applyDeletePage();"
									class="btn btn-danger" name="submit" value="Delete Page" />
							</div>
						</div>
					</div>
				</form>
			</div>
			<!-- delete Page Forms end -->
		</div>
		<!-- body -->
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

<c:if test="${not empty msg}">
	<div id="modal" class="modal" style="display: block;">
		<div class="modal-content">
			<div class="modal-header" style="background-color: #387403;">
				<span class="close"
					onclick="document.getElementById('modal').style.display='none'"
					style="color: #FFFFFF;">&times;</span>
				<p style="text-align: center; color: #ffffff;" class="h3"
					id="contentPara">${msg}</p>
			</div>
		</div>
	</div>
</c:if>

<div class="container">
	<div class="WelTxtSub">Verify ${subDistrict} Record</div>
	<div class="row">
		<div class="col-12">
			<p class="h5 font-weight-bold">Software Details:</p>
		</div>
	</div>

	<form id="BalodForm" action="retrieveBalod" method="POST"
		modelAttribute="BalodForm">
		<div class="row">
			<div class="col-lg-3 col-md-5 col-6">
				<label>File Id:</label> <input path="fileId" id="fileId"
					required="true" class="form-control" />
			</div>
			<div class="col-lg-3 col-md-5 col-6">
				<label>Financial Year</label> <select path="lots" name="lots"
					id="lots" class="form-control">
					<option value="">Select</option>
					<c:forEach var="lots" items="${lots}">
						<option value="${lots}">${lots}</option>
					</c:forEach>
				</select>
			</div>
			<c:if test="${uId eq 'root'}">
				<div class="col-lg-3 col-md-5 col-6">
					<label>Uploaded Date:</label> <input type="text" path="uploadDate"
						onkeyup="formateDOR('uploadDate')" id="uploadDate"
						class="form-control" placeholder="dd-mm-yyyy" maxlength="10" />
				</div>
			</c:if>
			<div class="col-lg-4 col-md-5 col-6">
				<label>Status:</label> <br> <select path="status" name="status"
					id="status">
					<option value="">Select</option>
					<option value="R">Reject By IGRS</option>
					<option value="P">Pending By IGRS(P)</option>

					<c:if test="${uId eq 'root'}">
						<option value="NR">Reject By NEEL(NR)</option>
						<option value="NP">Pending By Neel(NP)</option>
						<option value="PNL">Pending By Neel Bulk(P)</option>

					</c:if>
					<c:if test="${not empty uploadUser}">
						<option value="NR">Reject By NEEL</option>
					</c:if>
				</select>
			</div>
		</div>

		<div class="row mt-2">
			<div class="col-12">
				<p class="h5 font-weight-bold">
					Deed Details :<span
						style="margin: 0 auto; width: 30px; text-align: center; cursor: pointer;"
						onclick="retreiveBalod1();"><i class="fa fa-plus"
						aria-hidden="true"></i> </span>
				</p>
			</div>
		</div>
		<div id="hideDeedDetails" style="display: none;">
			<div class="row">
				<div class="col-lg-3 col-md-4 col-6">
					<label>Volume No.:</label> <input path="volumeNo" id="volumeNo"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Book No.:</label> <input path="bookNo" id="bookNo"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Document No.:</label> <input path="documentNo"
						id="documentNo" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Page From:</label> <input path="pageFrom" id="pageFrom"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Page To:</label> <input path="pageTo" id="pageTo"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="background: #dfd8d8;">
					<label>From Date Of Registration:</label> <input type="text"
						onkeyup="formateDOR('fromDateOfReg')" id="fromDateOfReg"
						class="form-control" placeholder="dd-mm-yyyy" maxlength="10"
						style="border: solid 1px;" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="background: #dfd8d8;">
					<label>To Date Of Registration:</label> <input type="text"
						onkeyup="formateDOR('toDateOfReg')" id="toDateOfReg"
						maxlength="10" placeholder="dd-mm-yyyy" class="form-control"
						style="border: solid 1px;" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Document Type:</label> <input path="documentType"
						id="documentType" required="true" class="form-control"
						list="documentTypeList" />
					<datalist id="documentTypeList">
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
					</datalist>
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Registration District:</label> <input
						path="registrationDistrict" id="registrationDistrict"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>SR Location:</label> <input path="srLocation"
						id="srLocation" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Revenue District:</label> <input path="revenueDistrict"
						id="revenueDistrict" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Market Value:</label> <input path="marketValue"
						id="marketValue" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Sale Value:</label> <input path="saleValue" id="saleValue"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Stamp Duty:</label> <input path="stampDuty" id="stampDuty"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Registration Fee:</label> <input path="registrationFee"
						id="registrationFee" required="true" class="form-control" />
				</div>
			</div>
		</div>
		<div class="row mt-3">
			<div class="col-12">
				<p class="h5 font-weight-bold">
					Property Details:<span
						style="margin: 0 auto; width: 30px; text-align: center; cursor: pointer;"
						onclick="retreiveBalod2();"><i class="fa fa-plus"
						aria-hidden="true"></i> </span>
				</p>
			</div>
		</div>
		<div id="hidePropertyDetails" style="display: none;">
			<div class="row">
				<div class="col-lg-3 col-md-4 col-6">
					<label>Tehsil:</label> <input path="tehsil" id="tehsil"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Area Type (NN/NP/NPP/Janpad):</label> <input path="areaType"
						id="areaType" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Village Name:</label> <input path="villageName"
						id="villageName" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Village Name (Hindi):</label> <input path="villageNameHindi"
						id="villageNameHindi"
						onkeypress="virtualKeyboard('villageNameHindi')" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Ward Name:</label><input path="wardName" id="wardName"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Ward Name (Hindi):</label> <input path="wardNameHindi"
						id="wardNameHindi" onkeypress="virtualKeyboard('wardNameHindi')"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Area Name:</label> <input path="areaName" id="areaName"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>House/Plot/Flat No.:</label> <input path="houseNo"
						id="houseNo" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Ward/ Halka No.:</label> <input path="halkaNo" id="halkaNo"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Village Code:</label><input path="villageCode"
						id="villageCode" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Khasra No.:</label> <input path="khasraNo" id="khasraNo"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Area:</label> <input path="area" id="area" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Area Units:</label> <input path="areaUnit" id="areaUnit"
						required="true" class="form-control" />
				</div>
			</div>
		</div>
		<div class="row mt-3">
			<div class="col-12">
				<p class="h5 font-weight-bold">
					Party 1 Details:<span
						style="margin: 0 auto; width: 30px; text-align: center; cursor: pointer;"
						onclick="retreiveBalod3();"><i class="fa fa-plus"
						aria-hidden="true"></i> </span>
				</p>
			</div>
		</div>
		<div id="hideParty1Details" style="display: none;">
			<div class="row">
				<div class="col-lg-3 col-md-4 col-6">
					<label>Party Type:</label> <input path="partyType1" id="partyType1"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Party Name:</label> <input path="partyName1" id="partyName1"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Party Name (Hindi):</label> <input path="partyName1Hindi"
						id="partyName1Hindi"
						onkeypress="virtualKeyboard('partyName1Hindi')" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Relative Type:</label> <input path="relativeType1"
						id="relativeType1" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Relative Name:</label> <input path="relativeName1"
						id="relativeName1" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Relative Name (Hindi):</label> <input
						path="relativeName1Hindi" id="relativeName1Hindi"
						onkeypress="virtualKeyboard('relativeName1Hindi')" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Pan/ Form 60,61/Aadhar:</label> <input path="panNo1"
						id="panNo1" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Sex:</label> <input path="sex1" id="sex1" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Caste:</label> <input path="caste1" id="caste1"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Address:</label> <input path="address1" id="address1"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label style="display: none">Address (Hindi):</label> <input
						path="address1Hindi" id="address1Hindi" style="display: none"
						onkeypress="virtualKeyboard('address1Hindi')" required="true"
						class="form-control" />
				</div>
			</div>
		</div>
		<div class="row mt-3">
			<div class="col-12">
				<p class="h5 font-weight-bold">
					Party 2 Details:<span
						style="margin: 0 auto; width: 30px; text-align: center; cursor: pointer;"
						onclick="retreiveBalod4();"><i class="fa fa-plus"
						aria-hidden="true"></i> </span>
				</p>
			</div>
		</div>
		<div id="hideParty2Details" style="display: none;">
			<div class="row">
				<div class="col-lg-3 col-md-4 col-6">
					<label>Party Type:</label> <input path="partyType2" id="partyType2"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Party Name:</label> <input path="partyName2" id="partyName2"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Party Name (Hindi):</label> <input path="partyName2Hindi"
						id="partyName2Hindi" required="true"
						onkeypress="virtualKeyboard('partyName2Hindi')"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Relative Type:</label> <input path="relativeType2"
						id="relativeType2" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Relative Name:</label> <input path="relativeName2"
						id="relativeName2" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Relative Name (Hindi):</label> <input
						path="relativeName2Hindi" id="relativeName2Hindi"
						onkeypress="virtualKeyboard('relativeName2Hindi')" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Pan/ Form 60,61/Aadhar:</label> <input path="panNo2"
						id="panNo2" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Sex:</label> <input path="sex2" id="sex2" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Caste:</label> <input path="caste2" id="caste2"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Address:</label><input path="address2" id="address2"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label style="display: none">Address (Hindi):</label> <input
						path="address2Hindi" id="address2Hindi" style="display: none"
						onkeypress="virtualKeyboard('address2Hindi')" required="true"
						class="form-control" />
				</div>
			</div>
		</div>
		<div class="row mt-4">
			<div class="col-12 text-center">
				<!-- hidden values -->
				<input type="hidden" path="district" name="district" id="district"
					value="${district}"> <input type="hidden"
					path="subDistrict" name="subDistrict" id="subDistrict"
					value="${subDistrict}"> <input type="hidden" path="status"
					name="status" id="status" value="A"> <input type="hidden"
					name="deleteButton" id="DeleteButton" value=${DeleteButton } />

				<div id="loaderG" style="display: none">
					<img width="100px" height="100px"
						src="${pageContext.request.contextPath}/staticResources/images/reload.gif">

				</div>
			</div>
		</div>
		<div class="row text-center m-3">
			<div class="col-12">
				<!-- button -->
				<input type="button" class="btn btn-primary" id="verifyPageCutton"
					onclick="retreiveBalod('verify');" value="Search">
			</div>
		</div>
			<div class="row">
				<h5 class="text-danger" id="totalRecordCount"></h5>
			</div>
	</form>

	<%-- <input
					type="hidden" name="deleteButton" id="DeleteButton"
					value=${DeleteButton } />
					<div id="loaderG" style="display: none">
						<img width="100" height="100"
							src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
					</div> <br> <input type="button" id="verifyPageCutton"
					class="btn btn-primary" style="width: 100px !important;"
					onclick="retreiveBalod('verify');" value="Search"></td>
			</tr>
		</table>
	</form> --%>
</div>

<br>
<div id="lotsNoteDiv" style="display: none;">

	<table class="table table-bordered responsive-font">
		<thead>
			<tr class="table-info">
				<th scope="col">#</th>
				<th scope="col">Financial Year</th>
				<th scope="col">Total Volumes</th>
				<th scope="col">Uploaded Volumes</th>
				<th scope="col">Total Files</th>
				<th scope="col">QC By IGRS</th>
				<!--  <th scope="col">Lots QC By IGRS</th> -->
			</tr>
		</thead>
		<tbody id="lotsNote">

		</tbody>
	</table>
</div>



<div id="missinglotsNote"></div>
<div id="missingFileIdDiv"
	style="width: 100% !important; overflow: scroll; display: inline-block;"></div>




<div id="lotsTable" style="display: none">
	<jsp:include page="lotsTable.jsp" />
</div>
<div id="volumeTable" style="display: none">
	<jsp:include page="volumeTable.jsp" />
</div>


<div id="allFilesTable" style="display: none">
	<jsp:include page="allFilesTable.jsp" />
</div>


<div id="id02" class="base-modal"
	style="display: none; z-index: 99999; margin: 0px; padding: 0px;">

	<!--      ------------------------------------------------------------------------------------
    	 ------------------------------------Start Update Form ------------------------------
    	------------------------------------------------------------------------------------
 -->
	<div class="container form-style-8" style="width: 1400px">

		<div class="row">
			<div class="col-11 text-center">
				<div class="WelTxtSub text-center">Update Record</div>

			</div>
			<div class="col-1">
				<a><button class="btn btn-danger float-right mr-1"
						onclick="closeUpdateForm();" style="cursor: pointer;">X</button></a>
			</div>
		</div>

		<BalodForm:form action="updateMetaData" id="BalodUpdateForm"
			method="POST" modelAttribute="BalodForm"
			enctype="multipart/form-data">
			<table class="table" id="updateMetaDataTable">
				<tr>
					<td colspan="4"><b>Software Details:</b></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">File Id:</label><br> <BalodForm:input
							path="fileId" id="fileId1" required="true" readonly="true" /></td>
					<td></td>
					<td></td>
					<td></td>
				</tr>
				<tr>
					<td colspan="4"><b>Deed Details:</b></td>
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
							Registration:</label><br> <BalodForm:input type="text"
							placeholder="dd-mm-yyyy" maxlength="10" path="dateOfRegistration"
							onkeyup="formateDOR('dateOfRegistration1')"
							id="dateOfRegistration1" required="true" /></td>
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
							list="areaTypes" id="areaType1" required="true"
							style="width: 130px;" /> <datalist id="areaTypes">
							<option value="NN">
							<option value="NP">
							<option value="NNP">
							<option value="JANPAD">
						</datalist></td>



					<td><label style="color: #567080;">Village Name:</label><br>
						<BalodForm:input path="villageName" id="villageName1"
							required="true" /></td>
					<td><label style="color: #567080;">Village Name
							(Hindi):</label><br> <BalodForm:input path="villageNameHindi"
							id="villageName1Hindi" required="true" /></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Ward Name:</label><br>
						<BalodForm:input path="wardName" id="wardName1" required="true" />
					</td>
					<td><label style="color: #567080;">Ward Name (Hindi):</label><br>
						<BalodForm:input path="wardNameHindi" id="wardName1Hindi"
							required="true" /></td>

					<td><label style="color: #567080;">Area Name:</label><br>
						<BalodForm:input path="areaName" id="areaName1" required="true" />
					</td>
					<td><label style="color: #567080;">House/Plot /Flat
							No.:</label><br> <BalodForm:input path="houseNo" id="houseNo1"
							required="true" /></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Ward/ Halka No.:</label><br>
						<BalodForm:input path="halkaNo" id="halkaNo1" required="true" />
					</td>
					<td><label style="color: #567080;">Village Code:</label><br>
						<BalodForm:input path="villageCode" id="villageCode1"
							required="true" /></td>

					<td><label style="color: #567080;">Khasra No.:</label><input
						type="checkbox" name="rejectCheckbox"
						style="width: 25px !important;" value="khasraNo1" /> <br> <BalodForm:input
							path="khasraNo" id="khasraNo1" required="true" /></td>
					<td><label style="color: #567080;">Area:</label><br> <BalodForm:input
							path="area" id="area1" required="true" /></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Area Units:</label><br>
						<BalodForm:input path="areaUnit" id="areaUnit1" required="true" />
					</td>
				</tr>
				<tr id="updateMetaDataTableTr">
					<td colspan="4"><b>Party 1 Details:</b></td>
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


						<BalodForm:input type="hidden" path="status" name="status"
							id="status1"></BalodForm:input> <BalodForm:input type="hidden"
							path="district" name="district" id="district1"
							value="${district}"></BalodForm:input> <BalodForm:input
							type="hidden" path="subDistrict" name="subDistrict"
							id="subDistrict1" value="${subDistrict}"></BalodForm:input> <input
						class="btn btn-success" style="width: 100px !important;"
						type="button" onclick="updateMetaData();" value="Update"></td>
				</tr>
			</table>
		</BalodForm:form>
	</div>
</div>


<!--      ------------------------------------------------------------------------------------
    	 ------------------------------------End Update Form ------------------------------
    	------------------------------------------------------------------------------------
 -->

<style>
#chooseStatus {
	background: cadetblue !important;
	width: 50% !important;
	border-radius: 5px !important;
	margin: 1% 23% !important;
	padding: 2% !important;
}

/* table:first-child td {
	width: 25%;
	border-top: 1px solid #e9ecef;
	padding: .75rem;
	vertical-align: top;
} */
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
	height: 245px;
	/* 	width: 500px; */
	/* margin: 10px 32%; */
	color: whitesmoke;
	border-radius: 20px;
}

/* #commentForm input {
	height: 35px;
	width: 125px;
	border-radius: 6px;
	margin: 5px;
	color: black;
} */

/* .form-style-8 input[type="date"] {
	width: 100%;
} */
.form-style-8 textarea {
	resize: vertical!;
	height: 70px;
}
</style>
<style>
.responsive-font {
	font-size: 1.1vw
}

@media screen and (min-width: 0px) and (max-width:757px) {
	.modal-content {
		width: 80% !important;
	}
	.responsive-font {
		font-size: 1.9vw
	}
}

.modal-content {
	background-color: #F1FEF8;
	margin: auto;
	padding: 20px;
	border: 1px solid #888;
	width: 40%;
}

/* The Close Button */
.close {
	color: #aaaaaa;
	float: right;
	font-size: 28px;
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

input[type="checkbox"], input[type="checkbox"]+label {
	cursor: pointer;
}

/* #recordTable tr>:nth-child(2) {
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
} */
#recordTable1 tr>:nth-child(2) {
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
}

#recordTable tr>:nth-child(2), #mainInnerTableVerify tr>:nth-child(1){
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
}

#recordTable tr {
	white-space: nowrap;
	overflow: hidden;
}

#recordTable1 tr {
	white-space: nowrap;
	overflow: hidden;
}

#recordTable tr>:last-child {
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
}

#mainInnerTableVerify tr>:last-child, #mainInnerTableRetrieve tr>:last-child
	{
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
}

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

#recordTable1 {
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

#confirmVirtualKeyboard1 {
	position: relative;
	left: 180px !important;
}

.col-12, .col-md-6 {
	padding-right: 0px !important;
}
<
</style>
<script>
	$("#fileTable #selectAll").click(function() {
		if ($("#fileTable #selectAll").is(':checked')) {
			$("#fileTable input[type=checkbox]").each(function() {
				$(this).prop("checked", true);
			});
		} else {
			$("#fileTable input[type=checkbox]").each(function() {
				$(this).prop("checked", false);
			});
		}
	});
</script>
<!-- VirtualKeyboard -->
<div id="confirmVirtualKeyboard" class="container"
	style="display: none;">
	<div class="row">
		<div class="col-5">
			<jsp:include page="virtualKeyboard.jsp" />
		</div>
		<div class="col-7 float-right">
			<button onclick="virtualKeyboardclose();" class="btn-danger">X</button>
		</div>
	</div>
</div>
<!-- end VirtualKeyboard -->
