
<%-- 
    Document   : Retrieve Records
    Author     : Preeti Rani
      mobile view >> done
--%>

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
	src="<c:url value='staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='staticResources/scripts/table.min.js'/>"></script>

<div id="id01" class="base-modal"
	style="z-index: 99999; margin: 0px; padding-top: 0px;">


	<div class="row p-3 text-center" style="background: orange;">
		<div class="col-12">
			<p
				style="font-family: cambria; font-size: 18px; color: #ffffff; display: inline;">Total
				Pages</p>
			<input type="text" id="notePage" readonly style="width: 50px">
			<!-- <button class="btn btn-primary" id="preButNote"
				onclick="nexPre('noteDiv','pre');">Previous</button>
			<select style="width: 70px; height: 25px;" id="notePage"
				onchange="getPage('notePage','self');"></select>
			<button class="btn btn-primary" id="nexButNote"
				onclick="nexPre('noteDiv','nex');">Next</button> -->
			<a onclick="document.getElementById('id01').style.display='none'"
				style="font-size: 26px;"><span
				style="float: right; color: black; margin-top: -1%; margin-right: 11px;"><b
					onclick="closeUpdateForm1();">X</b></span></a>
		</div>
	</div>
	<div class="row" id="pdfDiv" style="display: none;">
		<div id=""
			class="base-modal-content base-card-8 base-animate-zoom col-12"
			style="float: left; width: 100% !important; height: 100%;"></div>
	</div>

	<div class="row" id="metadataDiv" style="display: none;">
		<!-- update by @Ankush  -->
		<div id="" class="base-animate-zoom base-card-8 col-md-6 col-12"
			style="float: left; overflow: scroll; max-height: 600px; padding-right: 0px !important;"></div>

		<div id="updateDiv"
			class="base-modal-content base-card-8 base-animate-zoom col-md-6 col-12"
			style="float: right; overflow: scroll; max-height: 600px; padding-left: 20px !important;">
			<BalodForm:form class="mx-3" action="updateMetaData"
				id="BalodUpdateForm1" method="POST" modelAttribute="BalodForm"
				enctype="multipart/form-data">
				<table id="updateMetaDataTable1">
					<tr>
						<td colspan="4"><b>Software Details:</b></td>
					</tr>
					<tr>
						<td><label style="color: #567080;">File Id:</label><br>
							<BalodForm:input path="fileId" id="fileId1" required="true"
								readonly="true" /></td>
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
						<td><label style="color: #567080;">Page To:</label><br>
							<BalodForm:input path="pageTo" id="pageTo1" required="true" /></td>
						<td><label style="color: #567080;">Date Of
								Registration:</label><br> <BalodForm:input type="text"
								path="dateOfRegistration"
								onkeyup="formateDOR('dateOfRegistration1')"
								id="dateOfRegistration1" required="true" /></td>
						<td><label style="color: #567080;">Document Type:</label><br>

							<BalodForm:input path="documentType" id="documentType1"
								list="documentType11" /> 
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
						<td style="display: none;" ><label style="color: #567080;">Market Value:</label><br>
							<BalodForm:input path="marketValue" id="marketValue1"
								required="true" /></td>
						<td style="display: none;"><label style="color: #567080;">Sale Value:</label><br>
							<BalodForm:input path="saleValue" id="saleValue1" required="true" /></td>
					</tr>
					<tr>
						<td style="display: none;"><label style="color: #567080;">Stamp Duty:</label><br>
							<BalodForm:input path="stampDuty" id="stampDuty1" required="true" /></td>
						<td style="display: none;"><label style="color: #567080;">Registration Fee:</label><br>
							<BalodForm:input path="registrationFee" id="registrationFee1"
								required="true" /></td>
					</tr>
					<tr>
						<td colspan="4"><b>Property Details:</b></td>
					</tr>
					<tr>
						<td><label style="color: #567080;">Tehsil:</label><br> <BalodForm:input
								path="tehsil" id="tehsil1" required="true" /></td>
						<td style="display: none;"><label style="color: #567080;">Area Type
								(NN/NP/NPP/Janpad):</label><br> <BalodForm:input path="areaType"
								id="areaType1" required="true" style="width: 130px;" /></td>
						<td><label style="color: #567080;">Village Name:</label><br>
							<BalodForm:input path="villageName" id="villageName1"
								required="true" /></td>
						<td><label style="color: #567080;">Village Name
								(Hindi):</label><br> <BalodForm:input path="villageNameHindi"
								id="villageName1Hindi" name="villageName1Hindi" required="true" /></td>
					</tr>
					<tr>
						<td style="display: none;"><label style="color: #567080;">Ward Name:</label><br>
							<BalodForm:input path="wardName" id="wardName1" required="true" />
						</td>
						<td style="display: none;"><label style="color: #567080;">Ward Name (Hindi):</label><br>
							<BalodForm:input path="wardNameHindi" id="wardName1Hindi"
								required="true" /></td>

						<td style="display: none;"><label style="color: #567080;">Area Name:</label><br>
							<BalodForm:input path="areaName" id="areaName1" required="true" />
						</td>
						<td ><label style="color: #567080;">House No./Plot
								No./Flat No.:</label><br> <BalodForm:input path="houseNo"
								id="houseNo1" required="true" /></td>
								<td><label style="color: #567080;">Ward/ Halka No.:</label><br>
							<BalodForm:input path="halkaNo" id="halkaNo1" required="true" />
						</td>
						<td><label style="color: #567080;">Khasra No.:</label><br><BalodForm:input
								path="khasraNo" id="khasraNo1" required="true" /></td>
								
					</tr>
					<tr>
						
						<td style="display: none;"><label style="color: #567080;">Village Code:</label><br>
							<BalodForm:input path="villageCode" id="villageCode1"
								required="true" /></td>

						
						<td style="display: none;"><label style="color: #567080;">Area:</label><br> <BalodForm:input
								path="area" id="area1" required="true" /></td>
					</tr>
					<tr>
						<td style="display: none;"><label style="color: #567080;">Area Units:</label><br>
							<BalodForm:input path="areaUnit" id="areaUnit1" required="true" />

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
							</div> <!-- end VirtualKeyboard --></td>
					</tr>
					<tr id="updateMetaDataTableTr1">
						<td colspan="4"><b>Party 1 Details:</b> <label for="addNewParty1" class="h4 font-weight-bold" style="cursor: pointer;" onclick="incrementParty1()">+</label> </td>
					</tr>
					<tr>
						<td colspan="4" align="center"><br> <BalodForm:input
								type="hidden" path="location" name="location" id="fileLocation1" />
							<BalodForm:input type="hidden" path="sno" name="sno" id="sno1"></BalodForm:input>
							<BalodForm:input type="hidden" path="uploadDate"
								name="uploadDate" id="uploadDate1"></BalodForm:input> <BalodForm:input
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
	<div id="updateDiv"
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


<div id="authModal" class="modal mt-4" style="display: none;">
	<div class="modal-content bg-success w-50 h-25">
		<div class="modal-header" style="display: contents;">
			<span class="close text-white"
				onclick="document.getElementById('authModal').style.display='none'">&times;</span>
			<p class="h3 text-center text-white" id="authContentPara"></p>
		</div>
	</div>
</div>


<div id="authModalDes" class="modal mt-4" style="display: none;">
	<div class="modal-content bg-success w-50 h-25">
		<div class="modal-header" style="display: contents;">
			<span class="close text-white" onclick="closePrintWindow();">&times;</span>
			<p class="h3 text-center text-white" id="authContentParag"></p>
		</div>
	</div>
</div>


<div id="confModal" class="base-modal mt-3" style="display: none;">
	<div id="div"
		class="base-modal-content base-card-8 base-animate-zoom text-center h-25 w-50"
		style="margin-left: 27%;">
		<p class="h3" style="font-family: cambria; text-align: center;">
			<br>Are you sure about Updating of this record ?
		</p>
		<br>
		<button class="btn btn-success"
			onclick="document.getElementById('BalodUpdateForm').submit();">
			<p class="h5 text-center text-white font-weight-bold">OK</p>
		</button>
		<button class="btn btn-danger ml-3"
			onclick="document.getElementById('confModal').style.display='none'">
			<p class="h5 text-center text-white font-weight-bold"
				onclick="document.getElementById('confModal').style.display='none'">
				Cancel</p>
		</button>
	</div>
</div>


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
					style="color: blue; opacity: 1">&nbsp-</span>
			</div>
		</div>
		<div class="modal-body" style="color: black">
			<table class="table table-responsive">
				<tr>
					<td align="center">
						<div id="commentForm1" style="display: none">

							<RejectForm:form action="rejectFile" id="RejectForm"
								method="post" modelAttribute="RejectForm">

								<label>File</label>
								<RejectForm:input type="text" path="fileNum" id="fileNum"
									readonly="true" />&nbsp&nbsp&nbsp
								 <label>Page</label>
								<RejectForm:textarea rows="4" cols="52" maxlength="500"
									minlength="100" id="comments" path="comments"
									placeholder="Enter comment with page number..."
									style="margin-bottom: 5px; height: auto;border-radius: 5px;
                                                    color: black;" />
								<br>
								<RejectForm:input type="hidden" path="userId" id="userId"
									value="${uId}" style="width: 45px;" readonly="true" />
								<br>
								<RejectForm:input type="hidden" path="district" id="district"
									value="Balod" style="width: 45px;" readonly="true" />
								<RejectForm:input type="hidden" path="type" id="type"
									value="SubDistrict" style="width: 45px;" readonly="true" />
								<input type="button" class="btn btn-primary"
									style="color: white" value="Reject File"
									onclick="rejectFile();">
							</RejectForm:form>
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
									value="${uId}" style="width: 45px;" readonly="true" />
								<ApproveForm:input type="hidden" path="district" id="district"
									value="Balod" style="width: 45px;" readonly="true" />
								<ApproveForm:input type="hidden" path="type" id="type"
									value="SubDistrict" style="width: 45px;" readonly="true" />
								<input type="button" class="btn btn-primary"
									style="color: white" value="Approve File"
									onclick="approveFile();">
							</ApproveForm:form>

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
														<input type="hidden" class="form-control" id="district"
															name="district" value="Balod"> <input
															type="hidden" class="form-control" id="type" name="type"
															value="subDistrict" style="margin-bottom: 5px;">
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
											<div class="row" id="addPageError"
												style="color: red; display: none; margin: 5px 0px 20px;">
												<h5>Something wrong...</h5>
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
													name="districtDelete" value="Balod"> <input
													type="hidden" class="form-control" id="typeDelete"
													name="typeDelete" value="subDistrict"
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
													style="float: right; margin-right: 30%;"
													value="Delete Page" />
											</div>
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

<!-- mobile view done -->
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
				<p class="h3 text-center text-white" id="contentPara">${msg}</p>
			</div>
		</div>
	</div>
</c:if>

<div id="modal1" class="modal1" style="display: none;">
	<div class="modal-content1">
		<div class="modal-header1" style="background-color: #387403;">
			<span class="close"
				onclick="document.getElementById('modal1').style.display='none'"
				style="color: #FFFFFF;">&times;</span>
			<p class="h3 text-center text-white" id="contentPara1">${msg}</p>
		</div>
	</div>
</div>



<!-- edit by Ankush for mobile view-->
<div class="container">
	<div class="row">
		<div class="col-12">
			<p class="h3 text-center font-weight-bold">Retrieve
				${subDistrict} Record</p>
		</div>
	</div>
	<div class="row">
		<div class="col-12">
			<p class="h5 font-weight-bold">Software Details:</p>
		</div>
	</div>
	<form id="BalodForm" action="retrieveBalod" method="POST"
		class="form-group">
		<div class="row">
			<div class="col-lg-4 col-md-5 col-6">
				<label>File Id:</label> <input id="fileId" required="true"
					class="form-control" />
			</div>


			<div class="col-lg-4 col-md-5 col-6">
				<label>Financial Year</label> <select path="lots" name="lots"
					id="lots" class="form-control">
					<option value="">Select</option>
					<c:forEach var="lots" items="${lots}">
						<option value="${lots}">${lots}</option>
					</c:forEach>
				</select>
			</div>


			<div class="col-lg-4 col-md-5 col-6">
				<label for="verifiedBy">Verified By :</label> <select
					name="verifiedBy" id="verifiedBy" class="form-control">
					<option value="">Select</option>
					<c:forEach items="${verifiedUser }" var="verifiedBy">
						<option value="${verifiedBy }">${verifiedBy }</option>
					</c:forEach>

					<c:if test="${uId eq 'root'}">
						<option value="NEEL">NEEL</option>
						<option value="root">root</option>
						<option value="-">-</option>
					</c:if>
				</select>
			</div>
			<!-- <div class="col-lg-4 col-md-5 col-6" style="display: none;">
				<label>Uploaded Date:</label> <input type="date" path="uploadDate"
					id="uploadDate" class="form-control" /> -->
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
					<label>Volume No.:</label> <input id="volumeNo" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Book No.:</label> <input id="bookNo" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Document No.:</label> <input id="documentNo" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Page From:</label> <input id="pageFrom" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Page To:</label> <input id="pageTo" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>From Date Of Registration</label> <input type="text"
						onkeyup="formateDOR('fromDateOfReg')" id="fromDateOfReg"
						class="form-control" placeholder="dd-mm-yyyy" maxlength="10" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>To Date Of Registration:</label> <input
						placeholder="dd-mm-yyyy" maxlength="10" type="text"
						onkeyup="formateDOR('toDateOfReg')" id="toDateOfReg"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Document Type:</label> <input id="documentType"
						required="true" class="form-control" list="documentTypeList" />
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
						id="registrationDistrict" required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>SR Location:</label> <input id="srLocation" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Revenue District:</label> <input id="revenueDistrict"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Market Value:</label> <input id="marketValue"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Sale Value:</label> <input id="saleValue" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Stamp Duty:</label> <input id="stampDuty" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Registration Fee:</label> <input id="registrationFee"
						required="true" class="form-control" />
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
					<label>Tehsil:</label> <input id="tehsil" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Area Type (NN/NP/NPP/Janpad):</label> <input id="areaType"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Village Name:</label> <input id="villageName"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Village Name (Hindi):</label> <input id="villageNameHindi"
						onkeypress="virtualKeyboard('villageNameHindi')" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Ward Name:</label><input id="wardName" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Ward Name (Hindi):</label> <input id="wardNameHindi"
						onkeypress="virtualKeyboard('wardNameHindi')" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Area Name:</label> <input id="areaName" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>House No./Plot No./Flat No.:</label> <input id="houseNo"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Ward/ Halka No.:</label> <input id="halkaNo" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Village Code:</label><input id="villageCode" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Khasra No.:</label> <input id="khasraNo" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Area:</label> <input id="area" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Area Units:</label> <input id="areaUnit" required="true"
						class="form-control" />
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
					<label>Party Type:</label> <input id="partyType1" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Party Name:</label> <input id="partyName1" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Party Name (Hindi):</label> <input id="partyName1Hindi"
						onkeypress="virtualKeyboard('partyName1Hindi')" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Relative Type:</label> <input id="relativeType1"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Relative Name:</label> <input id="relativeName1"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Relative Name (Hindi):</label> <input
						id="relativeName1Hindi"
						onkeypress="virtualKeyboard('relativeName1Hindi')" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Pan/ Form 60,61/Aadhar:</label> <input id="panNo1"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Sex:</label> <input id="sex1" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Caste:</label> <input id="caste1" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Address:</label> <input id="address1" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label style="display: none">Address (Hindi):</label> <input
						id="address1Hindi" style="display: none"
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
					<label>Party Type:</label> <input id="partyType2" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Party Name:</label> <input id="partyName2" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Party Name (Hindi):</label> <input id="partyName2Hindi"
						required="true" onkeypress="virtualKeyboard('partyName2Hindi')"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Relative Type:</label> <input id="relativeType2"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Relative Name:</label> <input id="relativeName2"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Relative Name (Hindi):</label> <input
						id="relativeName2Hindi"
						onkeypress="virtualKeyboard('relativeName2Hindi')" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6">
					<label>Pan/ Form 60,61/Aadhar:</label> <input id="panNo2"
						required="true" class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Sex:</label> <input id="sex2" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Caste:</label> <input id="caste2" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label>Address:</label><input id="address2" required="true"
						class="form-control" />
				</div>
				<div class="col-lg-3 col-md-4 col-6" style="display: none">
					<label style="display: none">Address (Hindi):</label> <input
						id="address2Hindi" style="display: none"
						onkeypress="virtualKeyboard('address2Hindi')" required="true"
						class="form-control" />
				</div>
			</div>
		</div>
		<div class="row mt-4">
			<div class="col-12 text-center">
				<!-- hidden values -->
				<input type="hidden" name="district" id="district"
					value="${district}"> <input type="hidden"
					name="subDistrict" id="subDistrict" value="${subDistrict}">
				<input type="hidden" name="status" id="status" value="A"> <input
					type="hidden" name="deleteButton" id="DeleteButton"
					value=${DeleteButton } />

				<div id="loaderG" style="display: none">
					<img width="100px" height="100px"
						src="${pageContext.request.contextPath}/staticResources/images/reload.gif">
				</div>

				<!-- button -->
				<input type="button" class="btn btn-primary "
					onclick="retreiveBalod('retrieve');" value="Search">
			</div>

		</div>
	</form>
</div>
<!-- end container -->
<div id="lotsNoteDiv" style="display: none;">

	<table class="table table-bordered">
		<thead>
			<tr class="table-info responsive-font">
				<th scope="col">#</th>
				<th scope="col">Financial Year</th>
				<th scope="col">Total Volumes</th>
				<th scope="col">Approved Volumes</th>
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


<div id="lotsTable" style="display: none">
	<jsp:include page="lotsTable.jsp" />
</div>

<div id="volumeTable" style="display: none">
	<jsp:include page="volumeTable.jsp" />
</div>

<div id="allFilesTable" style="display: none">
	<jsp:include page="allFilesTableRetrievePage.jsp" />
</div>



<!-- end form -->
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

		<!-- update  form -->
		<BalodForm:form action="updateMetaData" id="BalodUpdateForm"
			method="POST" modelAttribute="BalodForm"
			enctype="multipart/form-data" class="form-group">

			<div class="row">
				<div class="col-12">
					<p class="h5 font-weight-bold">Software Details:</p>
				</div>
			</div>
			<table class="table" id="updateMetaDataTable">
				<tr>
				</tr>
				<tr>
					<td><label style="color: #567080;">File Id:</label><br> <BalodForm:input
							path="fileId" id="fileId1" required="true" readonly="true" /></td>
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
							Registration:</label><br> <BalodForm:input type="text"
							path="dateOfRegistration" id="dateOfRegistration1"
							required="true" /></td>
					<td><label style="color: #567080;">Document Type:</label><br>
						<BalodForm:input path="documentType" id="documentType1"
							required="true" list="documentType11" /> <datalist
							id="documentType11">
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
						<BalodForm:input path="saleValue" id="saleValue1" required="true" /></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Stamp Duty:</label><br>
						<BalodForm:input path="stampDuty" id="stampDuty1" required="true" /></td>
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
							id="areaType1" required="true" /></td>
					<td><label style="color: #567080;">Village Name:</label><br>
						<BalodForm:input path="villageName" id="villageName1"
							required="true" /></td>
					<td><label style="color: #567080;">Village Name
							(Hindi):</label><br> <BalodForm:input path="villageNameHindi"
							id="villageName1Hindi"
							onkeypress="virtualKeyboard1('villageName1Hindi')"
							required="true" /></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Ward Name:</label><br>
						<BalodForm:input path="wardName" id="wardName1" required="true" />
					</td>
					<td><label style="color: #567080;">Ward Name (Hindi):</label><br>
						<BalodForm:input path="wardNameHindi" id="wardName1Hindi"
							onkeypress="virtualKeyboard1('wardName1Hindi')" required="true" /></td>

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

					<td><label style="color: #567080;">Khasra No.:</label><br>
						<BalodForm:input path="khasraNo" id="khasraNo1" required="true" />
					</td>
					<td><label style="color: #567080;">Area:</label><br> <BalodForm:input
							path="area" id="area1" required="true" /></td>
				</tr>
				<tr>
					<td><label style="color: #567080;">Area Units:</label><br>
						<BalodForm:input path="areaUnit" id="areaUnit1" required="true" />
						<!-- VirtualKeyboard -->
						<div id="confirmVirtualKeyboard1" class="container"
							style="display: none;">
							<div class="row">
								<div class="col-5">
									<jsp:include page="virtualKeyboard.jsp" />
								</div>

								<div class="col-2" style="position: relative; left: 195px;">
									<input
										onclick="document.getElementById('confirmVirtualKeyboard1').style.display = 'none';"
										class="btn-sm btn-danger" value="X"
										style="max-width: 30px; cursor: pointer;">
								</div>
							</div>
						</div> <!-- end VirtualKeyboard --></td>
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
							type="hidden" path="verifiedBy" name="verifiedBy"
							id="verifiedBy1"></BalodForm:input> <BalodForm:input
							type="hidden" path="verifiedDate" name="verifiedDate"
							id="verifiedDate1"></BalodForm:input> <BalodForm:input
							type="hidden" path="uploadedBy" name="uploadedBy"
							id="uploadedBy1"></BalodForm:input> <BalodForm:input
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
						class="btn btn-success w-25" style="width: 100px !important;"
						id="updateMetaDataButton" type="button"
						onclick="updateMetaData();" value="Update"></td>
				</tr>

			</table>
		</BalodForm:form>
	</div>
</div>

<!-- end container update form -->
<!-- ------------------------------------------------------------------------------------
    	 ------------------------------------End Update Form ------------------------------
    	------------------------------------------------------------------------------------
 -->

<style>
/* table:first-child td {
	width: 25%;
} */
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

.scrollit {
	overflow: scroll;
	height: 100px;
}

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

/* .form-style-8 input[type="text"], .form-style-8 input[type="date"] {
	width: 100%;
} */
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
	padding: 10px;
	border: 1px solid #888;
	width: 33%;
	top: 20px;
	height: 110px;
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

#recordTable tr>:nth-child(3), #mainInnerTableRetrieve tr>:nth-child(2)
	{
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
}

#recordTable tr>:last-child {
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

#recordTable1 tr>:nth-child(2) {
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
}

#recordTable1 tr {
	white-space: nowrap;
	overflow: hidden;
}

#recordTable1 tr>:last-child, #mainInnerTableRetrieve tr>:last-child {
	background-color: #00BFFF;
	left: 0;
	z-index: 1;
	position: sticky;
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

#confirmVirtualKeyboard1 {
	position: relative;
	left: 400px !important;
}

input::-webkit-calendar-picker-indicator {
  display: none;
}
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
