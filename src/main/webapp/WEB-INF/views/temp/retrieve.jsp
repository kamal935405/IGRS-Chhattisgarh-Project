<%-- 
    Document   : retrieve for data entry
--%>


<%@ taglib uri="http://www.springframework.org/tags/form" prefix="upf1Form"%>
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>

<%@ taglib uri="http://www.springframework.org/tags/form" prefix="up1Form"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<link rel="stylesheet" href="<c:url value='staticResources/styleSheets/tableManager.css'/>"/>
<script type="text/javascript" src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript" src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/dataEntryFile.js'/>"></script>

<script type="text/javascript">
	var request,accountNo;
	 var   fields = 0;
     var   fields1 = 0;
     $(document).ready(function() 
 			{
 				$('#recordTable').DataTable({
 					"pagingType":"full_numbers",
 					"ordering": false
 				});
 			});
	
    </script>
<script type="text/javascript">
      
    </script>  
<jsp:include page="../tiles/userUploadSubMenu.jsp" />
<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content" style="width: 40%;">
			<div class="base-container">
				<p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="confBtn" style="margin-left: 45%; background-color: #009ee5; color: #ffffff;" onclick="document.getElementById('myModal').style.display='none'">
				<p class="h6" style="text-align: center;">OK</p></button>
      		
      		
      		</div>
		</div>
	</div>
</c:if>

<div id="jsModal" class="base-modal" style="display: none;">
	<div class="base-modal-content" style="width: 50%;">
		<div class="base-container">
			<p class="h4" style="text-align: center; font-family: cambria math;" id="jsMsg"></p>
			<button class="confBtn" style="margin-left: 45%; background-color: green; color: #ffffff;" onclick="document.getElementById('jsModal').style.display='none'"><p class="h6" style="text-align: center;">OK</p></button>
    	</div>
	</div>
</div>

<div id="id01" class="base-modal" style="display: none; background-color: #E7E7E7; padding:0px;">

	<table style="width: 100%;">
		<tr style="background: orange;">
       <td></td>
        <td></td>
         <td></td>
			<td>
			<label for="notePage">Total Pages</label>
			<input style="width: 70px; height: 25px;" id="notePage" readonly="readonly">	
			</td>
		</tr>
		<tr>
		<td>
		<!-- Virtual Keyboard Start -->
		<div id="confirmVirtualKeyboard" style="display:none;background:orange;width: 50%;
    height: 61px;">
		   <jsp:include page="virtualKeyboard.jsp" />  
		  
<button onclick="virtualKeyboardclose();" style="margin-left: 298px; margin-top:-39px;">X</button>

		   </div>
		</td>
		</tr>
	</table>
	</center>
<div id="div" class="base-modal-content base-card-8 base-animate-zoom"  style="float: left; overflow: auto;  width:50%; height:90%;">

<div class="scrollbar scrollbar-primary">

<p></p>
  <div class="force-overflow"></div>
  </div>
    </div>
<div class="form-style-8"  style="margin-bottom: 0px; padding-bottom: 0px;">
 <style>
   .right {
      height: 100%;
      width: 50%;
      position: fixed;
      z-index: 1;
      top: 0;
      overflow-x: hidden;
      padding-top: 20px;
   }
  
   .right {
      right: 0;
      background-color: #E7E7E7;
   }
 </style>
  <div class="right">
  <a href="#" style="font-size: 26px;">
  
      
<div id="jsModal1" class="base-modal" style="display: none;">
	<div class="base-modal-content" style="width: 50%;">
		<div class="base-container">
			<p class="h4" style="text-align: center;  color:green; font-family: cambria math;"  id="jsMsg1"></p>
			<button class="confBtn" style="margin-left: 45%; background-color: green; color: #ffffff;" onclick="document.getElementById('jsModal1').style.display='none'"><p class="h6" style="text-align: center;">OK</p></button>
    	</div>
	</div>
</div>
<span onclick="retrieveView()" style="float: right; color: red;"><b>Close</b></span></a>
    <up1Form:form action="" id="up1Form" method="post" modelAttribute="up1Form">
    
<pre>
<b style="color:red">Warning</b>!  For Easy Data Entry, Please remember Easy points
1. All Field is compulsory. 
2. For Multiple values,do not use comma in party details, click on the plus icon to add new rows
3. For Hindi, click on Enter button after filling in English values.
4. When the column is empty, then replace the empty column with "NA".
5. Hindi Metadata should not contain English data.
<b style="color:red">6. For Hindi Virtual Keyboard, click Hindi column then press Enter key.</b>
				 			
<b style="color:red">चेतावनी:</b> आसान डेटा प्रविष्टि के लिए चेतावनी, कृपया आसान बिंदु याद रखें
1. सभी फील्ड अनिवार्य हैं।
2. एकाधिक मानों के लिए, पार्टी विवरण में अल्पविराम का उपयोग न करें, नई पंक्तियों को जोड़ने के लिए प्लस आइकन पर क्लिक करें
3. हिंदी के लिए अंग्रेजी के मान भरने के बाद एंटर बटन पर क्लिक करें।
4. जब कॉलम खाली हो, तो खाली कॉलम को "NA" से बदल दें।
5. हिंदी मेटाडेटा में अंग्रेजी डेटा नहीं होना चाहिए।
<b style="color:red">6. हिंदी टाइपिंग के लिए, हिंदी कॉलम पर क्लिक करें और फिर एंटर की दबाएं</b>
	</pre>
        
    <p class="h2" style=" text-align: center; color:#567080;"><B> DETAIL FORMS</B></p>
        <table width="50%" style="border-spacing: 10px;  border-top:0px; border-collapse: separate; align:right;">		
			<tr>
			<td>
			<label style="color:#567080;" >FileId:</label>
                	<up1Form:input path="fileId" id="fileId" value="${fileId}"
								required="true" autocomplete="off" readonly="true" type="hidden"/>
							<up1Form:input path="fileId" id="fileId1" value="${fileId}"
								required="true" autocomplete="off" /></td>   
                 <td colspan="2">
                	<label style="color:#567080;" >District:</label>
                	 <up1Form:select class="form-control" style="" id="district" path="district" name="district"  onchange="selectSubDistrictDropdown();" onmousedown="selectSubDistrictDropdown();"  required="true"> 
             
							<up1Form:options items="${allDistricts}" />
						</up1Form:select><datalist id="district"></datalist>                           
                </td>
                
                <td colspan="2">
                	<label style="color:#567080;" >Sub District:</label>
                	
                	  <up1Form:select class="form-control" style="" id="subDistrict" path="subDistrict" name="subDistrict"  required="true"> 
               
                <up1Form:option class="form-control" value="Select">Select</up1Form:option>
                 </up1Form:select>
                </td>                                                                                      
            </tr>
			<tr>
				<td colspan="4"><b>Deed Details:(For Multiple Value Use Comma Or
								Semi-Colon)</b></td>
			</tr>
		<tr>
				<td>
				    <label style="color: #567080;">Volume No.:</label><br>
					<up1Form:input path="volumeNo" id="volumeNo" required="true" autocomplete="off" />
				</td>
				<td>
                	<label style="color:#567080;">Book No.:</label><br>
                	<up1Form:input    path="bookNo" id="bookNo" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Document No.:</label><br>
                	<up1Form:input  path="documentNo" id="documentNo" required="true" autocomplete="off"/>
                </td>
             <td>
                	<label style="color:#567080;">Page From:</label><br>
                	<up1Form:input  path="pageFrom" id="pageFrom" required="true" autocomplete="off"/>
                </td>
			</tr>
			<tr>
				<td>
                	<label style="color:#567080;">Page To:</label><br>
                	<up1Form:input   path="pageTo" id="pageTo" required="true" autocomplete="off"/>
                </td>
                <td>
                	<label style="color:#567080;">Date Of Registration:</label><br>
                	<up1Form:input type="date" path="dateOfRegistration" id="dateOfRegistration" min='1983-01-01' max='2019-01-01'  required="true" autocomplete="off"/>
                </td>
                <td>
                	<label style="color:#567080;">Document Type:</label><br>
                	<up1Form:input  list="documentTypes"  path="documentType" id="documentType" required="true" autocomplete="off"/>
                	<datalist id="documentTypes">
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
                </td>
                <td>
                	<label style="color:#567080;">Registration District:</label><br>
                	<up1Form:input list="registrationDistricts" path="registrationDistrict" id="registrationDistrict" required="true" autocomplete="off"/>
                	<datalist id="registrationDistricts"></datalist>
                </td>
			</tr>
			<tr>
                  <td>
                	<label style="color:#567080;">SR Location:</label><br>
                	<up1Form:input list="srLocations"  path="srLocation" id="srLocation" required="true" autocomplete="off"/>
                	<datalist id="srLocations"></datalist>
                </td>
                <td>
                	<label style="color:#567080;">Revenue District:</label><br>
                	<up1Form:input list="revenueDistricts" path="revenueDistrict" id="revenueDistrict" required="true" autocomplete="off"/>
                	<datalist id="revenueDistricts"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Market Value:</label><br>
                	<up1Form:input   path="marketValue" id="marketValue" required="true" autocomplete="off"/>
                </td>
                	<td>
                	<label style="color:#567080;">Sale Value:</label><br>
                	<up1Form:input  path="saleValue" id="saleValue" required="true" autocomplete="off"/>
                </td>
			</tr>
			<tr>
                  <td>
                	<label style="color:#567080;">Stamp Duty:</label><br>
                	<up1Form:input   path="stampDuty" id="stampDuty" required="true" autocomplete="off"/>
                </td>
                <td>
                	<label style="color:#567080;">Registration Fee:</label><br>
                	<up1Form:input  path="registrationFee" id="registrationFee" required="true" autocomplete="off"/>
                </td>
			</tr>
			<tr>
			<td colspan="4"><b>Property Details:<b><p class="text-danger">For hindi translation press enter</p></b></td>
			</tr>
			<tr>
				<td>
                	<label style="color:#567080;">Tehsil:</label><br>
                	<up1Form:input   path="tehsil" id="tehsil" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Area Type (NN/NP/NPP/Janpad):</label><br>
                	<up1Form:input list="areaTypes"  path="areaType" id="areaType" required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="areaTypes">
                                <option value="NN">
                                 <option value="NP">
                                <option value="NPP">
                                   <option value="JANPAD">
                                    
                                     <option value="NA">
                  </datalist>  
                </td>
                 <td>
                	<label style="color:#567080;">Village Name:</label><br>
                	<up1Form:input  list="vName"  path="villageName" id="villageName" required="true"  onchange="onCheckEnglish('villageName')" autocomplete="off"/>
               <datalist id="vName">
                              
                  </datalist>  
                </td>
                 <td>
                	<label style="color:#567080;">Village Name (Hindi):</label><br>
                	<up1Form:input  path="villageNameHindi" id="villageNameHindi" onkeypress="virtualKeyboard('villageNameHindi')"  required="true" autocomplete="off"/>
                </td>
                	</tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Ward Name:</label><br>
                	<up1Form:input list="wardNameDatalist"  path="wardName" id="wardName"  onchange="onCheckEnglishWardName('wardName')"  required="true"  autocomplete="off"/>
                	<datalist id="wardNameDatalist"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Ward Name (Hindi):</label><br>
                	<up1Form:input   path="wardNameHindi" id="wardNameHindi" onkeypress="virtualKeyboard('wardNameHindi')"  required="true" autocomplete="off"/>
                </td>
               
			 <td>
                	<label style="color:#567080;">Area Name:</label><br>
                	<up1Form:input  path="areaName" id="areaName" required="true" autocomplete="off"/>  
                </td>
                 <td>
                	<label style="color:#567080;">House No./Plot No./Flat No.:</label><br>
                	<up1Form:input  path="houseNo" id="houseNo" required="true" autocomplete="off"/>
                </td>
                 </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Ward/ Halka No.:</label><br>
                	<up1Form:input  path="halkaNo" id="halkaNo" required="true" autocomplete="off"/>
                </td>
                <td>
                	<label style="color:#567080;">Village Code:</label><br>
                	<up1Form:input  path="villageCode" id="villageCode" required="true" autocomplete="off"/>
                </td>
			
			 <td>
                	<label style="color:#567080;">Khasra No.:</label><br>
                	<up1Form:input   path="khasraNo" id="khasraNo" required="true" autocomplete="off"/>
                </td>
				<td>
                	<label style="color:#567080;">Area:</label><br>
                	<up1Form:input  path="area" id="area" required="true" autocomplete="off"/>  
                </td>
                </tr>
			<tr>
                <td>
                	<label style="color:#567080;">Area Units:</label><br>
                		<up1Form:input  list="areaUnits" path="areaUnit" id="areaUnit" required="true" autocomplete="off"/>  
                		<datalist id="areaUnits">
                      
                                <option value="HCTR">
                                <option value="SQ.MTR">
                                  
                  </datalist>  
                </td>
			</tr>
			<tr>
				<td colspan="4"><b>Party 1 Details:<button" value="add " onclick="addInput()" ><i class="fa fa-plus" style="font-size:28px;"></i></button></p><p class="text-danger">For hindi translation press enter</p></td>
								
			</tr>
			
			<tr>
				<td>
                	<label style="color:#567080;">Party Type:</label><br>
                	<up1Form:input list="partyTypes1"  path="partyType1" id="partyType1" required="true" autocomplete="off"/>
                	<datalist id="partyTypes1">
                                <option value="Seller">
                                 <option value="Donor">
                                <option value="Lessor">
                                <option value="Mortgager">
                                <option value="Party 1">
                                <option value="Hak Tyag Karta">
                                   <option value="Transferor">
                                  
                  </datalist>  
                </td>
                  <td>
                	<label style="color:#567080;">Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName1" list="partyNameJSONList" required="true" onchange="onCheckEnglishPartyName1('partyName1','partyName1Hindi')"  autocomplete="off"/>
                <!-- data list for JSON partyName -->
			<datalist id="partyNameJSONList">
                       
                  </datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi" onkeypress="virtualKeyboard('partyName1Hindi')" required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType1" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName1" required="true" onchange="onCheckEnglishRelativeName1('relativeName1','relativeName1Hindi')" style="width: 130px;" autocomplete="off"/>  
                	  <datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi"  onkeypress="virtualKeyboard('relativeName1Hindi')"  required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			    <td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName0"  onclick="relativeNameSame1()"/>
                </td>
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo1" required="true" autocomplete="off"/>
                </td>
                 
                </tr>
			<tr>
			 <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex1" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste1" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Caste In Next Party:</label><br>
                     <input type="checkbox" id="caste1_0"  onclick="casteSame()"/>
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address1" required="true"    autocomplete="off"/> <!-- onchange="onTypeEnglish('address1')" -->
                </td>
                
               

			</tr>
			<tr>
			 <td>
                	<label style="color:#567080; display:none" >Address (Hindi):</label><br>
                	<up1Form:input style="display:none" path="address1Hindi" id="address1Hindi" onkeypress="virtualKeyboard('address1Hindi')"  required="true" autocomplete="off" />
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress" name="filladdress" onclick="fillAddressAbove()"/>
                </td>
			</tr>
			
			<table id="party1id1" style="display:none">
			
			
			<tr>
			<td></td>
				
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input path="partyName1" id="partyName11" list="partyNameJSONList" required="true" onchange="onCheckEnglishPartyName1('partyName11','partyName1Hindi1');" autocomplete="off" />
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi1" onkeypress="virtualKeyboard('partyName1Hindi1')"  required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType11" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName11" required="true" onchange="onCheckEnglishRelativeName1('relativeName11','relativeName1Hindi1')" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist>  
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input   path="relativeName1Hindi" id="relativeName1Hindi1" required="true" onkeypress="virtualKeyboard('relativeName1Hindi1')" style="width: 130px;" autocomplete="off"/>  
                	
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName1_1"  onclick="relativeNameSame1()"/>
                </td>
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo11" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex11" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste11" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Caste In Next Party:</label><br>
                     <input type="checkbox" id="caste1_1"  onclick="casteSame()"/>
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address11" required="true"  autocomplete="off"/>  <%-- onchange="onTypeEnglish('address11')" --%>
                </td>
                 <td>
                	<label style="color:#567080 display:none; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi"  style="display:none" id="address1Hindi1" required="true"  onkeypress="virtualKeyboard('address1Hindi1')" autocomplete="off"/>
                </td>
                 <td>
                 
                     <label style="color:#567080; ">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox"  id="filladdress1" name="filladdress1" onclick="fillAddressAbove()"/>
                </td>
			</tr>
			</table>
		<table>	
		
		
			<table id="party1id2" style="display:none">
			
			
			<tr>
				<td></td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName12" list="partyNameJSONList" required="true"  onchange="onCheckEnglishPartyName1('partyName12','partyName1Hindi2');" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi2"  onkeypress="virtualKeyboard('partyName1Hindi2')"  required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType12" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList" path="relativeName1" id="relativeName12" required="true"  onchange="onCheckEnglishRelativeName1('relativeName12','relativeName1Hindi2')" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi2" required="true" onkeypress="virtualKeyboard('relativeName1Hindi2')" style="width: 130px;" autocomplete="off"/>  
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName2_1"  onclick="relativeNameSame1()"/>
                </td>
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo12" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex12" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste12" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Caste In Next Party:</label><br>
                     <input type="checkbox" id="caste1_2"  onclick="casteSame()"/>
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address12" required="true"  autocomplete="off"/> <!-- onchange="onTypeEnglish('address12')" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi2"  onkeypress="virtualKeyboard('address1Hindi2')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress2" name="filladdress2" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id3" style="display:none">
			<tr>
				<td>
                	  
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName13" list="partyNameJSONList"  onchange="onCheckEnglishPartyName1('partyName13','partyName1Hindi3');" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi3" onkeypress="virtualKeyboard('partyName1Hindi3')"  required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType13" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList" path="relativeName1" id="relativeName13" onchange="onCheckEnglishRelativeName1('relativeName13','relativeName1Hindi3')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	 <datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi3" required="true"  onkeypress="virtualKeyboard('relativeName1Hindi3')" style="width: 130px;" autocomplete="off"/>  
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName3_1"  onclick="relativeNameSame1()"/>
                </td>
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo13" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex13" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste13" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Caste In Next Party:</label><br>
                     <input type="checkbox" id="caste1_3"  onclick="casteSame()"/>
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address13"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address13')" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi3"  onkeypress="virtualKeyboard('address1Hindi3')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress3" name="filladdress3" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id4" style="display:none">
			<tr>
				<td>
                	  
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName14" list="partyNameJSONList" onchange="onCheckEnglishPartyName1('partyName14','partyName1Hindi4')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi4"  onkeypress="virtualKeyboard('partyName1Hindi4')"   required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType14" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList"  path="relativeName1" id="relativeName14"  onchange="onCheckEnglishRelativeName1('relativeName14','relativeName1Hindi4')" required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist>  
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi4"  onkeypress="virtualKeyboard('relativeName1Hindi4')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName4_1"  onclick="relativeNameSame1()"/>
                </td>
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo14" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex14" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste14" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Caste In Next Party:</label><br>
                     <input type="checkbox" id="caste1_4"  onclick="casteSame()"/>
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address14"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address14')" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi"  style="display:none" id="address1Hindi4"  onkeypress="virtualKeyboard('address1Hindi4')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress4" name="filladdress4" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id5" style="display:none">
			<tr>
				<td>
                	 
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName15" list="partyNameJSONList"  onchange="onCheckEnglishPartyName1('partyName15','partyName1Hindi5')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi"  onkeypress="virtualKeyboard('partyName1Hindi5')" id="partyName1Hindi5"    required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType15" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList" path="relativeName1" id="relativeName15"  onchange="onCheckEnglishRelativeName1('relativeName15','relativeName1Hindi5')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi5" onkeypress="virtualKeyboard('relativeName1Hindi5')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName5_1"  onclick="relativeNameSame1()"/>
                </td>
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo15" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex15" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste15" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Caste In Next Party:</label><br>
                     <input type="checkbox" id="caste1_5"  onclick="casteSame()"/>
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address15"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address15')" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi"  style="display:none" id="address1Hindi5"  onkeypress="virtualKeyboard('address1Hindi5')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress5" name="filladdress5" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id6" style="display:none">
			<tr>
				<td>
                	 
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName16" list="partyNameJSONList" required="true" onchange="onCheckEnglishPartyName1('partyName16','partyName1Hindi6');" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi6" onkeypress="virtualKeyboard('partyName1Hindi6')"   required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType16" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName16" onchange="onCheckEnglishRelativeName1('relativeName16','relativeName1Hindi6')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist>  
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi6" onkeypress="virtualKeyboard('relativeName1Hindi6')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName6_1"  onclick="relativeNameSame1()"/>
                </td>
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo16" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex16" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste16" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Caste In Next Party:</label><br>
                     <input type="checkbox" id="caste1_6"  onclick="casteSame()"/>
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address16"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address16')" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none ">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi6" onkeypress="virtualKeyboard('address1Hindi6')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress6" name="filladdress6" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id7" style="display:none">
			<tr>
				<td>
                	 
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName17" list="partyNameJSONList" required="true" onchange="onCheckEnglishPartyName1('partyName17','partyName1Hindi7');" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi7" onkeypress="virtualKeyboard('partyName1Hindi7')"   required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType17" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName17"  onchange="onCheckEnglishRelativeName1('relativeName17','relativeName1Hindi7')" required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist>  
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi7" onkeypress="virtualKeyboard('relativeName1Hindi7')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName7_1"  onclick="relativeNameSame1()"/>
                </td>
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo17" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex17" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste16" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Caste In Next Party:</label><br>
                     <input type="checkbox" id="caste1_7"  onclick="casteSame()"/>
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address17"   required="true" autocomplete="off"/>  <!-- onchange="onTypeEnglish('address17')" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi"  style="display:none" id="address1Hindi7" onkeypress="virtualKeyboard('address1Hindi7')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress7" name="filladdress7" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id8" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName18" list="partyNameJSONList" onchange="onCheckEnglishPartyName1('partyName18','partyName1Hindi8')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi8" onkeypress="virtualKeyboard('partyName1Hindi8')"    required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType18" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList" path="relativeName1" id="relativeName18" onchange="onCheckEnglishRelativeName1('relativeName18','relativeName1Hindi8')"   required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi8" onkeypress="virtualKeyboard('relativeName1Hindi8')"  required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName8_1"  onclick="relativeNameSame1()"/>
                </td>
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo18" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex18" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste18" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Caste In Next Party:</label><br>
                     <input type="checkbox" id="caste1_8"  onclick="casteSame()"/>
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address18"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address18')" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none" >Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi"  style="display:none" id="address1Hindi8" onkeypress="virtualKeyboard('address1Hindi8')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress8" name="filladdress8" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id9" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName19" list="partyNameJSONList" onchange="onCheckEnglishPartyName1('partyName19','partyName1Hindi9')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi9"  onkeypress="virtualKeyboard('partyName1Hindi9')"    required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType19" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName19"  onchange="onCheckEnglishRelativeName1('relativeName19','relativeName1Hindi9')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi9"  onkeypress="virtualKeyboard('relativeName1Hindi9')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName9_1"  onclick="relativeNameSame1()"/>
                </td>
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo19" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex19" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste19" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Caste In Next Party:</label><br>
                     <input type="checkbox" id="caste1_9"  onclick="casteSame()"/>
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address19"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address19')" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi9" onkeypress="virtualKeyboard('address1Hindi9')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress9" name="filladdress9" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id10" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName110" list="partyNameJSONList" onchange="onCheckEnglishPartyName1('partyName110','partyName1Hindi10')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi10" onkeypress="virtualKeyboard('partyName1Hindi10')"    required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType110" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList" path="relativeName1" id="relativeName110"    onchange="onCheckEnglishRelativeName1('relativeName110','relativeName1Hindi10')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi10" onkeypress="virtualKeyboard('relativeName1Hindi10')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo110" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex110" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste110" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address110"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address110')" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi10" onkeypress="virtualKeyboard('address1Hindi10')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress10" name="filladdress10" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
		<table id="party1id11" style="display:none">
			<tr>
				<td>
                	 
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName111" list="partyNameJSONList"  onchange="onCheckEnglishPartyName1('partyName111','partyName1Hindi11')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi11" onkeypress="virtualKeyboard('partyName1Hindi11')"  required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType111" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName111"  onchange="onCheckEnglishRelativeName1('relativeName111','relativeName1Hindi11')" required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist>  
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi11"  onkeypress="virtualKeyboard('relativeName1Hindi11')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo111" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex111" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste111" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address111"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address111')" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi11" onkeypress="virtualKeyboard('address1Hindi11')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress11" name="filladdress11" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
		<table id="party1id12" style="display:none">
			<tr>
				<td>
                	 
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName112" list="partyNameJSONList" onchange="onCheckEnglishPartyName1('partyName112','partyName1Hindi12')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi12" onkeypress="virtualKeyboard('partyName1Hindi12')"    required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType112" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName112" onchange="onCheckEnglishRelativeName1('relativeName112','relativeName1Hindi12')"   required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi12"  onkeypress="virtualKeyboard('relativeName1Hindi12')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo112" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex112" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste112" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address112"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address112')" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi12" onkeypress="virtualKeyboard('address1Hindi12')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress12" name="filladdress12" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
		<table id="party1id13" style="display:none">
			<tr>
				<td>
                	  
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName113" list="partyNameJSONList" onchange="onCheckEnglishPartyName1('partyName113','partyName1Hindi13')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi13" onkeypress="virtualKeyboard('partyName1Hindi13')"  required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType113" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName113"  onchange="onCheckEnglishRelativeName1('relativeName113','relativeName1Hindi13')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist>  
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi13" onkeypress="virtualKeyboard('relativeName1Hindi13')"  required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo113" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex113" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste113" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address113"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address113');" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none" >Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi13" onkeypress="virtualKeyboard('address1Hindi13')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress13" name="filladdress13" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
		<table id="party1id14" style="display:none">
			<tr>
				<td>
                	 
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName114" list="partyNameJSONList" onchange="onCheckEnglishPartyName1('partyName114','partyName1Hindi14')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi14" onkeypress="virtualKeyboard('partyName1Hindi14')"    required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType114" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList" path="relativeName1" id="relativeName114" onchange="onCheckEnglishRelativeName1('relativeName114','relativeName1Hindi14')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi14" onkeypress="virtualKeyboard('relativeName1Hindi14')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo114" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex114" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste114" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address114"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address114');" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi14" onkeypress="virtualKeyboard('address1Hindi14')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress14" name="filladdress14" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
		<table id="party1id15" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName115" list="partyNameJSONList"  onchange="onCheckEnglishPartyName1('partyName115','partyName1Hindi15')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi15" onkeypress="virtualKeyboard('partyName1Hindi15')"   required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType115" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName115"  onchange="onCheckEnglishRelativeName1('relativeName115','relativeName1Hindi15')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist>  
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi15"  onkeypress="virtualKeyboard('relativeName1Hindi15')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo115" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex115" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste115" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address115"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address115');" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi15" onkeypress="virtualKeyboard('address1Hindi15')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress15" name="filladdress15" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
			
			
			<table id="party1id16" style="display:none">
			<tr>
				<td></td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName116" list="partyNameJSONList" onchange="onCheckEnglishPartyName1('partyName116','partyName1Hindi16')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br> 
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi16" onkeypress="virtualKeyboard('partyName1Hindi16')"   required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType116" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList" path="relativeName1" id="relativeName116" onchange="onCheckEnglishRelativeName1('relativeName116','relativeName1Hindi16')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist>  
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi16" onkeypress="virtualKeyboard('relativeName1Hindi16')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo116" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex116" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste116" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address116"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address116');" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none ">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi16" onkeypress="virtualKeyboard('address1Hindi16')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress16" name="filladdress16" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id17" style="display:none">
			<tr>
				<td>
                	  
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName117"  onchange="onCheckEnglishPartyName1('partyName117','partyName1Hindi17')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi17" list="partyNameJSONList" onkeypress="virtualKeyboard('partyName1Hindi17')"    required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType117" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName117"  onchange="onCheckEnglishRelativeName1('relativeName117','relativeName1Hindi17')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist>  
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi17" onkeypress="virtualKeyboard('relativeName1Hindi17')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo117" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex117" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste117" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address117"  required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address117');"  -->
                </td>
                 <td>
                	<label style="color:#567080; display:none" >Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi17" onkeypress="virtualKeyboard('address1Hindi17')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress17" name="filladdress17" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
			
			<table id="party1id18" style="display:none">
			<tr>
				<td></td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName118" list="partyNameJSONList" onchange="onCheckEnglishPartyName1('partyName118','partyName1Hindi18')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi18" onkeypress="virtualKeyboard('partyName1Hindi18')"   required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType118" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList" path="relativeName1" id="relativeName118"  onchange="onCheckEnglishRelativeName1('relativeName118','relativeName1Hindi18')" required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi18" onkeypress="virtualKeyboard('relativeName1Hindi18')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo118" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex118" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste118" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address118"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address118');" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi18" onkeypress="virtualKeyboard('address1Hindi18')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress18" name="filladdress18" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id19" style="display:none">
			<tr>
				<td>
                	  
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName119" list="partyNameJSONList" onchange="onCheckEnglishPartyName1('partyName119','partyName1Hindi19')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi19" onkeypress="virtualKeyboard('partyName1Hindi19')"   required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType119" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList"  path="relativeName1" id="relativeName119" onchange="onCheckEnglishRelativeName1('relativeName119','relativeName1Hindi19')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi19" onkeypress="virtualKeyboard('relativeName1Hindi19')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo119" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex119" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste119" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address119"   required="true" autocomplete="off"/><!--  onchange="onTypeEnglish('address119');" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi19" onkeypress="virtualKeyboard('address1Hindi19')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress19" name="filladdress19" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
			
			<table id="party1id20" style="display:none">
			<tr>
				<td></td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName120" list="partyNameJSONList" onchange="onCheckEnglishPartyName1('partyName120','partyName1Hindi20')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi20"  onkeypress="virtualKeyboard('partyName1Hindi20')"   required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType120" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList" path="relativeName1" id="relativeName120" onchange="onCheckEnglishRelativeName1('relativeName120','relativeName1Hindi20')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi20" onkeypress="virtualKeyboard('relativeName1Hindi20')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo120" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex120" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste120" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address120"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address120');" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi20" onkeypress="virtualKeyboard('address1Hindi20')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress20" name="filladdress20" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id21" style="display:none">
			<tr>
				<td>
                	  
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName121" list="partyNameJSONList"  onchange="onTypeEnglish('partyName121');" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi21" onkeypress="virtualKeyboard('partyName1Hindi21')" required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType121" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName121"  onchange="onTypeEnglish('relativeName121');" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi21" onkeypress="virtualKeyboard('relativeName1Hindi21')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo121" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex121" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste121" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address121"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address121');" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi21" onkeypress="virtualKeyboard('address1Hindi21')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress21" name="filladdress21" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
			
			<table id="party1id22" style="display:none">
			<tr>
				<td></td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1"  onchange="onTypeEnglish('partyName122');" id="partyName122" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi22" list="partyNameJSONList" onkeypress="virtualKeyboard('partyName1Hindi22')" required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType122" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList"  path="relativeName1" id="relativeName122" onchange="onTypeEnglish('relativeName122');"  required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi22" onkeypress="virtualKeyboard('relativeName1Hindi22')"  required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo122" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex122" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste122" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address122"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address122');" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi22" onkeypress="virtualKeyboard('address1Hindi22')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress22" name="filladdress22" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
			<table id="party1id23" style="display:none">
			<tr>
				<td>
                	  
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName123" list="partyNameJSONList"  onchange="onTypeEnglish('partyName123');" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi23" onkeypress="virtualKeyboard('partyName1Hindi23')" required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType123" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList" path="relativeName1" id="relativeName123"  onchange="onTypeEnglish('relativeName123');" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi23" onkeypress="virtualKeyboard('relativeName1Hindi23')"  required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo123" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex123" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste123" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address1" id="address123"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address123');" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi23" onkeypress="virtualKeyboard('address1Hindi23')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress23" name="filladdress23" onclick="fillAddressAbove()"/>
                </td>
               
			</tr>
			</table>
			
			<table id="party1id24" style="display:none">
			<tr>
				<td></td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName1" id="partyName124" list="partyNameJSONList"  onchange="onTypeEnglish('partyName124');" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName1Hindi" id="partyName1Hindi24" onkeypress="virtualKeyboard('partyName1Hindi24')" required="true"/>
                </td>
                  <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes1"  path="relativeType1" id="relativeType124" required="true" style="width: 130px;" autocomplete="off"/>  
                	<datalist id="relativeTypes1">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName1" id="relativeName124"  onchange="onTypeEnglish('relativeName124');" required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName1Hindi" id="relativeName1Hindi24"  onkeypress="virtualKeyboard('relativeName1Hindi24')" required="true" style="width: 130px;" autocomplete="off"/>  
                </td>
			
			  <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo1" id="panNo124" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sex11"  path="sex1" id="sex124" required="true" autocomplete="off"/>
                	<datalist id="sex11">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
				<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input list="Castes1"  path="caste1" id="caste124" required="true" autocomplete="off"/>
                	<datalist id="Castes1">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                  <td>
                	<label style="color:#567080;">Address:</label><br> 
                	<up1Form:input  path="address1" id="address124"   required="true" autocomplete="off"/>  <!-- onchange="onTypeEnglish('address124');" -->
                </td>
                 <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address1Hindi" style="display:none" id="address1Hindi24" onkeypress="virtualKeyboard('address1Hindi24')" required="true" autocomplete="off"/>
                </td>
               
			</tr>
			</table>
		<table>	
		
		<table>	
		
		
			<tr>
				<td colspan="4"><b>Party 2 Details:</b><button" value="add " onclick="addInput1()" ><i class="fa fa-plus" style="font-size:28px;"></i></button></p><p class="text-danger">For hindi
																												translation press enter</p></td>
			</tr>
			<table>
			<tr>
				<td>
                	<label style="color:#567080;">Party Type:</label><br>
                	<up1Form:input list="partyTypes2"   path="partyType2" id="partyType2" required="true" autocomplete="off"/>
                	<datalist id="partyTypes2">
                                <option value="Purchaser">
                                 <option value="Donee">
                                <option value="Lessee">
                                <option value="Mortgagee">
                                <option value="Party 2">
                                <option value="Grahita">
                                   <option value="Transferee">
                                  
                  </datalist>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName2" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName2','partyName2Hindi')"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi"  onkeypress="virtualKeyboard('partyName2Hindi')"   required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType2" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName2" onchange="onCheckEnglishRelativeName2('relativeName2','relativeName2Hindi')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi"  onkeypress="virtualKeyboard('relativeName2Hindi')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName0_2"  onclick="relativeNameSame2()"/>
                </td>
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo2" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs12"  path="sex2" id="sex2" required="true" autocomplete="off"/>
                		<datalist id="sexs12">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste2" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address2"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address2');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi" onkeypress="virtualKeyboard('address2Hindi')" required="true" autocomplete="off"/>
                </td>
                
                
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdressparty2" name="filladdressparty2" onclick="fillAddressAboveParty2()"/>
                </td>
                
                
                
			</tr>
                  
     </table>
     
     <table id="party2id1" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName21" list="partyNameJSONList"  onchange="onCheckEnglishPartyName2('partyName21','partyName2Hindi1')" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi1" onkeypress="virtualKeyboard('partyName2Hindi1')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2"  id="relativeType21" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName21" onchange="onCheckEnglishRelativeName2('relativeName21','relativeName2Hindi1')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi1" onkeypress="virtualKeyboard('relativeName2Hindi1')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName1_2"  onclick="relativeNameSame2()"/>
                </td>
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo21" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs122"  path="sex2" id="sex21" required="true" autocomplete="off"/>
                		<datalist id="sexs122">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste21" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address21"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address21');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi1" onkeypress="virtualKeyboard('address2Hindi1')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress1party2" name="filladdress1party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id2" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName22" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName22','partyName2Hindi2')" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi2" onkeypress="virtualKeyboard('partyName2Hindi2')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType22" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName22"  onchange="onCheckEnglishRelativeName2('relativeName22','relativeName2Hindi2')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist  id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input   path="relativeName2Hindi" id="relativeName2Hindi2" onkeypress="virtualKeyboard('relativeName2Hindi2')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName2_2"  onclick="relativeNameSame2()"/>
                </td>
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo22" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs123"  path="sex2" id="sex22" required="true" autocomplete="off"/>
                		<datalist id="sexs123">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste22" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address22"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address22');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none"  id="address2Hindi2"  onkeypress="virtualKeyboard('address2Hindi2')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress3party2" name="filladdress3party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id3" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName23" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName23','partyName2Hindi3')"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi3" onkeypress="virtualKeyboard('partyName2Hindi3')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType23" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList"  path="relativeName2" id="relativeName23"  onchange="onCheckEnglishRelativeName2('relativeName23','relativeName2Hindi3')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi3" onkeypress="virtualKeyboard('relativeName2Hindi3')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName3_2"  onclick="relativeNameSame2()"/>
                </td>
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo23" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs124"  path="sex2" id="sex23" required="true" autocomplete="off"/>
                		<datalist id="sexs124">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste23" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address23"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address23');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi3" onkeypress="virtualKeyboard('address2Hindi3')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress4party2" name="filladdress4party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id4" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName24" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName24','partyName2Hindi4')" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi4" onkeypress="virtualKeyboard('partyName2Hindi4')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType24" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName24"  onchange="onCheckEnglishRelativeName2('relativeName24','relativeName2Hindi4')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi4" onkeypress="virtualKeyboard('relativeName2Hindi4')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName4_2"  onclick="relativeNameSame2()"/>
                </td>
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo24" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs124"  path="sex2" id="sex24" required="true" autocomplete="off"/>
                		<datalist id="sexs124">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste24" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address24"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address24');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi4" onkeypress="virtualKeyboard('address2Hindi4')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress5party2" name="filladdress5party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id5" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName25" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName25','partyName2Hindi5')" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi5" onkeypress="virtualKeyboard('partyName2Hindi5')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType25" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName25"  onchange="onCheckEnglishRelativeName2('relativeName25','relativeName2Hindi5')" required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi5" onkeypress="virtualKeyboard('relativeName2Hindi5')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName5_2"  onclick="relativeNameSame2()"/>
                </td>
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo25" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs125"  path="sex2" id="sex25" required="true" autocomplete="off"/>
                		<datalist id="sexs125">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste25" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address25"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address25');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi5" onkeypress="virtualKeyboard('address2Hindi5')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress6party2" name="filladdress6party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id6" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName26" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName26','partyName2Hindi6')"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi6" onkeypress="virtualKeyboard('partyName2Hindi6')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType26" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName26"  onchange="onCheckEnglishRelativeName2('relativeName26','relativeName2Hindi6')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                	
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi6" onkeypress="virtualKeyboard('relativeName2Hindi6')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName6_2"  onclick="relativeNameSame2()"/>
                </td>
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo26" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs126"  path="sex2" id="sex26" required="true" autocomplete="off"/>
                		<datalist id="sexs126">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste26" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address26"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address26');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi6" onkeypress="virtualKeyboard('address2Hindi6')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress7party2" name="filladdress7party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id7" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName27" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName27','partyName2Hindi7')"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi7" onkeypress="virtualKeyboard('partyName2Hindi7')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType27" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName27" onchange="onCheckEnglishRelativeName2('relativeName27','relativeName2Hindi7')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi7" onkeypress="virtualKeyboard('relativeName2Hindi7')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName7_2"  onclick="relativeNameSame2()"/>
                </td>
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo27" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs127"  path="sex2" id="sex27" required="true" autocomplete="off"/>
                		<datalist id="sexs127">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste27" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address27"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address27');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi7" onkeypress="virtualKeyboard('address2Hindi7')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress8party2" name="filladdress8party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id8" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName28" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName28','partyName2Hindi8')"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi8"  onkeypress="virtualKeyboard('partyName2Hindi8')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType28" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName28" onchange="onCheckEnglishRelativeName2('relativeName28','relativeName2Hindi8')" required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi8"  onkeypress="virtualKeyboard('relativeName2Hindi8')"
 required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName8_2"  onclick="relativeNameSame2()"/>
                </td>
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo28" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs128"  path="sex2" id="sex28" required="true" autocomplete="off"/>
                		<datalist id="sexs128">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste28" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address28"  required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address28');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi8"  onkeypress="virtualKeyboard('address2Hindi8')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress9party2" name="filladdress9party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id9" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName29" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName29','partyName2Hindi9')" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi9" onkeypress="virtualKeyboard('partyName2Hindi9')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType29" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName29"  onchange="onCheckEnglishRelativeName2('relativeName29','relativeName2Hindi9')" required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi9" onkeypress="virtualKeyboard('relativeName2Hindi9')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			<td>
                     <label style="color:#567080;">Fill Same Relative Name In Next Party:</label><br>
                     <input type="checkbox" id="relativeName9_2"  onclick="relativeNameSame2()"/>
                </td>
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo29" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs129"  path="sex2" id="sex29" required="true" autocomplete="off"/>
                		<datalist id="sexs129">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste29" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address29"  required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address29');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi9" onkeypress="virtualKeyboard('address2Hindi9')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress10party2" name="filladdress10party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id10" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName210" list="partyNameJSONList"  onchange="onCheckEnglishPartyName2('partyName210','partyName2Hindi10')" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi10" onkeypress="virtualKeyboard('partyName2Hindi10')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType210" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName210" onchange="onCheckEnglishRelativeName2('relativeName210','relativeName2Hindi10')"  required="true" style="width: 130px;" autocomplete="off"/>\
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi10" onkeypress="virtualKeyboard('relativeName2Hindi10')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo210" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1210"  path="sex2" id="sex210" required="true" autocomplete="off"/>
                		<datalist id="sexs1210">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste210" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address210"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address210');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi10"  onkeypress="virtualKeyboard('address2Hindi10')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress11party2" name="filladdress11party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id11" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName211" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName211','partyName2Hindi11')" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi11" onkeypress="virtualKeyboard('partyName2Hindi11')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType211" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName211"  onchange="onCheckEnglishRelativeName2('relativeName211','relativeName2Hindi11')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi11" onkeypress="virtualKeyboard('relativeName2Hindi11')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo211" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1211"  path="sex2" id="sex211" required="true" autocomplete="off"/>
                		<datalist id="sexs1211">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste211" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address211"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address211');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none"  id="address2Hindi11" onkeypress="virtualKeyboard('address2Hindi11')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress12party2" name="filladdress12party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
       <table id="party2id12" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName212" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName212','partyName2Hindi12')"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi12" onkeypress="virtualKeyboard('partyName2Hindi12')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType212" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName212" onchange="onCheckEnglishRelativeName2('relativeName212','relativeName2Hindi12')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi12" onkeypress="virtualKeyboard('relativeName2Hindi12')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo212" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1212"  path="sex2" id="sex212" required="true" autocomplete="off"/>
                		<datalist id="sexs1212">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste212" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address212"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address212');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi12" onkeypress="virtualKeyboard('address2Hindi12')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress13party2" name="filladdress13party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id13" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName213" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName213','partyName2Hindi13')" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi13" onkeypress="virtualKeyboard('partyName2Hindi13')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType213" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName213" onchange="onCheckEnglishRelativeName2('relativeName213','relativeName2Hindi13')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi13" onkeypress="virtualKeyboard('relativeName2Hindi13')"  required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo213" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1213"  path="sex2" id="sex213" required="true" autocomplete="off"/>
                		<datalist id="sexs1213">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste213" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address213"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address213');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi"  style="display:none" id="address2Hindi13" onkeypress="virtualKeyboard('address2Hindi13')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress14party2" name="filladdress14party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id14" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName214" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName214','partyName2Hindi14')" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi14" onkeypress="virtualKeyboard('partyName2Hindi14')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType214" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList"  path="relativeName2" id="relativeName214"  onchange="onCheckEnglishRelativeName2('relativeName214','relativeName2Hindi14')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi14" onkeypress="virtualKeyboard('relativeName2Hindi14')"  required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo214" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1214"  path="sex2" id="sex214" required="true" autocomplete="off"/>
                		<datalist id="sexs1214">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste214" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                           <option value="General">
                            <option value="OBC">
                           <option value="SC/ST">
                           <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address214"   required="true" autocomplete="off"/>  <!-- onchange="onTypeEnglish('address214');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi14" onkeypress="virtualKeyboard('address2Hindi14')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress15party2" name="filladdress15party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id15" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName215" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName215','partyName2Hindi15')"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi15" onkeypress="virtualKeyboard('partyName2Hindi15')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType215" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input  list="partyNameJSONList" path="relativeName2" id="relativeName215" onchange="onCheckEnglishRelativeName2('relativeName215','relativeName2Hindi15')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi15" onkeypress="virtualKeyboard('relativeName2Hindi15')"  required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo215" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1215"  path="sex2" id="sex215" required="true" autocomplete="off"/>
                		<datalist id="sexs1215">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste215" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address215"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address215');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none"  id="address2Hindi15" onkeypress="virtualKeyboard('address2Hindi15')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress16party2" name="filladdress16party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
       <table id="party2id16" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName216" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName216','partyName2Hindi16')"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi16" onkeypress="virtualKeyboard('partyName2Hindi16')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType216" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName216" onchange="onCheckEnglishRelativeName2('relativeName216','relativeName2Hindi16')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi16" onkeypress="virtualKeyboard('relativeName2Hindi16')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo216" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1216"  path="sex2" id="sex216" required="true" autocomplete="off"/>
                		<datalist id="sexs1216">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste216" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address216"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address216');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi16"  onkeypress="virtualKeyboard('address2Hindi16')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress17party2" name="filladdress17party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id17" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName217" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName217','partyName2Hindi17')"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi17" onkeypress="virtualKeyboard('partyName2Hindi17')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType217" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName217" onchange="onCheckEnglishRelativeName2('relativeName217','relativeName2Hindi17')"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi17" onkeypress="virtualKeyboard('relativeName2Hindi17')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo217" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1217"  path="sex2" id="sex217" required="true" autocomplete="off"/>
                		<datalist id="sexs1217">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste217" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address217"   required="true" autocomplete="off"/>  <!-- onchange="onTypeEnglish('address217');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi17" onkeypress="virtualKeyboard('address2Hindi17')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress18party2" name="filladdress18party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id18" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName218" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName218','partyName2Hindi18')"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi18" onkeypress="virtualKeyboard('partyName2Hindi18')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType218" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName218" onchange="onCheckEnglishRelativeName2('relativeName218','relativeName2Hindi18')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi18" onkeypress="virtualKeyboard('relativeName2Hindi18')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo218" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1218"  path="sex2" id="sex218" required="true" autocomplete="off"/>
                		<datalist id="sexs1218">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste218" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br> 
                	<up1Form:input  path="address2" id="address218"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address218');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none"  id="address2Hindi18" onkeypress="virtualKeyboard('address2Hindi18')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress19party2" name="filladdress19party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
                  
     </table>
     
       <table id="party2id19" style="display:none">
			<tr>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2"  id="partyName219" list="partyNameJSONList" required="true" onchange="onCheckEnglishPartyName2('partyName219','partyName2Hindi19')"  autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi19" onkeypress="virtualKeyboard('partyName2Hindi19')"   required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType219" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName219" onchange="onCheckEnglishRelativeName2('relativeName219','relativeName2Hindi19')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi19"  onkeypress="virtualKeyboard('relativeName2Hindi19')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo219" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1219"  path="sex2" id="sex219" required="true" autocomplete="off"/>
                		<datalist id="sexs1219">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste219" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address219"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address219');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi19"  onkeypress="virtualKeyboard('address2Hindi19')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress20party2" name="filladdress20party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>               
     </table>
       <table id="party2id20" style="display:none">
			<tr>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName220" list="partyNameJSONList" onchange="onCheckEnglishPartyName2('partyName220','partyName2Hindi20')"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi20"  onkeypress="virtualKeyboard('partyName2Hindi20')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType220" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName220" onchange="onCheckEnglishRelativeName2('relativeName220','relativeName2Hindi20')"  required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi20"  onkeypress="virtualKeyboard('relativeName2Hindi20')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo220" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1220"  path="sex2" id="sex220" required="true" autocomplete="off"/>
                		<datalist id="sexs1220">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste220" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address220"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address220');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi20"  onkeypress="virtualKeyboard('address2Hindi20')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress21party2" name="filladdress21party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>		   
     </table>     
     <table id="party2id21" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName221" list="partyNameJSONList" onchange="onTypeEnglish('partyName221');" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi21"  onkeypress="virtualKeyboard('partyName2Hindi21')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType221" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName221" onchange="onTypeEnglish('relativeName221');"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi21" onkeypress="virtualKeyboard('relativeName2Hindi21')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo221" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1221"  path="sex2" id="sex221" required="true" autocomplete="off"/>
                		<datalist id="sexs1221">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste221" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address221"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address221');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi21" onkeypress="virtualKeyboard('address2Hindi21')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress22party2" name="filladdress22party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>	   
     </table>  
     <table id="party2id22" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName222" list="partyNameJSONList" onchange="onTypeEnglish('partyName222');"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi22" onkeypress="virtualKeyboard('partyName2Hindi22')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType222" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList"  path="relativeName2" id="relativeName222" onchange="onTypeEnglish('relativeName222');"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi22"  onkeypress="virtualKeyboard('relativeName2Hindi22')"  required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo222" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1222"  path="sex2" id="sex222" required="true" autocomplete="off"/>
                		<datalist id="sexs1222">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste222" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address222"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address222');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi22" onkeypress="virtualKeyboard('address2Hindi22')" required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress23party2" name="filladdress23party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
			
		   
     </table>    
     <table id="party2id23" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName223" list="partyNameJSONList" onchange="onTypeEnglish('partyName223');" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi23" onkeypress="virtualKeyboard('partyName2Hindi23')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType223" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName223" onchange="onTypeEnglish('relativeName223');"  required="true" style="width: 130px;" autocomplete="off"/> 
                	<datalist id="partyNameJSONList"></datalist>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi23"  onkeypress="virtualKeyboard('relativeName2Hindi23')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo223" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1223"  path="sex2" id="sex223" required="true" autocomplete="off"/>
                		<datalist id="sexs1223">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste223" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address223"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address223');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi23" onkeypress="virtualKeyboard('address2Hindi23')"  required="true" autocomplete="off"/>
                </td>
                 <td>
                     <label style="color:#567080;">Fill Same Address In Next Party:</label><br>
                     <input type="checkbox" id="filladdress24party2" name="filladdress24party2" onclick="fillAddressAboveParty2()"/>
                </td>
			</tr>
			
		   
     </table>
     <table id="party2id24" style="display:none">
			<tr>
				<td>
                	
                </td>
                  <td>
                	<label style="color:#567080;"><i class="fa fa-asterisk red-color" aria-hidden="true"></i>Party Name :</label><br>
                	<up1Form:input  path="partyName2" id="partyName224" list="partyNameJSONList" onchange="onTypeEnglish('partyName224');"  required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Party Name (Hindi):</label><br>
                	<up1Form:input  path="partyName2Hindi" id="partyName2Hindi24" onkeypress="virtualKeyboard('partyName2Hindi24')" required="true" autocomplete="off"/>
                </td>
                 <td>
                	<label style="color:#567080;">Relative Type:</label><br>
                	<up1Form:input  list="relativeTypes2"  path="relativeType2" id="relativeType224" required="true" style="width: 130px;" autocomplete="off"/> 
                	
                	<datalist id="relativeTypes2">
                                <option value="BEWA">
                                 <option value="KARTA">
                                 <option value="S/O">
                                     <option value="W/O">
                                     <option value="D/O">
                                      <option value="S/O W/O">
                                        <option value="SELF">
                                         <option value="Others">
                  </datalist> 
                </td>
                </tr>
			<tr>
                 <td>
                	<label style="color:#567080;">Relative Name:</label><br>
                	<up1Form:input list="partyNameJSONList" path="relativeName2" id="relativeName224"  onchange="onTypeEnglish('relativeName224');" required="true" style="width: 130px;" autocomplete="off"/>
                	<datalist id="partyNameJSONList"></datalist> 
                </td>
                 <td>
                	<label style="color:#567080;">Relative Name (Hindi):</label><br>
                	<up1Form:input  path="relativeName2Hindi" id="relativeName2Hindi24"  onkeypress="virtualKeyboard('relativeName2Hindi24')" required="true" style="width: 130px;" autocomplete="off"/> 
                </td>
			
			 <td>
                	<label style="color:#567080;">Pan/ Form 60,61/Aadhar:</label><br>
                	<up1Form:input   path="panNo2" id="panNo224" required="true" autocomplete="off"/>
                </td>
                  <td>
                	<label style="color:#567080;">Sex:</label><br>
                	<up1Form:input list="sexs1224"  path="sex2" id="sex224" required="true" autocomplete="off"/>
                		<datalist id="sexs1224">
                                <option value="Male">
                                 <option value="Female">
                                <option value="Others">
                  </datalist>
                </td>
                </tr>
			<tr>
			<td>
                	<label style="color:#567080;">Caste:</label><br>
                	<up1Form:input  list="Castes2" path="caste2" id="caste224" required="true" autocomplete="off"/>
                	<datalist id="Castes2">
                                <option value="General">
                                 <option value="OBC">
                                <option value="SC/ST">
                                <option value="Others">
                                
                  </datalist> 
                </td>
                
                  <td>
                	<label style="color:#567080;">Address:</label><br>
                	<up1Form:input  path="address2" id="address224"   required="true" autocomplete="off"/> <!-- onchange="onTypeEnglish('address224');" -->
                </td>
                  <td>
                	<label style="color:#567080; display:none">Address (Hindi):</label><br>
                	<up1Form:input  path="address2Hindi" style="display:none" id="address2Hindi24"  onkeypress="virtualKeyboard('address2Hindi24')" required="true" autocomplete="off"/>
                </td>
			</tr>
			
		   
     </table>                                                  
         <center>   <tr><td colspan="6" align="center"><input type="button" onclick="fire_ajax_submit();" id="submitButton"  name="submit" class="btn btn-danger" value="Submit"></td></tr> </center>
            
        </table>
        </table>
        </up1Form:form>
        </div>   </div>
       
    </div>
<p class="h2" style=" text-align: center; color:#567080;"><b>Retrieve File For  Data Entry</b></p>
<div class="form-style-8"  style="margin-bottom: 0px; padding-bottom: 0px;">
	<a href="${pageContext.request.contextPath}/retrieveTFile"><button class="btn btn-success" style="float: right; margin-right: 10px; cursor: pointer;">Reset</button></a>
	<a href="${pageContext.request.contextPath}/assignDataBySelf"><button class="btn btn-warning" style="float: right; margin-right: 10px; cursor: pointer;">Fill Your Basket</button></a>
    <upf1Form:form action="retrieveN" id="retForm" method="get" modelAttribute="upfForm">
        <table width="100%" style="border-spacing: 20px; border-top:0px; border-collapse: separate; align: center;">
         <tr>
                <td>
                	<label style="color:#567080;">File Id(OR Sub-Registrar Code):</label>
                	<upf1Form:input style="height: 35px;" id="fileId" path="fileId" size="30" list="fileIdHelp" onkeyup="getHelp('fileId');"/>
                	<datalist id="data1Help"></datalist>
                </td>
                 
               
            </tr>
            <tr><td colspan="6" align="center"><input type="submit" value="Search"></td></tr>
        </table>
    </upf1Form:form>
</div>
<c:if test="${not empty records}">
  
  <script>
	function bulkSelect() {
		var mycheckbox = document.getElementById("main");
		var markedCheckbox = document.getElementsByName("childCheck");
		if (mycheckbox.type == "checkbox") {
			if (mycheckbox.checked == true) {
				for (var checkbox of markedCheckbox) {
					checkbox.checked = true;
				}
			}
			if (mycheckbox.checked == false) {
				for (var checkbox of markedCheckbox) {
					checkbox.checked = false;
				}
			}


		}

	}

	function bulkDelete() {

		var xhttp = new XMLHttpRequest();
		var markedCheckbox = document.getElementsByName("childCheck");
		for (var checkbox of markedCheckbox) {
		if (checkbox.value != "on") {
		var v = document.getElementById("temp");
		v.classList.remove("d-none");
		var arr= checkbox.value.split(",");
		xhttp.open("GET", "DeleteFile?sno="+arr[0]+"&userId="+arr[1], false)
		xhttp.send();
		}

		}
		if (xhttp.readyState == 4 && xhttp.status == 200) {
		window.location.replace("retrieveTFile")

		}
		else
		{

		window.location.replace("retrieveTFile")
		}

		}

  
  </script>

	<form action="generateReport" id="reportForm" method="get">
		<table id="recordTable" class="table display" style="width: 100%; background-color: #ffffff;">
			<thead>
				<tr> 
					<th>
					<input type="checkbox" onclick="bulkSelect()" name="mainCheck" id="main">
					File Id:					
					</th>
					<th>Upload Date:</th>
					<th>Delete Date:</th>
					<th>Action</th> 
					
				</tr>
			</thead>
			<tbody>
				<c:forEach items="${records}" var="record">
					<tr>
						<%-- <td><input type="checkbox" name="snos" value="${record.sno}"></td> --%>
						<td>
						<input type="checkbox" name="childCheck"  value="${record.sno},${record.fileId}" >
						
						
						${record.fileId}
						</td>
						<td>${record.uploadDate}</td>
						<td>${record.deleteDate}</td>
						
<td>
	<a href="#" onclick="viewFile2('${record.fileId}','${record.sno}','1');" style="text-decoration: none;">VIEW</a>
	
	&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
		<a class="btn btn-danger" href="${pageContext.request.contextPath}/DeleteFile?sno=${record.sno}&userId=${record.fileId}">
						Delete  file</a>
	&nbsp;&nbsp;
		<c:if test="${not empty DeleteButton}">					
	<a class="btn btn-danger"   href="${pageContext.request.contextPath}/DeleteUploadFile?userId=${record.fileId}&sno=${record.sno}">
						Delete Duplicate file</a>	
	<%-- <a class="btn btn-danger" href="${pageContext.request.contextPath}/DeleteFile?sno=${record.sno}&userId=${record.fileId}">
						Delete  file</a> --%>	
							</c:if>	
						</td>
						
					</tr>
				</c:forEach>
			</tbody>
			<tr>
					  <td>
					  <button type="button" class="btn btn-success" onclick="bulkDelete()" name="mainCheck">Bulk Delete</button>
					  </td>
					</tr>
					<div class="spinner-border d-none " id="temp"></div>
		</table>
	</form>
</c:if>

  
