<%-- 
    Document   : upload for data entry
--%>

<%@ taglib uri="http://www.springframework.org/tags/form" prefix="upf1Form"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content" style="width: 40%;">
			<div class="base-container">
				<br><p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="confBtn" style="margin-left: 45%; background-color:green; color: #ffffff;"><p class="h6" style="text-align: center;" onclick="document.getElementById('myModal').style.display='none'">OK</p></button>
      		</div>
		</div>
	</div>
</c:if>

<div id="confModal" class="base-modal" style="display: none; margin: 0px; padding: 0px;">
    <div id="div" class="base-modal-content base-card-8 base-animate-zoom" style="margin-top: 10%; margin-left: 35%; float: left; width:30%; height:27%;">
    	<p class="h3" style="font-family: cambria; text-align: center;"><br>Are you sure about uploading of this record ?</p><br>
    	<button class="confBtn" style="margin-left: 29%; background-color: green; color: #ffffff;" onclick="document.getElementById('upf1Form').submit();"><p class="h5" style="font-family: cambria; text-align: center;"><b>OK</b></p></button>
    	<button class="confBtn" style="margin-left: 5%; background-color: red; color: #ffffff;" onclick="document.getElementById('confModal').style.display='none'"><p class="h5" style="font-family: cambria; text-align: center;"><b>Cancel</b></p></button>
    </div>
</div>

<br>
<div class="container">   
    <div class="WelTxtSub"><b> Upload File For Data Entry</b></div>
</div>
<div class="form-style-8" style="margin-bottom: 0px; padding-bottom: 0px; ">
<a href="${pageContext.request.contextPath}/uploadTFile"><button class="btn btn-success" style="float: right; margin-right: 10px; cursor: pointer;">Reset</button></a>
    <br><br>
    <upf1Form:form action="uploadForDataEntry" id="upf1Form" method="post" modelAttribute="upfForm" enctype="multipart/form-data">
        <table class="table">
            <tr>
               
                <td>
                	<label style="color:#567080;"> <b>File Id.:</b></label><br>
                	<upf1Form:input style="width: 250px; height: 35px;" path="fileId" id="fileId" required="true"/>
                </td>
             
                <td>
                	<label style="color:#567080;" for="Amount">Choose Your File:</label><br>
                	<input type="file" name="file" id="file"/>
                </td>
                <td colspan="2">
                	<label style="color:#567080;" >District:</label><br>
                	 <upf1Form:select class="form-control" style="" id="districts" path="districts" name="districts"  required="true"> 
               <c:forEach items="${allDistricts}" var="district">
                        	<upf1Form:option class="form-control" value="${district}">${district}</upf1Form:option>
                        </c:forEach>
                <upf1Form:option class="form-control" value="Select">Select</upf1Form:option>
                 </upf1Form:select>
                </td>
                
            </tr>
            <tr><td colspan="4" align="center"><br><input  type="button" onclick="document.getElementById('confModal').style.display='block'" value="Upload"></td></tr>
        </table>
    </upf1Form:form>
</div>
<br><br><br>