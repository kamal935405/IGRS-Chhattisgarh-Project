<%-- 
    Document   : Upload File
    Created on : 30-04-2021
    Author     : Preeti Rani
      mobile view >> done
--%>

<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://www.springframework.org/tags/form"
	prefix="BalodForm"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/virtualKeyboard.js'/>"></script>

<style>
.btn {
	padding: 0px;
}
</style>


<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content w-50">
			<div class="base-container text-center">
				<br>
				<h4 class="h4 text-center">${msg}</h4>
				<button class="btn btn-success"
					onclick="document.getElementById('myModal').style.display='none'">
					<p class="h6 text-center">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>

<div id="confModal" class="base-modal mt-4" style="display: none;">
	<div id="div"
		class="base-modal-content base-card-8 base-animate-zoom text-center h-25">
		<p class="h3 text-center">
			<br>Are you sure about uploading of this record ?
		</p>
		<br>
		<button class="btn btn-lg btn-success  font-weight-bold"
			onclick="document.getElementById('BalodForm').submit();">OK
		</button>
		<button class="btn btn-lg btn-danger ml-3  font-weight-bold"
			onclick="document.getElementById('confModal').style.display='none'">
			Cancel</button>
	</div>
</div>


<div class="container">

	<div class="row">
		<div class="col-12">
			<h4 class="h4 text-center font-weight-bold">Upload
				${subDistrict} Record</h4>
		</div>
	</div>
	<div class="row">
		<div class="col-12">
			<p class="h5 font-weight-bold">Software Details:</p>
		</div>
	</div>

	<BalodForm:form action="upload" id="BalodForm" method="POST"
		modelAttribute="BalodForm" enctype="multipart/form-data"
		class="form-group">

		<div class="row">
			<div class="col-lg-4 col-md-5 col-6">
				<label>File Id:</label>
				<BalodForm:input path="fileId" id="fileId" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-4 col-md-5 col-6">
				<label for="Amount">Choose Pdf File:</label><input type="file"
					name="file" id="file" class="form-control" />
			</div>
		</div>
		<div class="row">
			<div class="col-12">
				<p class="h5 font-weight-bold">Deed Details</p>
			</div>
		</div>
		<div class="row">
			<div class="col-lg-3 col-md-4 col-6">
				<label>Volume No.:</label>
				<BalodForm:input path="volumeNo" id="volumeNo" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Book No.:</label>
				<BalodForm:input path="bookNo" id="bookNo" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Document No.:</label>
				<BalodForm:input path="documentNo" id="documentNo" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Page From:</label>
				<BalodForm:input path="pageFrom" id="pageFrom" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Page To:</label>
				<BalodForm:input path="pageTo" id="pageTo" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Date Of Registration:</label>
				<BalodForm:input type="date" path="dateOfRegistration"
					id="dateOfRegistration" required="true" class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Document Type:</label>
				<BalodForm:input path="documentType" id="documentType"
					required="true" class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Registration District:</label>
				<BalodForm:input path="registrationDistrict"
					id="registrationDistrict" required="true" class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>SR Location:</label>
				<BalodForm:input path="srLocation" id="srLocation" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Revenue District:</label>
				<BalodForm:input path="revenueDistrict" id="revenueDistrict"
					required="true" class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Market Value:</label>
				<BalodForm:input path="marketValue" id="marketValue" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Sale Value:</label>
				<BalodForm:input path="saleValue" id="saleValue" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Stamp Duty:</label>
				<BalodForm:input path="stampDuty" id="stampDuty" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Registration Fee:</label>
				<BalodForm:input path="registrationFee" id="registrationFee"
					required="true" class="form-control" />
			</div>
		</div>
		<div class="row mt-3">
			<div class="col-12">
				<p class="h5 font-weight-bold">Property Details:</p>
			</div>
		</div>
		<div class="row">
			<div class="col-lg-3 col-md-4 col-6">
				<label>Tehsil:</label>
				<BalodForm:input path="tehsil" id="tehsil" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Area Type (NN/NP/NPP/Janpad):</label>
				<BalodForm:input path="areaType" id="areaType" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Village Name:</label>
				<BalodForm:input path="villageName" id="villageName" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Village Name (Hindi):</label>
				<BalodForm:input path="villageNameHindi" id="villageNameHindi"
					required="true" onkeypress="virtualKeyboard('villageNameHindi')"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Ward Name:</label>
				<BalodForm:input path="wardName" id="wardName" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Ward Name (Hindi):</label>
				<BalodForm:input path="wardNameHindi" id="wardNameHindi"
					required="true" onkeypress="virtualKeyboard('wardNameHindi')"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Area Name:</label>
				<BalodForm:input path="areaName" id="areaName" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>House No./Plot No./Flat No.:</label>
				<BalodForm:input path="houseNo" id="houseNo" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Ward/ Halka No.:</label>
				<BalodForm:input path="halkaNo" id="halkaNo" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Village Code:</label>
				<BalodForm:input path="villageCode" id="villageCode" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Khasra No.:</label>
				<BalodForm:input path="khasraNo" id="khasraNo" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Area:</label>
				<BalodForm:input path="area" id="area" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Area Units:</label>
				<BalodForm:input path="areaUnit" id="areaUnit" required="true"
					class="form-control" />
			</div>
		</div>
		<div class="row mt-3">
			<div class="col-12">
				<p class="h5 font-weight-bold">Party 1 Details:</p>
			</div>
		</div>

		<div class="row">
			<div class="col-lg-3 col-md-4 col-6">
				<label>Party Type:</label>
				<BalodForm:input path="partyType1" id="partyType1" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Party Name :</label>
				<BalodForm:input path="partyName1" id="partyName1" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Party Name (Hindi):</label>
				<BalodForm:input path="partyName1Hindi" id="partyName1Hindi"
					onkeypress="virtualKeyboard('partyName1Hindi')" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Relative Type:</label>
				<BalodForm:input path="relativeType1" id="relativeType1"
					required="true" class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Relative Name:</label>
				<BalodForm:input path="relativeName1" id="relativeName1"
					required="true" class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Relative Name (Hindi):</label>
				<BalodForm:input path="relativeName1Hindi" id="relativeName1Hindi"
					onkeypress="virtualKeyboard('relativeName1Hindi')" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Pan/ Form 60,61/Aadhar:</label>
				<BalodForm:input path="panNo1" id="panNo1" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Sex:</label>
				<BalodForm:input path="sex1" id="sex1" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Caste:</label>
				<BalodForm:input path="caste1" id="caste1" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Address:</label>
				<BalodForm:input path="address1" id="address1" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6" style="display:none">
				<label>Address (Hindi):</label>
				<BalodForm:input path="address1Hindi" id="address1Hindi"
					value="ना" required="true"
					class="form-control" />
			</div>
		</div>
		<div class="row mt-3">
			<div class="col-12">
				<p class="h5 font-weight-bold">Party 2 Details:</p>
			</div>
		</div>

		<div class="row">
			<div class="col-lg-3 col-md-4 col-6">
				<label>Party Type:</label>
				<BalodForm:input path="partyType2" id="partyType2" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Party Name :</label>
				<BalodForm:input path="partyName2" id="partyName2" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Party Name (Hindi):</label>
				<BalodForm:input path="partyName2Hindi" id="partyName2Hindi"
					onkeypress="virtualKeyboard('partyName2Hindi')" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Relative Type:</label>
				<BalodForm:input path="relativeType2" id="relativeType2"
					required="true" class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Relative Name:</label>
				<BalodForm:input path="relativeName2" id="relativeName2"
					required="true" class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Relative Name (Hindi):</label>
				<BalodForm:input path="relativeName2Hindi" id="relativeName2Hindi"
					onkeypress="virtualKeyboard('relativeName2Hindi')" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Pan/ Form 60,61/Aadhar:</label>
				<BalodForm:input path="panNo2" id="panNo2" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Sex:</label>
				<BalodForm:input path="sex2" id="sex2" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Caste:</label>
				<BalodForm:input path="caste2" id="caste2" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6">
				<label>Address:</label>
				<BalodForm:input path="address2" id="address2" required="true"
					class="form-control" />
			</div>
			<div class="col-lg-3 col-md-4 col-6" style="display:none">
				<label>Address (Hindi):</label>
				<BalodForm:input path="address2Hindi" id="address2Hindi" value="ना"
					 required="true"
					class="form-control" />
			</div>
		</div>
		<div class="row mt-4">
			<div class="col-12 text-center">

				<!-- hidden values -->
				<input type="hidden" name="fileLocation" id="fileLocation" value="1">
				<BalodForm:input type="hidden" path="district" name="district"
					id="district" value="${district}"></BalodForm:input>
				<BalodForm:input type="hidden" path="subDistrict" name="subDistrict"
					id="subDistrict" value="${subDistrict}"></BalodForm:input>


				<!-- button -->
				<input type="button" class="btn btn-success"
					onclick="document.getElementById('confModal').style.display='block'"
					value="Upload">

			</div>
		</div>
	</BalodForm:form>


</div>
<!-- end container -->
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
